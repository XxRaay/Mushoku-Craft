package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mushokucraft.magic.entity.SanctuaryDomeEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class SanctuaryDomeRenderer extends EntityRenderer<SanctuaryDomeEntity> {

    private static final ResourceLocation DOME_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/block/barrier_wall.png");
    private static final ResourceLocation CIRCLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/barrier_ground.png");

    public SanctuaryDomeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(SanctuaryDomeEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(SanctuaryDomeEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        float age = entity.tickCount + partialTicks;
        float r = entity.getDomeRadius();
        float ratio = entity.getHealthRatio();
        int baseAlpha = entity.isCharging() ? 75 : (int) (75 + ratio * 65);

        VertexConsumer circleConsumer = buffer.getBuffer(RenderType.entityTranslucent(CIRCLE_TEXTURE));
        BarrierRenderHelper.renderGroundQuad(poseStack, circleConsumer, r * 0.98F, age * 0.6F, 255, 215, 95, Math.min(200, baseAlpha + 40));

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 0.35F));
        VertexConsumer domeConsumer = buffer.getBuffer(RenderType.entityTranslucent(DOME_TEXTURE));
        Matrix4f mat = poseStack.last().pose();
        float uvScroll = age * 0.008F;

        BarrierRenderHelper.renderHemisphereShell(domeConsumer, mat, r, 12, 24, uvScroll, 255, 210, 90, baseAlpha, false);
        BarrierRenderHelper.renderHemisphereShell(domeConsumer, mat, r * 0.982F, 12, 24, uvScroll, 255, 230, 140, (int) (baseAlpha * 0.75F), true);
        poseStack.popPose();

        BarrierRenderHelper.renderOrbitalBand(poseStack, domeConsumer, r * 1.01F, 0.22F, 32, r * 0.35F, age * 1.1F, 16.0F, 0.0F, 255, 235, 130, Math.min(220, baseAlpha + 40));

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(SanctuaryDomeEntity entity) {
        return DOME_TEXTURE;
    }
}
