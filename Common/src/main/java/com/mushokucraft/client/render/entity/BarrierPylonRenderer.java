package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mushokucraft.entity.monster.BarrierPylonEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class BarrierPylonRenderer extends EntityRenderer<BarrierPylonEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/block/barrier_wall.png");

    public BarrierPylonRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.45F;
    }

    @Override
    public boolean shouldRender(BarrierPylonEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(BarrierPylonEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float age = entity.tickCount + partialTick + entity.getVisualPhase() * 10.0F;
        float bob = Mth.sin(age * 0.14F) * 0.12F;

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));

        // Inner floating octahedron crystal
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.95F + bob, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 3.0F));
        Matrix4f mat = poseStack.last().pose();
        renderCrystalDiamond(consumer, mat, 0.42F, 0.72F, 80, 235, 255, 220);
        poseStack.popPose();

        // Outer rotating golden/cyan orbital Kekkai rings
        BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, 0.85F, 0.12F, 8, 0.95F + bob, age * 2.8F, 22.0F, 12.0F, 255, 210, 85, 165);
        BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, 0.92F, 0.10F, 8, 0.95F + bob, -age * 2.2F, -24.0F, -16.0F, 90, 230, 255, 145);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static void renderCrystalDiamond(VertexConsumer consumer, Matrix4f mat, float rx, float ry, int r, int g, int b, int a) {
        float[][] pts = {
                { rx, 0.0F, 0.0F },
                { 0.0F, 0.0F, rx },
                { -rx, 0.0F, 0.0F },
                { 0.0F, 0.0F, -rx }
        };
        for (int i = 0; i < 4; i++) {
            float[] p1 = pts[i];
            float[] p2 = pts[(i + 1) % 4];
            // Outward-wound upper pyramid quad
            addTriQuad(consumer, mat, 0.0F, ry, 0.0F, p2[0], p2[1], p2[2], p1[0], p1[1], p1[2], r, g, b, a);
            // Outward-wound lower pyramid quad
            addTriQuad(consumer, mat, 0.0F, -ry, 0.0F, p1[0], p1[1], p1[2], p2[0], p2[1], p2[2], Math.max(0, r - 30), Math.max(0, g - 35), b, a);
        }
    }

    private static void addTriQuad(VertexConsumer c, Matrix4f mat,
                                   float x0, float y0, float z0,
                                   float x1, float y1, float z1,
                                   float x2, float y2, float z2,
                                   int r, int g, int b, int a) {
        float ux = x1 - x0;
        float uy = y1 - y0;
        float uz = z1 - z0;
        float vx = x2 - x0;
        float vy = y2 - y0;
        float vz = z2 - z0;
        float nx = uy * vz - uz * vy;
        float ny = uz * vx - ux * vz;
        float nz = ux * vy - uy * vx;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 1.0E-5F) {
            nx /= len;
            ny /= len;
            nz /= len;
        } else {
            nx = 0.0F;
            ny = 1.0F;
            nz = 0.0F;
        }
        c.addVertex(mat, x0, y0, z0).setColor(r, g, b, a).setUv(0.5F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(BarrierRenderHelper.FULL_BRIGHT).setNormal(nx, ny, nz);
        c.addVertex(mat, x1, y1, z1).setColor(r, g, b, a).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(BarrierRenderHelper.FULL_BRIGHT).setNormal(nx, ny, nz);
        c.addVertex(mat, x2, y2, z2).setColor(r, g, b, a).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(BarrierRenderHelper.FULL_BRIGHT).setNormal(nx, ny, nz);
        c.addVertex(mat, x0, y0, z0).setColor(r, g, b, a).setUv(0.5F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(BarrierRenderHelper.FULL_BRIGHT).setNormal(nx, ny, nz);
    }

    @Override
    public ResourceLocation getTextureLocation(BarrierPylonEntity entity) {
        return TEXTURE;
    }
}
