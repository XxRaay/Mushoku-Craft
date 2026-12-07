package com.mushokucraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.client.input.ClientCastState;
import com.mushokucraft.init.ModSpells;
import com.mushokucraft.magic.Spell;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders floating incantation text and a school-colored arcane frame above casting players in 3D world space.
 */
public final class CastIncantationWorldRenderer {

    private CastIncantationWorldRenderer() {
    }

    public static void render(Minecraft mc, DeltaTracker deltaTracker, Camera camera, MultiBufferSource.BufferSource bufferSource) {
        if (mc.level == null || mc.player == null) {
            return;
        }
        float partialTick = deltaTracker != null ? deltaTracker.getGameTimeDeltaPartialTick(true) : 0.0f;
        Vec3 camPos = camera.getPosition();

        for (Player player : mc.level.players()) {
            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }
            ResourceLocation spellId = null;
            float progress = 0.0f;
            float alpha = 1.0f;

            if (player == mc.player) {
                if (mc.options.getCameraType().isFirstPerson()) {
                    continue;
                }
                if (ClientCastState.isCasting && ClientCastState.currentSpell != null) {
                    spellId = ClientCastState.currentSpell;
                    progress = ClientCastState.getCastProgress(partialTick);
                } else if (ClientCastState.fadeOutTimer > 0 && ClientCastState.currentSpell != null && !ClientCastState.hasFizzled) {
                    spellId = ClientCastState.currentSpell;
                    progress = 1.0f;
                    alpha = Math.max(0.0f, Math.min(1.0f, (ClientCastState.fadeOutTimer - partialTick) / 40.0f));
                }
            } else {
                if (player.distanceToSqr(camPos) > 48.0 * 48.0) {
                    continue;
                }
                RemoteCastTracker.RemoteCast remote = RemoteCastTracker.get(player.getUUID());
                if (remote != null) {
                    spellId = remote.spellId();
                    progress = remote.getProgress();
                }
            }

            if (spellId == null || alpha <= 0.02f) {
                continue;
            }
            Spell spell = ModSpells.SPELLS.get(spellId);
            if (spell == null) {
                continue;
            }
            renderOverheadIncantation(mc, camera, bufferSource, player, spell, progress, alpha, partialTick, camPos);
        }
    }

    private static void renderOverheadIncantation(
            Minecraft mc,
            Camera camera,
            MultiBufferSource.BufferSource bufferSource,
            Player player,
            Spell spell,
            float progress,
            float alpha,
            float partialTick,
            Vec3 camPos
    ) {
        String fullText = I18n.get(spell.getIncantationKey());
        if (fullText == null || fullText.isEmpty()) {
            return;
        }
        String cleanText = fullText.replace("\r", "");
        String[] rawLines = cleanText.split("\n");
        List<String> lines = new ArrayList<>();
        for (String l : rawLines) {
            String trimmed = l.trim();
            if (!trimmed.isEmpty()) {
                lines.add(trimmed);
            }
        }
        if (lines.isEmpty()) {
            return;
        }

        int totalChars = 0;
        for (String l : lines) {
            totalChars += l.length();
        }
        int charsToShow = Math.max(1, (int) (totalChars * Mth.clamp(progress, 0.0f, 1.0f)));
        String activeLine = "";
        int remaining = charsToShow;
        for (String l : lines) {
            if (remaining <= l.length()) {
                activeLine = l.substring(0, remaining);
                break;
            }
            remaining -= l.length();
            activeLine = l;
        }
        if (activeLine.length() > 44) {
            activeLine = "..." + activeLine.substring(activeLine.length() - 41);
        }

        String title = Component.translatable("spell.mushokucraft." + spell.getId().getPath()).getString();

        double px = Mth.lerp(partialTick, player.xo, player.getX()) - camPos.x;
        double bob = Math.sin((player.tickCount + partialTick) * 0.12) * 0.04;
        double py = Mth.lerp(partialTick, player.yo, player.getY()) + player.getBbHeight() + 0.62 + bob - camPos.y;
        double pz = Mth.lerp(partialTick, player.zo, player.getZ()) - camPos.z;

        PoseStack poseStack = new PoseStack();
        poseStack.pushPose();
        poseStack.translate(px, py, pz);
        poseStack.mulPose(camera.rotation());
        poseStack.scale(0.022f, -0.022f, 0.022f);

        Font font = mc.font;
        int titleW = font.width(title);
        int lineW = font.width(activeLine);
        int boxW = Math.max(titleW, lineW) + 14;
        int halfW = boxW / 2;
        int boxTop = -14;
        int boxBottom = 13;

        int schoolColor = spell.getSchool().getColor() & 0xFFFFFF;
        int a = (int) (alpha * 255.0f) & 0xFF;
        int bgA = (int) (alpha * 155.0f) & 0xFF;
        int borderColor = (a << 24) | schoolColor;
        int bgColor = (bgA << 24) | 0x0E0E14;

        Matrix4f mat = poseStack.last().pose();
        VertexConsumer vc = bufferSource.getBuffer(RenderType.guiOverlay());
        fillQuad(vc, mat, -halfW, boxTop, halfW, boxBottom, bgColor);
        fillQuad(vc, mat, -halfW, boxTop - 1, halfW, boxTop, borderColor);
        fillQuad(vc, mat, -halfW, boxBottom, halfW, boxBottom + 1, borderColor);

        int titleColor = (a << 24) | schoolColor;
        int textColor = (a << 24) | 0xF5F5FF;

        font.drawInBatch(title, -titleW / 2.0f, -11.0f, titleColor, false, mat, bufferSource, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        font.drawInBatch(activeLine, -lineW / 2.0f, 1.0f, textColor, false, mat, bufferSource, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);

        poseStack.popPose();
    }

    private static void fillQuad(VertexConsumer vc, Matrix4f mat, float x1, float y1, float x2, float y2, int argb) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        vc.addVertex(mat, x1, y1, 0.0f).setColor(r, g, b, a);
        vc.addVertex(mat, x1, y2, 0.0f).setColor(r, g, b, a);
        vc.addVertex(mat, x2, y2, 0.0f).setColor(r, g, b, a);
        vc.addVertex(mat, x2, y1, 0.0f).setColor(r, g, b, a);
    }
}
