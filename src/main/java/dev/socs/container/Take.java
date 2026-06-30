package dev.socs.container;

import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryAction;

public record Take(long timeMillis, int slot, InventoryAction action, Material material) {
}
