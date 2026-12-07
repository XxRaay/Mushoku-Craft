package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.SaintHealingEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class SaintHealingRenderer extends EntityRenderer<SaintHealingEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/healing_aura.png");
    private static final ResourceLocation CIRCLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/barrier_ground.png");

    public SaintHealingRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(SaintHealingEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(SaintHealingEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float age = entity.tickCount + partialTicks;
        float r = entity.getSanctumRadius();
        VertexConsumer circleConsumer = buffer.getBuffer(RenderType.entityTranslucent(CIRCLE_TEXTURE));

        if (entity.isCharging()) {
            BarrierRenderHelper.renderGroundQuad(poseStack, circleConsumer, r, age * 1.2F, 100, 255, 185, 135);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, r * 0.45F, 0.25F, 24, 2.2F, -age * 3.0F, 12.0F, 0.0F, 255, 230, 125, 150);
        } else {
            // Ground sacred mandala
            BarrierRenderHelper.renderGroundQuad(poseStack, circleConsumer, r, age * 1.1F, 95, 255, 180, 175);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
            // Ascending celestial pillar rings
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, r * 0.36F, 4.5F, 24, 4.5F, age * 2.0F, 0.0F, 0.0F, 255, 235, 145, 95);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, r * 0.58F, 3.2F, 28, 3.2F, -age * 1.6F, 0.0F, 0.0F, 85, 255, 185, 85);
            // Upper halo and tilted orbital rings
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, r * 0.48F, 0.28F, 28, 6.2F, age * 3.5F, 14.0F, 0.0F, 255, 230, 120, 195);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, r * 0.72F, 0.22F, 32, 1.4F, -age * 2.8F, -10.0F, 12.0F, 105, 255, 200, 165);
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(SaintHealingEntity entity) {
        return TEXTURE;
    }
}
