package com.mushokucraft.client.render;

import com.mushokucraft.client.input.ClientCastState;
import com.mushokucraft.client.input.CombatInputHandler;
import com.mushokucraft.staff.StaffHelper;
import com.mushokucraft.staff.StaffItem;
import com.mushokucraft.staff.StaffTier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/**
 * Client-side helper to determine whether a held StaffItem should play its cast animation
 * and to spawn subtle ambient particles during casting or when holding high-tier staffs.
 */
@Environment(EnvType.CLIENT)
public final class StaffClientHelper {
    private StaffClientHelper() {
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

    public static String getCastPlayerAnimation(net.minecraft.world.entity.player.Player player) {
        if (player == null) {
            return null;
        }
        if (player.getMainHandItem().getItem() instanceof StaffItem) {
            return "staff_cast_right";
        }
        if (player.getOffhandItem().getItem() instanceof StaffItem) {
            return "staff_cast_left";
        }
        return null;
    }

    public static void tickAmbientParticles() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.isPaused()) {
            return;
        }
        StaffItem staff = StaffHelper.getActiveStaff(mc.player);
        if (staff == null) {
            return;
        }
        boolean casting = ClientCastState.isCasting || CombatInputHandler.isCharging();
        if (!casting && staff.getTier() != StaffTier.MYTHIC && staff.getTier() != StaffTier.UNIQUE) {
            return;
        }
        int interval = casting ? 3 : 10;
        if (mc.player.tickCount % interval != 0) {
            return;
        }
        double angle = mc.player.tickCount * 0.25;
        double radius = casting ? 0.85 : 0.65;
        double px = mc.player.getX() + Math.cos(angle) * radius;
        double py = mc.player.getY() + 1.0 + Math.sin(angle * 0.7) * 0.4;
        double pz = mc.player.getZ() + Math.sin(angle) * radius;
        mc.level.addParticle(staff.getStaffParticle(), px, py, pz, 0.0, 0.02, 0.0);
    }
}
