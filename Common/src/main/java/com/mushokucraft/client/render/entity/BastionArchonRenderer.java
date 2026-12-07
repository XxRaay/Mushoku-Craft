package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.client.render.model.BastionArchonModel;
import com.mushokucraft.entity.monster.BastionArchonEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BastionArchonRenderer extends GeoEntityRenderer<BastionArchonEntity> {
    private static final ResourceLocation DOME_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/block/barrier_wall.png");

    public BastionArchonRenderer(EntityRendererProvider.Context context) {
        super(context, new BastionArchonModel<>());
        this.shadowRadius = 1.0F;
    }

    @Override
    public void render(BastionArchonEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        if (entity.isDomeActive() && !entity.isDeadOrDying() && !entity.isInvisible()) {
            poseStack.pushPose();
            float age = entity.tickCount + partialTick;
            float uvScroll = -age * 0.03F;
            VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucent(DOME_TEXTURE));
            BarrierRenderHelper.renderHemisphereShell(consumer, poseStack.last().pose(), 3.95F, 12, 20, uvScroll, 255, 205, 75, 90, false);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, 4.15F, 0.24F, 12, 2.05F, age * 2.5F, 18.0F, 12.0F, 90, 235, 255, 130);
            BarrierRenderHelper.renderOrbitalBand(poseStack, consumer, 4.05F, 0.18F, 12, 1.95F, -age * 2.1F, -20.0F, -14.0F, 255, 215, 85, 120);
            poseStack.popPose();
        }
    }

    @Override
    protected float getDeathMaxRotation(BastionArchonEntity animatable) {
        return 0.0F;
    }
}
