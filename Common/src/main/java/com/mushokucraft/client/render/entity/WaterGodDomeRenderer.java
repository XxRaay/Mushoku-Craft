package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mushokucraft.entity.WaterGodDomeEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class WaterGodDomeRenderer extends EntityRenderer<WaterGodDomeEntity> {

    private static final ResourceLocation GROUND_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/water_god_ground.png");
    private static final ResourceLocation DOME_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/water_god_dome.png");

    public WaterGodDomeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(WaterGodDomeEntity entity) {
        return DOME_TEXTURE;
    }

    @Override
    public boolean shouldRender(WaterGodDomeEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(WaterGodDomeEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        float ageInTicks = entity.tickCount + partialTicks;
        float r = entity.getRadius();
        boolean isDomain = entity.isDomain();
        int fullBright = 0xF000F0;

        // -------------------------------------------------------------
        // 1. Serene Ground Water Ripple Mandala (elevated to eliminate Z-fighting)
        // -------------------------------------------------------------
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.04F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(ageInTicks * 0.8F));

        VertexConsumer groundConsumer = buffer.getBuffer(RenderType.entityTranslucent(GROUND_TEXTURE));
        Matrix4f groundMat = poseStack.last().pose();
        int groundAlpha = isDomain ? 210 : 165;

        groundConsumer.addVertex(groundMat, -r, 0.0F, -r).setColor(255, 255, 255, groundAlpha).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0.0F, 1.0F, 0.0F);
        groundConsumer.addVertex(groundMat, -r, 0.0F, r).setColor(255, 255, 255, groundAlpha).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0.0F, 1.0F, 0.0F);
        groundConsumer.addVertex(groundMat, r, 0.0F, r).setColor(255, 255, 255, groundAlpha).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0.0F, 1.0F, 0.0F);
        groundConsumer.addVertex(groundMat, r, 0.0F, -r).setColor(255, 255, 255, groundAlpha).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0.0F, 1.0F, 0.0F);

        poseStack.popPose();

        // -------------------------------------------------------------
        // 2. High-Fidelity Crystalline Water Dome (Dual Shell, No Flickering)
        // -------------------------------------------------------------
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(ageInTicks * 0.45F));
        VertexConsumer domeConsumer = buffer.getBuffer(RenderType.entityTranslucent(DOME_TEXTURE));
        Matrix4f domeMat = poseStack.last().pose();

        int rings = 16;
        int slices = 32;
        int baseAlpha = isDomain ? 135 : 100;
        float uvScroll = ageInTicks * 0.012F;

        // Outer Shell (radius = r, facing outwards)
        renderHemisphereShell(domeConsumer, domeMat, r, rings, slices, uvScroll, baseAlpha, fullBright, false);

        // Inner Shell (radius = r * 0.982F, facing inwards - separate depth plane avoids flickering!)
        renderHemisphereShell(domeConsumer, domeMat, r * 0.982F, rings, slices, uvScroll, (int)(baseAlpha * 0.85F), fullBright, true);

        poseStack.popPose();

        // -------------------------------------------------------------
        // 3. Dynamic Orbital Water Ribbons (Flowing Celestial Rings)
        // -------------------------------------------------------------
        renderOrbitalRibbon(poseStack, domeConsumer, r * 1.008F, 0.22F, 36, ageInTicks * 1.6F, 22.0F, 0.0F, fullBright, isDomain);
        renderOrbitalRibbon(poseStack, domeConsumer, r * 1.016F, 0.18F, 36, -ageInTicks * 1.2F, -26.0F, 35.0F, fullBright, isDomain);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private void renderHemisphereShell(VertexConsumer consumer, Matrix4f mat, float r,
                                       int rings, int slices, float uvScroll,
                                       int baseAlpha, int light, boolean invertNormals) {
        float normalDir = invertNormals ? -1.0F : 1.0F;

        for (int i = 0; i < rings; i++) {
            float phi1 = (i / (float) rings) * (Mth.PI * 0.5F);
            float phi2 = ((i + 1) / (float) rings) * (Mth.PI * 0.5F);

            float y1 = r * Mth.sin(phi1);
            float y2 = r * Mth.sin(phi2);
            float r1 = r * Mth.cos(phi1);
            float r2 = r * Mth.cos(phi2);

            float v1 = (i / (float) rings) + uvScroll;
            float v2 = ((i + 1) / (float) rings) + uvScroll;

            // Height-based atmospheric water gradient: bright turquoise rim -> calm azure dome -> crystalline apex
            float t1 = (float) i / rings;
            float t2 = (float) (i + 1) / rings;

            int red1 = (int) Mth.lerp(t1, 50, 140);
            int green1 = (int) Mth.lerp(t1, 230, 220);
            int blue1 = 255;
            int a1 = (int) (baseAlpha * (1.15F - t1 * 0.45F));

            int red2 = (int) Mth.lerp(t2, 50, 140);
            int green2 = (int) Mth.lerp(t2, 230, 220);
            int blue2 = 255;
            int a2 = (int) (baseAlpha * (1.15F - t2 * 0.45F));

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

                float u1 = (j / (float) slices);
                float u2 = ((j + 1) / (float) slices);

                if (!invertNormals) {
                    // Counter-clockwise (outside face)
                    consumer.addVertex(mat, x11, y1, z11).setColor(red1, green1, blue1, a1).setUv(u1, v1)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(normalDir * (x11 / r), normalDir * (y1 / r), normalDir * (z11 / r));
                    consumer.addVertex(mat, x12, y1, z12).setColor(red1, green1, blue1, a1).setUv(u2, v1)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(normalDir * (x12 / r), normalDir * (y1 / r), normalDir * (z12 / r));
                    consumer.addVertex(mat, x22, y2, z22).setColor(red2, green2, blue2, a2).setUv(u2, v2)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(normalDir * (x22 / r), normalDir * (y2 / r), normalDir * (z22 / r));
                    consumer.addVertex(mat, x21, y2, z21).setColor(red2, green2, blue2, a2).setUv(u1, v2)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(normalDir * (x21 / r), normalDir * (y2 / r), normalDir * (z21 / r));
                } else {
                    // Clockwise (inside face)
                    consumer.addVertex(mat, x21, y2, z21).setColor(red2, green2, blue2, a2).setUv(u1, v2)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(normalDir * (x21 / r), normalDir * (y2 / r), normalDir * (z21 / r));
                    consumer.addVertex(mat, x22, y2, z22).setColor(red2, green2, blue2, a2).setUv(u2, v2)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(normalDir * (x22 / r), normalDir * (y2 / r), normalDir * (z22 / r));
                    consumer.addVertex(mat, x12, y1, z12).setColor(red1, green1, blue1, a1).setUv(u2, v1)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(normalDir * (x12 / r), normalDir * (y1 / r), normalDir * (z12 / r));
                    consumer.addVertex(mat, x11, y1, z11).setColor(red1, green1, blue1, a1).setUv(u1, v1)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(normalDir * (x11 / r), normalDir * (y1 / r), normalDir * (z11 / r));
                }
            }
        }
    }

    private void renderOrbitalRibbon(PoseStack poseStack, VertexConsumer consumer, float radius,
                                     float width, int segments, float spinAngle, float tiltX, float tiltZ,
                                     int light, boolean isDomain) {
        poseStack.pushPose();
        poseStack.translate(0.0F, radius * 0.45F, 0.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(tiltX));
        poseStack.mulPose(Axis.ZP.rotationDegrees(tiltZ));
        poseStack.mulPose(Axis.YP.rotationDegrees(spinAngle));

        Matrix4f mat = poseStack.last().pose();
        int ribbonAlpha = isDomain ? 180 : 130;
        float halfW = width * 0.5F;

        for (int i = 0; i < segments; i++) {
            float a1 = (float) (i * (2.0 * Math.PI / segments));
            float a2 = (float) ((i + 1) * (2.0 * Math.PI / segments));

            float x1 = radius * Mth.cos(a1);
            float z1 = radius * Mth.sin(a1);
            float x2 = radius * Mth.cos(a2);
            float z2 = radius * Mth.sin(a2);

            float u1 = (float) i / segments;
            float u2 = (float) (i + 1) / segments;

            // Outside face of ribbon
            consumer.addVertex(mat, x1, -halfW, z1).setColor(0, 240, 255, ribbonAlpha).setUv(u1, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
            consumer.addVertex(mat, x2, -halfW, z2).setColor(0, 240, 255, ribbonAlpha).setUv(u2, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
            consumer.addVertex(mat, x2, halfW, z2).setColor(140, 230, 255, ribbonAlpha).setUv(u2, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
            consumer.addVertex(mat, x1, halfW, z1).setColor(140, 230, 255, ribbonAlpha).setUv(u1, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0F, 1.0F, 0.0F);

            // Inside face of ribbon
            consumer.addVertex(mat, x1, halfW, z1).setColor(140, 230, 255, ribbonAlpha).setUv(u1, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0F, -1.0F, 0.0F);
            consumer.addVertex(mat, x2, halfW, z2).setColor(140, 230, 255, ribbonAlpha).setUv(u2, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0F, -1.0F, 0.0F);
            consumer.addVertex(mat, x2, -halfW, z2).setColor(0, 240, 255, ribbonAlpha).setUv(u2, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0F, -1.0F, 0.0F);
            consumer.addVertex(mat, x1, -halfW, z1).setColor(0, 240, 255, ribbonAlpha).setUv(u1, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0F, -1.0F, 0.0F);
        }

        poseStack.popPose();
    }
}
