package dev.socs.container;

import org.bukkit.Location;
import org.bukkit.block.DoubleChest;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public final class ContainerInspector {

    private static final Set<InventoryAction> TAKE_ACTIONS = EnumSet.of(
            InventoryAction.PICKUP_ALL,
            InventoryAction.PICKUP_SOME,
            InventoryAction.PICKUP_HALF,
            InventoryAction.PICKUP_ONE,
            InventoryAction.MOVE_TO_OTHER_INVENTORY,
            InventoryAction.HOTBAR_SWAP,
            InventoryAction.COLLECT_TO_CURSOR,
            InventoryAction.DROP_ALL_SLOT,
            InventoryAction.DROP_ONE_SLOT);

    public List<Location> resolveContainerBlocks(Inventory inventory) {
        InventoryHolder holder = inventory.getHolder();
        if (holder == null) {
            return List.of();
        }
        List<Location> blocks = new ArrayList<>(2);
        if (holder instanceof DoubleChest doubleChest) {
            addBlock(blocks, doubleChest.getLeftSide());
            addBlock(blocks, doubleChest.getRightSide());
        } else if (holder instanceof BlockInventoryHolder blockHolder) {
            blocks.add(blockHolder.getBlock().getLocation());
        }
        return blocks;
    }

    public boolean isTakeFromContainer(InventoryClickEvent event) {
        Inventory clicked = event.getClickedInventory();
        if (clicked == null) {
            return false;
        }
        if (!clicked.equals(event.getView().getTopInventory())) {
            return false;
        }
        return TAKE_ACTIONS.contains(event.getAction());
    }

    private void addBlock(List<Location> blocks, InventoryHolder side) {
        if (side instanceof BlockInventoryHolder blockHolder) {
            blocks.add(blockHolder.getBlock().getLocation());
        }
    }
}
