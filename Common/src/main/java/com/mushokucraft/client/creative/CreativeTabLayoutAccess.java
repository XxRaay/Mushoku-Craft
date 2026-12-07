package com.mushokucraft.client.creative;

import net.minecraft.world.inventory.Slot;

/**
 * Mixin duck interface for CreativeModeInventoryScreen to expose active custom tab layout state.
 */
public interface CreativeTabLayoutAccess {
    boolean mushokucraft$isHiddenSlot(Slot slot);
}
