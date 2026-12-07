package com.mushokucraft.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mushokucraft.client.input.ClientCastState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import com.mushokucraft.client.hud.HudConstants;

public class QTEOverlay {
    
    public static void render(GuiGraphics guiGraphics, net.minecraft.client.DeltaTracker deltaTracker) {
        if (!ClientCastState.isQteActive || !ClientCastState.isCasting) return;
        
        Minecraft mc = Minecraft.getInstance();
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        
        int centerX = screenWidth / 2;
        int centerY = screenHeight / 2;
        
        RenderSystem.enableBlend();
        
        boolean isDual = ClientCastState.qteMode == 1;
        int kbdX = isDual ? centerX - 68 : centerX;
        int kbdY = centerY;

        renderKeyboardQte(guiGraphics, mc, kbdX, kbdY, isDual);

        if (isDual) {
            int dbdX = centerX + 68;
            int dbdY = centerY;
            renderDbdMouseQte(guiGraphics, mc, dbdX, dbdY);
        }
        
        RenderSystem.disableBlend();
    }

    private static void renderKeyboardQte(GuiGraphics guiGraphics, Minecraft mc, int cx, int cy, boolean isDual) {
        if (ClientCastState.qteKeyboardDone) {
            drawCircle(guiGraphics, cx, cy, 20, 0xFF55FF55);
            guiGraphics.drawCenteredString(mc.font, "OK", cx, cy - 4, 0xFF55FF55);
            return;
        }

        float targetSize = ClientCastState.qteTargetSizeModifier;
        float scale = ClientCastState.qteShrinkingCircleScale;
        
        float baseCentralRadius = HudConstants.QTE_CENTRAL_RADIUS_MULT * targetSize;
        float baseGreenRadius = baseCentralRadius * ClientCastState.qtePerfectMultiplier;
        float shrinkingRadius = HudConstants.QTE_SHRINKING_BASE_RADIUS * scale;
        
        baseGreenRadius = Math.min(baseGreenRadius, baseCentralRadius - 2.0f);
        
        drawCircle(guiGraphics, cx, cy, (int)baseCentralRadius, HudConstants.QTE_COLOR_CENTRAL);
        drawCircle(guiGraphics, cx, cy, (int)baseGreenRadius, HudConstants.QTE_COLOR_GREEN);
        
        int shrinkColor = HudConstants.QTE_COLOR_SHRINK_DEFAULT;
        if (scale <= targetSize) {
            if (scale <= ClientCastState.qtePerfectMultiplier * targetSize) {
                shrinkColor = HudConstants.QTE_COLOR_SHRINKING_PERFECT;
            } else {
                shrinkColor = HudConstants.QTE_COLOR_SHRINKING_GOOD;
            }
        }
        if (shrinkingRadius > 0) {
            drawCircle(guiGraphics, cx, cy, (int)shrinkingRadius, shrinkColor);
        }
        
        String keyToPress = ClientCastState.currentQteKey.toUpperCase();
        int textWidth = mc.font.width(keyToPress);
        
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(cx, cy - 40, 0.0F);
        guiGraphics.pose().scale(2.0F, 2.0F, 2.0F);
        guiGraphics.drawString(mc.font, keyToPress, -textWidth / 2, 0, HudConstants.QTE_COLOR_TEXT, true);
        guiGraphics.pose().popPose();

        if (isDual) {
            guiGraphics.drawCenteredString(mc.font, "KEY", cx, cy + 28, 0xFFAAAAAA);
        }
    }

    private static void renderDbdMouseQte(GuiGraphics guiGraphics, Minecraft mc, int cx, int cy) {
        if (ClientCastState.qteMouseDone) {
            drawCircle(guiGraphics, cx, cy, 26, 0xFF55FF55);
            guiGraphics.drawCenteredString(mc.font, "OK", cx, cy - 4, 0xFF55FF55);
            return;
        }

        int trackRadius = 26;
        // Outer & inner track rings
        drawCircle(guiGraphics, cx, cy, trackRadius, 0xAA888888);
        drawCircle(guiGraphics, cx, cy, trackRadius - 4, 0xAA444444);

        // Success arc
        float start = ClientCastState.dbdZoneStart;
        float end = start + ClientCastState.dbdZoneSize;
        drawArcBand(guiGraphics, cx, cy, trackRadius - 3, trackRadius, start, end, 0xFFFFFFFF);

        // Great skill check zone in center of success arc
        float mid = start + ClientCastState.dbdZoneSize * 0.5f;
        float halfPerf = ClientCastState.dbdPerfectSize * 0.5f;
        drawArcBand(guiGraphics, cx, cy, trackRadius - 3, trackRadius, mid - halfPerf, mid + halfPerf, 0xFF00FFFF);

        // Rotating needle (angle 0 = top 12-o'clock, clockwise)
        float needleAngle = ClientCastState.dbdNeedleAngle;
        int needleColor = (needleAngle >= start && needleAngle <= end) ? 0xFF55FF55 : 0xFFFF3333;
        drawRadialLine(guiGraphics, cx, cy, 6, trackRadius + 4, needleAngle, needleColor);

        // Label
        guiGraphics.drawCenteredString(mc.font, "LMB", cx, cy - 4, 0xFFFFFFFF);
        guiGraphics.drawCenteredString(mc.font, "MOUSE", cx, cy + 32, 0xFFAAAAAA);
    }

    private static void drawArcBand(GuiGraphics guiGraphics, int cx, int cy, int rInner, int rOuter, float startAngle, float endAngle, int color) {
        int steps = 28;
        for (int i = 0; i <= steps; i++) {
            float t = (float) i / steps;
            float a = startAngle + (endAngle - startAngle) * t - (float)(Math.PI * 0.5);
            double cos = Math.cos(a);
            double sin = Math.sin(a);
            for (int r = rInner; r <= rOuter; r++) {
                int px = cx + (int) Math.round(r * cos);
                int py = cy + (int) Math.round(r * sin);
                guiGraphics.fill(px, py, px + 2, py + 2, color);
            }
        }
    }

    private static void drawRadialLine(GuiGraphics guiGraphics, int cx, int cy, int rStart, int rEnd, float angleFromTop, int color) {
        float a = angleFromTop - (float)(Math.PI * 0.5);
        double cos = Math.cos(a);
        double sin = Math.sin(a);
        for (int r = rStart; r <= rEnd; r++) {
            int px = cx + (int) Math.round(r * cos);
            int py = cy + (int) Math.round(r * sin);
            guiGraphics.fill(px - 1, py - 1, px + 1, py + 1, color);
        }
    }
    
    private static void drawCircle(GuiGraphics guiGraphics, int x, int y, int radius, int color) {
        // Approximate a hollow circle
        int points = 32;
        for (int i = 0; i < points; i++) {
            double angle1 = 2 * Math.PI * i / points;
            double angle2 = 2 * Math.PI * (i + 1) / points;
            
            int x1 = x + (int) Math.round(radius * Math.cos(angle1));
            int y1 = y + (int) Math.round(radius * Math.sin(angle1));
            int x2 = x + (int) Math.round(radius * Math.cos(angle2));
            int y2 = y + (int) Math.round(radius * Math.sin(angle2));
            
            // Draw a line (approximated by fill)
            guiGraphics.fill(x1, y1, x1 + 1, y1 + 1, color);
            // Connect points to make it look continuous
            guiGraphics.fill((x1+x2)/2, (y1+y2)/2, (x1+x2)/2 + 1, (y1+y2)/2 + 1, color);
        }
    }
}





