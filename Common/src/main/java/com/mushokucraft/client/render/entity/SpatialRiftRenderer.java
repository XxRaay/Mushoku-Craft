package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.entity.monster.SpatialRiftEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class SpatialRiftRenderer extends EntityRenderer<SpatialRiftEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/block/barrier_wall.png");

    public SpatialRiftRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(SpatialRiftEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(SpatialRiftEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float age = entity.tickCount + partialTick;
        float radius = entity.getRadius();
        int telegraph = Math.max(1, entity.getTelegraphTicks());
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));

        if (!entity.isErupting()) {
            float prog = Math.min(1.0F, (entity.getAge() + partialTick) / telegraph);
            int alpha = 95 + (int) (prog * 115.0F);
            BarrierRenderHelper.renderGroundQuad(poseStack, consumer, radius * (0.45F + 0.55F * prog), age * 4.5F, 165, 65, 255, alpha);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, radius, 0.14F, 20, 0.18F, age * 3.8F, 0.0F, 0.0F, 210, 95, 255, alpha);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, radius * 0.65F, 0.10F, 16, 0.35F, -age * 5.0F, 12.0F, -10.0F, 240, 160, 255, (int) (alpha * 0.85F));
        } else {
            int active = Math.max(1, entity.getActiveTicks());
            float decay = Math.max(0.0F, 1.0F - ((entity.getAge() - telegraph + partialTick) / active));
            int alpha = Math.max(25, (int) (220.0F * decay));
            BarrierRenderHelper.renderGroundQuad(poseStack, consumer, radius * 1.08F, age * 7.5F, 185, 70, 255, alpha);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, radius * 0.75F, 1.25F, 20, 1.25F, age * 6.0F, 0.0F, 0.0F, 165, 55, 245, alpha);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, radius * 0.42F, 1.65F, 16, 1.65F, -age * 7.5F, 8.0F, -8.0F, 235, 130, 255, alpha);
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(SpatialRiftEntity entity) {
        return TEXTURE;
    }
}
