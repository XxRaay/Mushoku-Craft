package com.mushokucraft.client.render;

import com.mushokucraft.client.input.CombatInputHandler;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public class WaterGodStanceTracker {

    private static boolean locked = false;
    private static float lockedYaw = 0.0f;
    private static float lockedPitch = 10.0f;
    private static CameraType savedCameraType = null;

    public static void startStance(Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        if (!locked) {
            locked = true;
            lockedYaw = player.getYRot();
            lockedPitch = 0.0f;

            if (savedCameraType == null) {
                savedCameraType = mc.options.getCameraType();
            }
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }
    }

    public static void stopStance() {
        if (!locked && savedCameraType == null) return;
        locked = false;

        Minecraft mc = Minecraft.getInstance();
        if (savedCameraType != null) {
            mc.options.setCameraType(savedCameraType);
            savedCameraType = null;
        }
        CombatInputHandler.stopPlayerAnimation();
    }

    public static boolean isLocked() {
        return locked;
    }

    public static float getLockedYaw() {
        return lockedYaw;
    }

    public static float getLockedPitch() {
        return lockedPitch;
    }
}
