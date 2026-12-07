package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.client.render.model.ManatiteHydraModel;
import com.mushokucraft.entity.monster.ManatiteHydraEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ManatiteHydraRenderer extends GeoEntityRenderer<ManatiteHydraEntity> {
    private static final ResourceLocation AURA_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/block/barrier_wall.png");

    public ManatiteHydraRenderer(EntityRendererProvider.Context context) {
        super(context, new ManatiteHydraModel<>());
        this.shadowRadius = 1.4F;
    }

    @Override
    public void render(ManatiteHydraEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        if (entity.isEnraged() && !entity.isDeadOrDying() && !entity.isInvisible()) {
            poseStack.pushPose();
            float age = entity.tickCount + partialTick;
            VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucent(AURA_TEXTURE));
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, 2.2F, 0.28F, 16, 1.3F, age * 2.8F, 12.0F, 8.0F, 175, 70, 255, 85);
            poseStack.popPose();
        }
    }

    @Override
    protected float getDeathMaxRotation(ManatiteHydraEntity animatable) {
        return 0.0F;
    }
}
