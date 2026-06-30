package dev.socs.listener;

import dev.socs.check.impl.AutoStealCheck;
import dev.socs.check.impl.ChestStealerCheck;
import dev.socs.check.impl.StealerPatternCheck;
import dev.socs.container.ContainerInspector;
import dev.socs.container.ContainerSession;
import dev.socs.container.ContainerSessionStore;
import dev.socs.container.Take;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public final class ContainerClickListener implements Listener {

    private final ContainerInspector inspector;
    private final ContainerSessionStore sessionStore;
    private final ChestStealerCheck chestStealerCheck;
    private final AutoStealCheck autoStealCheck;
    private final StealerPatternCheck stealerPatternCheck;

    public ContainerClickListener(ContainerInspector inspector,
                                  ContainerSessionStore sessionStore,
                                  ChestStealerCheck chestStealerCheck,
                                  AutoStealCheck autoStealCheck,
                                  StealerPatternCheck stealerPatternCheck) {
        this.inspector = inspector;
        this.sessionStore = sessionStore;
        this.chestStealerCheck = chestStealerCheck;
        this.autoStealCheck = autoStealCheck;
        this.stealerPatternCheck = stealerPatternCheck;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        ContainerSession session = sessionStore.get(player.getUniqueId());
        if (session == null || !inspector.isTakeFromContainer(event)) {
            return;
        }
        long now = System.currentTimeMillis();
        ItemStack taken = event.getCurrentItem();
        Material material = taken != null ? taken.getType() : Material.AIR;
        session.recordTake(new Take(now, event.getSlot(), event.getAction(), material));
        chestStealerCheck.inspectTake(player, session, now);
        autoStealCheck.inspectTake(player, session, now);
        stealerPatternCheck.inspectTake(player, session, now);
    }
}
