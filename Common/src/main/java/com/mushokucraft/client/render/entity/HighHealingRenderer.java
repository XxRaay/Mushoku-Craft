package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.HighHealingEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class HighHealingRenderer extends EntityRenderer<HighHealingEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/healing_aura.png");
    private static final ResourceLocation CIRCLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/barrier_ground.png");

    public HighHealingRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(HighHealingEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(HighHealingEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float age = entity.tickCount + partialTicks;
        float maxR = entity.getEffectRadius();
        VertexConsumer circleConsumer = buffer.getBuffer(RenderType.entityTranslucent(CIRCLE_TEXTURE));

        if (entity.isCharging()) {
            BarrierRenderHelper.renderGroundQuad(poseStack, circleConsumer, maxR, age * 1.4F, 90, 255, 195, 130);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, maxR * 0.45F, 0.18F, 20, 0.45F, -age * 3.5F, 0.0F, 0.0F, 255, 225, 115, 145);
        } else {
            float progress = Math.min(1.0F, (entity.getActiveTicks() + partialTicks) / 36.0F);
            float waveR = Math.max(0.8F, maxR * Math.min(1.0F, progress * 1.35F));
            int alpha = Math.max(15, (int) ((1.0F - progress) * 225.0F));
            BarrierRenderHelper.renderGroundQuad(poseStack, circleConsumer, maxR, age * 1.8F, 80, 255, 195, alpha);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, waveR, 0.55F, 28, 0.45F + progress * 1.2F, age * 3.2F, 0.0F, 0.0F, 70, 255, 220, alpha);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, waveR * 0.72F, 0.35F, 24, 0.85F + progress * 1.6F, -age * 4.0F, 8.0F, -8.0F, 255, 230, 120, alpha);
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(HighHealingEntity entity) {
        return TEXTURE;
    }
}
