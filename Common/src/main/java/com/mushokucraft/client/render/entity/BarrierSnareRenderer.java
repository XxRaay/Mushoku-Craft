package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.entity.monster.BarrierSnareEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class BarrierSnareRenderer extends EntityRenderer<BarrierSnareEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/block/barrier_wall.png");

    public BarrierSnareRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(BarrierSnareEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(BarrierSnareEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float age = entity.tickCount + partialTick;
        float radius = entity.getRadius();
        int telegraph = Math.max(1, entity.getTelegraphTicks());
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));

        if (!entity.isLocked()) {
            float prog = Math.min(1.0F, (entity.getAge() + partialTick) / telegraph);
            int alpha = 85 + (int) (prog * 115.0F);
            BarrierRenderHelper.renderGroundQuad(poseStack, consumer, radius * prog, age * 3.0F, 255, 210, 85, alpha);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, radius, 0.12F, 8, 0.2F, age * 2.5F, 0.0F, 0.0F, 80, 230, 255, alpha);
        } else {
            int dur = Math.max(1, entity.getDurationTicks());
            float decay = Math.max(0.2F, 1.0F - ((entity.getAge() - telegraph + partialTick) / dur) * 0.65F);
            int alpha = (int) (185.0F * decay);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, radius, 0.95F, 8, 0.95F, age * 1.2F, 0.0F, 0.0F, 255, 205, 80, (int) (alpha * 0.72F));
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, radius * 1.04F, 0.16F, 8, 1.9F, -age * 2.8F, 0.0F, 0.0F, 90, 235, 255, alpha);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, radius * 1.04F, 0.16F, 8, 0.25F, age * 2.8F, 0.0F, 0.0F, 90, 235, 255, alpha);
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(BarrierSnareEntity entity) {
        return TEXTURE;
    }
}
