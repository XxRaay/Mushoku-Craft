package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Shared geometric rendering helpers for Barrier Magic domes, orbital ward rings,
 * and ground mandalas.
 */
public final class BarrierRenderHelper {

    public static final int FULL_BRIGHT = 0xF000F0;

    private BarrierRenderHelper() {
    }

    public static void renderHemisphereShell(VertexConsumer consumer, Matrix4f mat, float r,
                                             int rings, int slices, float uvScroll,
                                             int red, int green, int blue, int baseAlpha,
                                             boolean invertNormals) {
        float normalDir = invertNormals ? -1.0F : 1.0F;

        for (int i = 0; i < rings; i++) {
            float phi1 = (i / (float) rings) * (Mth.PI * 0.5F);
            float phi2 = ((i + 1) / (float) rings) * (Mth.PI * 0.5F);

            float y1 = r * Mth.sin(phi1);
            float y2 = r * Mth.sin(phi2);
            float r1 = r * Mth.cos(phi1);
            float r2 = r * Mth.cos(phi2);

            float v1 = (i / (float) rings) * 2.0F + uvScroll;
            float v2 = ((i + 1) / (float) rings) * 2.0F + uvScroll;

            float t1 = (float) i / rings;
            float t2 = (float) (i + 1) / rings;
            int a1 = Math.max(10, (int) (baseAlpha * (1.15F - t1 * 0.45F)));
            int a2 = Math.max(10, (int) (baseAlpha * (1.15F - t2 * 0.45F)));

            for (int j = 0; j < slices; j++) {
                float theta1 = (j / (float) slices) * (Mth.PI * 2.0F);
                float theta2 = ((j + 1) / (float) slices) * (Mth.PI * 2.0F);

                float x11 = r1 * Mth.cos(theta1);
                float z11 = r1 * Mth.sin(theta1);
                float x12 = r1 * Mth.cos(theta2);
                float z12 = r1 * Mth.sin(theta2);
                float x21 = r2 * Mth.cos(theta1);
                float z21 = r2 * Mth.sin(theta1);
                float x22 = r2 * Mth.cos(theta2);
                float z22 = r2 * Mth.sin(theta2);

                float u1 = (j / (float) slices) * 4.0F;
                float u2 = ((j + 1) / (float) slices) * 4.0F;

                if (!invertNormals) {
                    consumer.addVertex(mat, x11, y1, z11).setColor(red, green, blue, a1).setUv(u1, v1)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT)
                            .setNormal(normalDir * (x11 / r), normalDir * (y1 / r), normalDir * (z11 / r));
                    consumer.addVertex(mat, x12, y1, z12).setColor(red, green, blue, a1).setUv(u2, v1)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT)
                            .setNormal(normalDir * (x12 / r), normalDir * (y1 / r), normalDir * (z12 / r));
                    consumer.addVertex(mat, x22, y2, z22).setColor(red, green, blue, a2).setUv(u2, v2)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT)
                            .setNormal(normalDir * (x22 / r), normalDir * (y2 / r), normalDir * (z22 / r));
                    consumer.addVertex(mat, x21, y2, z21).setColor(red, green, blue, a2).setUv(u1, v2)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT)
                            .setNormal(normalDir * (x21 / r), normalDir * (y2 / r), normalDir * (z21 / r));
                } else {
                    consumer.addVertex(mat, x21, y2, z21).setColor(red, green, blue, a2).setUv(u1, v2)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT)
                            .setNormal(normalDir * (x21 / r), normalDir * (y2 / r), normalDir * (z21 / r));
                    consumer.addVertex(mat, x22, y2, z22).setColor(red, green, blue, a2).setUv(u2, v2)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT)
                            .setNormal(normalDir * (x22 / r), normalDir * (y2 / r), normalDir * (z22 / r));
                    consumer.addVertex(mat, x12, y1, z12).setColor(red, green, blue, a1).setUv(u2, v1)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT)
                            .setNormal(normalDir * (x12 / r), normalDir * (y1 / r), normalDir * (z12 / r));
                    consumer.addVertex(mat, x11, y1, z11).setColor(red, green, blue, a1).setUv(u1, v1)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT)
                            .setNormal(normalDir * (x11 / r), normalDir * (y1 / r), normalDir * (z11 / r));
                }
            }
        }
    }

    public static void renderOrbitalBand(PoseStack poseStack, VertexConsumer consumer, float radius,
                                         float halfHeight, int segments, float yOffset, float spinAngle,
                                         float tiltX, float tiltZ, int red, int green, int blue, int alpha) {
        poseStack.pushPose();
        poseStack.translate(0.0F, yOffset, 0.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(tiltX));
        poseStack.mulPose(Axis.ZP.rotationDegrees(tiltZ));
        poseStack.mulPose(Axis.YP.rotationDegrees(spinAngle));

        Matrix4f mat = poseStack.last().pose();
        for (int i = 0; i < segments; i++) {
            float a1 = (float) (i * (2.0 * Math.PI / segments));
            float a2 = (float) ((i + 1) * (2.0 * Math.PI / segments));

            float x1 = radius * Mth.cos(a1);
            float z1 = radius * Mth.sin(a1);
            float x2 = radius * Mth.cos(a2);
            float z2 = radius * Mth.sin(a2);

            float u1 = (float) i / segments * 4.0F;
            float u2 = (float) (i + 1) / segments * 4.0F;

            consumer.addVertex(mat, x1, -halfHeight, z1).setColor(red, green, blue, alpha).setUv(u1, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
            consumer.addVertex(mat, x2, -halfHeight, z2).setColor(red, green, blue, alpha).setUv(u2, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
            consumer.addVertex(mat, x2, halfHeight, z2).setColor(red, green, blue, alpha).setUv(u2, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
            consumer.addVertex(mat, x1, halfHeight, z1).setColor(red, green, blue, alpha).setUv(u1, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
        }
        poseStack.popPose();
    }

    public static void renderGroundQuad(PoseStack poseStack, VertexConsumer consumer, float radius,
                                        float spinAngle, int red, int green, int blue, int alpha) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.03F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(spinAngle));
        Matrix4f mat = poseStack.last().pose();
        consumer.addVertex(mat, -radius, 0.0F, -radius).setColor(red, green, blue, alpha).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(mat, -radius, 0.0F, radius).setColor(red, green, blue, alpha).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(mat, radius, 0.0F, radius).setColor(red, green, blue, alpha).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(mat, radius, 0.0F, -radius).setColor(red, green, blue, alpha).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
        poseStack.popPose();
    }
}
