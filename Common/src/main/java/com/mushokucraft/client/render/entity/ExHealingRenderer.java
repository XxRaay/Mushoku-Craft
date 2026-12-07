package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.ExHealingEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class ExHealingRenderer extends EntityRenderer<ExHealingEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/healing_aura.png");

    public ExHealingRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(ExHealingEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(ExHealingEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float age = entity.tickCount + partialTicks;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));

        if (entity.isCharging()) {
            float s = 0.35F + Math.min(0.5F, entity.getChargeScale() * 0.2F);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, s, 0.14F, 16, 0.0F, age * 6.5F, 30.0F, 0.0F, 80, 255, 170, 220);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, s * 1.15F, 0.12F, 16, 0.0F, -age * 5.0F, -30.0F, 25.0F, 255, 220, 100, 200);
        } else {
            float progress = Math.min(1.0F, age / 34.0F);
            int alpha = Math.max(20, (int) ((1.0F - progress * 0.85F) * 230.0F));
            float riseY = 0.25F + progress * 1.6F;
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, 0.95F, 0.28F, 18, riseY, age * 5.5F, 8.0F, 0.0F, 85, 255, 170, alpha);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, 0.80F, 0.22F, 18, riseY + 0.35F, -age * 6.5F, -10.0F, 12.0F, 255, 225, 110, alpha);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, 1.15F, 0.10F, 20, 0.15F, age * 3.0F, 0.0F, 0.0F, 110, 255, 210, alpha);
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ExHealingEntity entity) {
        return TEXTURE;
    }
}
