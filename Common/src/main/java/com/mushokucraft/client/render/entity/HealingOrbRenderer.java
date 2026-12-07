package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.HealingOrbEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class HealingOrbRenderer extends EntityRenderer<HealingOrbEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/healing_aura.png");

    public HealingOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(HealingOrbEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(HealingOrbEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float age = entity.tickCount + partialTicks;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));

        if (entity.isCharging()) {
            float s = 0.25F + Math.min(0.45F, entity.getChargeScale() * 0.18F);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, s, 0.12F, 12, 0.0F, age * 5.0F, 22.0F, 15.0F, 95, 255, 165, 210);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, s * 0.85F, 0.10F, 12, 0.0F, -age * 6.0F, -22.0F, 25.0F, 255, 225, 115, 190);
        } else {
            float progress = Math.min(1.0F, age / 24.0F);
            int alpha = Math.max(20, (int) ((1.0F - progress * 0.8F) * 220.0F));
            float r = 0.75F + progress * 0.35F;
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, r, 0.22F, 14, 0.9F, age * 4.5F, 15.0F, 0.0F, 90, 255, 160, alpha);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, r * 0.88F, 0.16F, 14, 1.1F, -age * 5.2F, -15.0F, 18.0F, 255, 225, 115, alpha);
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(HealingOrbEntity entity) {
        return TEXTURE;
    }
}
