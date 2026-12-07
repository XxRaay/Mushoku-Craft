package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.DisturbMagicEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class DisturbMagicRenderer extends EntityRenderer<DisturbMagicEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/block/barrier_wall.png");

    public DisturbMagicRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(DisturbMagicEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(DisturbMagicEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float age = entity.tickCount + partialTicks;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));

        if (entity.isCharging()) {
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, 0.55F, 0.14F, 12, 0.0F, age * 6.0F, 25.0F, 0.0F, 200, 105, 255, 190);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, 0.42F, 0.10F, 12, 0.0F, -age * 7.5F, -30.0F, 35.0F, 255, 215, 95, 175);
        } else {
            float progress = Math.min(1.0F, (entity.getPulseAge() + partialTicks) / 16.0F);
            float r = Math.max(0.6F, entity.getMaxRadius() * progress);
            int alpha = Math.max(15, (int) ((1.0F - progress) * 220.0F));
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, r, 0.65F, 32, 0.0F, age * 3.2F, 0.0F, 0.0F, 195, 95, 255, alpha);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, r * 0.88F, 0.35F, 24, 0.25F, -age * 4.0F, 12.0F, -10.0F, 255, 210, 90, alpha);
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(DisturbMagicEntity entity) {
        return TEXTURE;
    }
}
