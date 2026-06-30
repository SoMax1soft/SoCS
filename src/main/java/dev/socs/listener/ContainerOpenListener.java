package dev.socs.listener;

import dev.socs.check.impl.AntiHookerCheck;
import dev.socs.check.punish.PunishmentService;
import dev.socs.container.ContainerInspector;
import dev.socs.container.ContainerSession;
import dev.socs.container.ContainerSessionStore;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;

import java.util.List;

public final class ContainerOpenListener implements Listener {

    private final ContainerInspector inspector;
    private final ContainerSessionStore sessionStore;
    private final AntiHookerCheck antiHookerCheck;
    private final PunishmentService punishmentService;

    public ContainerOpenListener(ContainerInspector inspector,
                                 ContainerSessionStore sessionStore,
                                 AntiHookerCheck antiHookerCheck,
                                 PunishmentService punishmentService) {
        this.inspector = inspector;
        this.sessionStore = sessionStore;
        this.antiHookerCheck = antiHookerCheck;
        this.punishmentService = punishmentService;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        List<Location> blocks = inspector.resolveContainerBlocks(event.getInventory());
        if (blocks.isEmpty()) {
            return;
        }
        sessionStore.open(new ContainerSession(player.getUniqueId(), System.currentTimeMillis(), blocks));
        punishmentService.debug(player.getName() + " opened a container (" + blocks.size()
                + " block) - tracking extractions");
        antiHookerCheck.inspectOpen(player, blocks);
    }
}
