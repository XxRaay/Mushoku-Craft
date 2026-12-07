package com.mushokucraft.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mushokucraft.network.SyncWaterGodDomePacket;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class WaterGodDomeOverlay {

    private static boolean active = false;
    private static int charges = 3;
    private static boolean isDomain = false;
    private static float radius = 6.0f;
    private static double centerX = 0;
    private static double centerY = 0;
    private static double centerZ = 0;

    private static float fadeAlpha = 0.0f;
    private static int lastChargeCount = 3;
    private static float chargeFlashTimer = 0.0f;
    private static float pulseTimer = 0.0f;

    public static void updateState(SyncWaterGodDomePacket packet) {
        if (packet.charges() < charges && active) {
            chargeFlashTimer = 1.0f;
        }
        active = packet.active();
        charges = packet.charges();
        isDomain = packet.isDomain();
        radius = packet.radius();
        centerX = packet.centerX();
        centerY = packet.centerY();
        centerZ = packet.centerZ();
    }

    public static boolean isActive() {
        return active || fadeAlpha > 0.01f;
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }

        // Fade in / out logic
        float targetAlpha = active ? 1.0f : 0.0f;
        fadeAlpha = Mth.lerp(0.18f, fadeAlpha, targetAlpha);
        if (fadeAlpha <= 0.01f) {
            return;
        }

        pulseTimer += 0.08f;
        if (chargeFlashTimer > 0.0f) {
            chargeFlashTimer = Math.max(0.0f, chargeFlashTimer - 0.05f);
        }

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        Font font = mc.font;

        int alphaInt = (int) (fadeAlpha * 255.0f);
        int baseY = screenHeight - 76;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        if (isDomain) {
            // Advanced Domain HUD: Ethereal Still Water Indicator
            int barWidth = 110;
            int barHeight = 8;
            int x = screenWidth / 2 - barWidth / 2;
            int y = baseY;

            // Outer glow
            int pulse = (int) (180 + 55 * Math.sin(pulseTimer * 1.5));
            int glowColor = (Math.min(255, alphaInt) << 24) | (0x00 << 16) | (pulse << 8) | 0xFF;

            // Dark glass backing
            graphics.fill(x - 2, y - 2, x + barWidth + 2, y + barHeight + 2, (Math.min(200, (int)(alphaInt * 0.8f)) << 24) | 0x001428);
            graphics.renderOutline(x - 2, y - 2, barWidth + 4, barHeight + 4, glowColor);

            // Water shimmer fill
            float shimmer = (float) ((Math.sin(pulseTimer) + 1.0) / 2.0);
            int gradLeft = (alphaInt << 24) | 0x00B4D8;
            int gradRight = (alphaInt << 24) | 0x0077B6;
            graphics.fillGradient(x, y, x + barWidth, y + barHeight, gradLeft, gradRight);

            // Shimmer highlight line
            int shineX = (int) (x + ((pulseTimer * 25) % (barWidth + 20)) - 10);
            if (shineX >= x && shineX < x + barWidth - 8) {
                graphics.fill(shineX, y, shineX + 8, y + barHeight, (Math.min(200, (int)(alphaInt * 0.6f)) << 24) | 0xFFFFFF);
            }

            // Stylized Domain Title
            Component title = Component.translatable("hud.mushokucraft.water_god_domain_active");
            int textX = screenWidth / 2 - font.width(title) / 2;
            graphics.drawString(font, title, textX, y - 11, (alphaInt << 24) | 0x90E0EF, true);

        } else {
            // Regular Tachinagi: 3 sleek parry bars (no header text to keep UI clean and avoid clutter)
            int segmentCount = 3;
            int segmentW = 28;
            int segmentH = 6;
            int spacing = 5;
            int totalW = segmentCount * segmentW + (segmentCount - 1) * spacing;
            int startX = screenWidth / 2 - totalW / 2;
            int y = baseY;

            for (int i = 0; i < segmentCount; i++) {
                int segX = startX + i * (segmentW + spacing);
                boolean isFilled = i < charges;

                // Segment Frame & Background
                int bgAlpha = (int) (alphaInt * 0.75f);
                graphics.fill(segX - 1, y - 1, segX + segmentW + 1, y + segmentH + 1, (bgAlpha << 24) | 0x001020);

                if (isFilled) {
                    // Vibrant glowing water bar
                    int gradTop = (alphaInt << 24) | 0x00F0FF;
                    int gradBottom = (alphaInt << 24) | 0x0077E6;
                    graphics.fillGradient(segX, y, segX + segmentW, y + segmentH, gradTop, gradBottom);

                    // Top light edge
                    graphics.fill(segX, y, segX + segmentW, y + 1, (Math.min(255, (int)(alphaInt * 0.85f)) << 24) | 0xFFFFFF);

                    // Border outline
                    int borderAlpha = (int) (alphaInt * 0.9f);
                    graphics.renderOutline(segX - 1, y - 1, segmentW + 2, segmentH + 2, (borderAlpha << 24) | 0x00B4D8);
                } else {
                    // Depleted bar slot with dark outline
                    graphics.fill(segX, y, segX + segmentW, y + segmentH, ((int)(alphaInt * 0.3f) << 24) | 0x001830);
                    graphics.renderOutline(segX - 1, y - 1, segmentW + 2, segmentH + 2, ((int)(alphaInt * 0.4f) << 24) | 0x003355);
                }
            }

            // Impact Flash if a charge was just spent
            if (chargeFlashTimer > 0.01f) {
                int flashAlpha = (int) (chargeFlashTimer * 140);
                graphics.fill(startX - 4, y - 4, startX + totalW + 4, y + segmentH + 4, (flashAlpha << 24) | 0x00E5FF);
            }
        }

        RenderSystem.disableBlend();
    }
}
