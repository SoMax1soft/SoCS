package dev.socs.listener;

import dev.socs.alert.VerboseService;
import dev.socs.check.violation.ViolationTracker;
import dev.socs.container.ContainerSessionStore;
import dev.socs.exempt.ExemptionService;
import dev.socs.packet.RotationTracker;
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

    public SessionCleanupListener(ContainerSessionStore sessionStore,
                                  ViolationTracker violations,
                                  ExemptionService exemptions,
                                  RotationTracker rotations,
                                  VerboseService verbose) {
        this.sessionStore = sessionStore;
        this.violations = violations;
        this.exemptions = exemptions;
        this.rotations = rotations;
        this.verbose = verbose;
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        sessionStore.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        sessionStore.remove(playerId);
        violations.clear(playerId);
        exemptions.clear(playerId);
        rotations.clear(playerId);
        verbose.clear(playerId);
    }
}
