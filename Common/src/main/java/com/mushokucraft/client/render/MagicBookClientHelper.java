package com.mushokucraft.client.render;

import com.mushokucraft.client.input.ClientCastState;
import com.mushokucraft.client.input.CombatInputHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/**
 * Client-side helper to determine whether a held MagicBookItem should play its cast animation.
 */
@Environment(EnvType.CLIENT)
public final class MagicBookClientHelper {
    private MagicBookClientHelper() {
    }

    public static boolean isActivelyCasting(ItemStack renderedStack) {
        if (RemoteCastTracker.isRemotePlayerCastingWith(renderedStack)) {
            return true;
        }
        if (!ClientCastState.isCasting && !CombatInputHandler.isCharging()) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return false;
        }
        if (renderedStack == null || renderedStack.isEmpty()) {
            return true;
        }
        return renderedStack == mc.player.getMainHandItem() || renderedStack == mc.player.getOffhandItem();
    }
}
