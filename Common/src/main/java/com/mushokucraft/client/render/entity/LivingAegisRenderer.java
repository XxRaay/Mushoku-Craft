package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.client.render.model.LivingAegisModel;
import com.mushokucraft.entity.monster.LivingAegisEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class LivingAegisRenderer extends GeoEntityRenderer<LivingAegisEntity> {
    private static final ResourceLocation WARD_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/block/barrier_wall.png");

    public LivingAegisRenderer(EntityRendererProvider.Context context) {
        super(context, new LivingAegisModel<>());
        this.shadowRadius = 0.65F;
    }

    @Override
    public void render(LivingAegisEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        if (entity.isShieldActive() && !entity.isDeadOrDying() && !entity.isInvisible()) {
            poseStack.pushPose();
            float age = entity.tickCount + partialTick;
            VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucent(WARD_TEXTURE));
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, 1.05F, 0.16F, 8, 1.15F, age * 2.2F, 10.0F, -6.0F, 75, 225, 255, 95);
            poseStack.popPose();
        }
    }

    @Override
    protected float getDeathMaxRotation(LivingAegisEntity animatable) {
        return 0.0F;
    }
}
