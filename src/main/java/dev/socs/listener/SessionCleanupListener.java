package dev.socs.listener;

import dev.socs.alert.VerboseService;
import dev.socs.check.impl.HRPatternCheck;
import dev.socs.check.violation.ViolationTracker;
import dev.socs.container.ContainerSession;
import dev.socs.container.ContainerSessionStore;
import dev.socs.exempt.ExemptionService;
import dev.socs.heuristic.RecordingService;
import dev.socs.heuristic.SessionFeatures;
import dev.socs.packet.RotationTracker;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public final class SessionCleanupListener implements Listener {

    private final ContainerSessionStore sessionStore;
    private final ViolationTracker violations;
    private final ExemptionService exemptions;
    private final RotationTracker rotations;
    private final VerboseService verbose;
    private final RecordingService recordingService;
    private final HRPatternCheck hrPatternCheck;

    public SessionCleanupListener(ContainerSessionStore sessionStore,
                                  ViolationTracker violations,
                                  ExemptionService exemptions,
                                  RotationTracker rotations,
                                  VerboseService verbose,
                                  RecordingService recordingService,
                                  HRPatternCheck hrPatternCheck) {
        this.sessionStore = sessionStore;
        this.violations = violations;
        this.exemptions = exemptions;
        this.rotations = rotations;
        this.verbose = verbose;
        this.recordingService = recordingService;
        this.hrPatternCheck = hrPatternCheck;
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        processSession(player);
        sessionStore.remove(player.getUniqueId());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();
        processSession(player);
        
        sessionStore.remove(playerId);
        violations.clear(playerId);
        exemptions.clear(playerId);
        rotations.clear(playerId);
        verbose.clear(playerId);
    }
    
    private void processSession(Player player) {
        ContainerSession session = sessionStore.get(player.getUniqueId());
        if (session == null || session.history().isEmpty()) {
            return;
        }
        
        long closeMillis = System.currentTimeMillis();
        
        if (recordingService.isRecording(player.getUniqueId())) {
            SessionFeatures features = SessionFeatures.from(session, closeMillis);
            recordingService.record(player.getUniqueId(), features);
            return; // Don't flag while recording
        }
        
        hrPatternCheck.inspectSession(player, session, closeMillis);
    }
}
