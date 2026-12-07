package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.AegisWardEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class AegisWardRenderer extends EntityRenderer<AegisWardEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/block/barrier_wall.png");

    public AegisWardRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(AegisWardEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(AegisWardEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float age = entity.tickCount + partialTicks;
        float ratio = entity.getWardRatio();
        int alpha = entity.isCharging() ? 110 : Math.max(60, (int) (95 + ratio * 85));

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(TEXTURE));
        BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, 0.92F, 0.24F, 6, 1.05F, age * 2.4F, 14.0F, 0.0F, 255, 210, 85, alpha);
        BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, 0.98F, 0.16F, 6, 1.0F, -age * 1.9F, -18.0F, 20.0F, 255, 235, 140, (int) (alpha * 0.85F));
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(AegisWardEntity entity) {
        return TEXTURE;
    }
}
