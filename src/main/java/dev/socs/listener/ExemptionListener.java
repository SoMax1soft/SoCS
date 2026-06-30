package dev.socs.listener;

import dev.socs.exempt.ExemptionService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public final class ExemptionListener implements Listener {

    private final ExemptionService exemptions;

    public ExemptionListener(ExemptionService exemptions) {
        this.exemptions = exemptions;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        exemptions.grantGrace(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        exemptions.grantGrace(event.getPlayer().getUniqueId());
    }
}
