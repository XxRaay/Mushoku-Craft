package com.mushokucraft.client.input;

import com.mushokucraft.client.input.CombatInputHandler;
import com.mushokucraft.item.MagicBookItem;
import com.mushokucraft.network.QteResultPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import dev.architectury.networking.NetworkManager;
import software.bernie.geckolib.animatable.GeoItem;

public class ClientCastState {
    public static boolean isCasting = false;
    public static ResourceLocation currentSpell = null;
    public static int totalTicks = 0;
    public static int fizzleTick = 0;
    public static int elapsedTicks = 0;
    public static boolean hasFizzled = false;
    public static int fadeOutTimer = 0;
    public static boolean isQteActive = false;
    public static String currentQteKey = "";
    public static float qteSpeedModifier = 1.0f;
    public static float qteTargetSizeModifier = 1.0f;
    public static float qtePerfectMultiplier = 0.4f;
    public static float qteShrinkingCircleScale = 3.0f;
    public static int qteMode = 0;
    public static boolean qteKeyboardDone = false;
    public static int qteKeyboardResult = 0;
    public static boolean qteMouseDone = false;
    public static int qteMouseResult = 0;
    public static float dbdNeedleAngle = 0.0f;
    public static float dbdZoneStart = 0.0f;
    public static float dbdZoneSize = 0.65f;
    public static float dbdPerfectSize = 0.22f;
    public static boolean isLearningCast = false;

    public static void startCast(ResourceLocation spellId, int castTime, int fizzle, boolean isLearning) {
        Minecraft mc = Minecraft.getInstance();
        boolean immune = mc.player != null && com.mushokucraft.accessory.AccessoryHelper.isFizzleImmune(mc.player);
        isCasting = true;
        currentSpell = spellId;
        totalTicks = castTime;
        fizzleTick = (immune || fizzle <= 0) ? -1 : fizzle;
        elapsedTicks = 0;
        hasFizzled = false;
        fadeOutTimer = 0;
        isQteActive = false;
        isLearningCast = isLearning;
    }

    public static void startQte(String keyLetter, float speedModifier, float targetSizeModifier, float perfectMultiplier, int mode, float zoneStart) {
        Minecraft mc = Minecraft.getInstance();
        if (!isCasting || (mc.player != null && com.mushokucraft.accessory.AccessoryHelper.isFizzleImmune(mc.player))) {
            isQteActive = false;
            fizzleTick = -1;
            return;
        }
        isQteActive = true;
        currentQteKey = keyLetter;
        qteSpeedModifier = speedModifier;
        qteTargetSizeModifier = targetSizeModifier;
        qtePerfectMultiplier = perfectMultiplier;
        qteShrinkingCircleScale = 3.0f;
        qteMode = mode;
        qteKeyboardDone = false;
        qteKeyboardResult = 0;
        qteMouseDone = (mode == 0);
        qteMouseResult = (mode == 0) ? 2 : 0;
        dbdNeedleAngle = 0.0f;
        dbdZoneStart = zoneStart;
        dbdZoneSize = Math.max(0.32f, 0.72f * targetSizeModifier);
        dbdPerfectSize = Math.max(0.12f, dbdZoneSize * Math.min(0.45f, perfectMultiplier));
    }

    public static void completeQtePart(boolean isMouse, int result) {
        if (!isQteActive) return;
        if (result <= 0) {
            endQte(false);
            NetworkManager.sendToServer(new QteResultPacket(0, isLearningCast));
            return;
        }
        if (isMouse) {
            qteMouseDone = true;
            qteMouseResult = result;
        } else {
            qteKeyboardDone = true;
            qteKeyboardResult = result;
        }
        if (qteKeyboardDone && qteMouseDone) {
            int combined = Math.min(qteKeyboardResult, qteMouseResult);
            endQte(true);
            NetworkManager.sendToServer(new QteResultPacket(combined, isLearningCast));
        }
    }

    public static void endQte(boolean success) {
        isQteActive = false;
        Minecraft mc = Minecraft.getInstance();
        boolean immune = mc.player != null && com.mushokucraft.accessory.AccessoryHelper.isFizzleImmune(mc.player);
        if (!success && !immune) {
            ClientCastState.triggerFizzle();
        } else {
            fizzleTick = -1;
        }
    }

    public static void triggerFizzle() {
        if (fizzleTick <= 0) {
            fizzleTick = elapsedTicks;
        }
        isCasting = false;
        hasFizzled = true;
        fadeOutTimer = 40;
        isQteActive = false;
        ClientCastState.stopAnimations();
    }

    public static void tick() {
        if (!isCasting && fadeOutTimer > 0) {
            --fadeOutTimer;
            return;
        }
        if (isCasting) {
            if (isQteActive) {
                Minecraft mc = Minecraft.getInstance();
                boolean immune = mc.player != null && com.mushokucraft.accessory.AccessoryHelper.isFizzleImmune(mc.player);
                boolean failed = false;
                if (!qteKeyboardDone) {
                    float shrinkStep = (qteMode == 1 ? 0.09f : 0.15f) * qteSpeedModifier;
                    if ((qteShrinkingCircleScale -= shrinkStep) <= 0.0f) {
                        failed = true;
                    }
                }
                if (qteMode == 1 && !qteMouseDone) {
                    dbdNeedleAngle += 0.135f * qteSpeedModifier;
                    if (dbdNeedleAngle >= (float) (Math.PI * 2.0)) {
                        failed = true;
                    }
                }
                if (failed) {
                    ClientCastState.endQte(immune);
                    NetworkManager.sendToServer((CustomPacketPayload)new QteResultPacket(immune ? 1 : 0, isLearningCast));
                }
                return;
            }
            ++elapsedTicks;
            if (elapsedTicks >= totalTicks) {
                isCasting = false;
                isQteActive = false;
                hasFizzled = false;
                fadeOutTimer = 40;
                ClientCastState.stopAnimations();
            }
        } else if (isQteActive) {
            isQteActive = false;
        }
    }

    public static float getCastProgress(float partialTick) {
        if (totalTicks <= 0) {
            return 1.0f;
        }
        // Pause partialTick interpolation while QTE freezes elapsedTicks so text length doesn't oscillate
        float effectivePartial = isQteActive ? 0.0f : partialTick;
        float progress = (elapsedTicks + effectivePartial) / totalTicks;
        return Math.max(0.0f, Math.min(1.0f, progress));
    }

    public static void stopAnimations() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            com.mushokucraft.client.network.ClientPayloadHandler.stopHeldBookCastAnimation(mc.player);
            CombatInputHandler.stopPlayerAnimation();
        }
    }

    public static void cancelAll() {
        boolean wasLearning = isLearningCast;
        isCasting = false;
        hasFizzled = false;
        fadeOutTimer = 0;
        isQteActive = false;
        isLearningCast = false;
        currentSpell = null;
        stopAnimations();
        if (wasLearning) {
            com.mushokucraft.client.network.ClientPayloadHandler.restoreLearningCamera();
        }
    }
}
