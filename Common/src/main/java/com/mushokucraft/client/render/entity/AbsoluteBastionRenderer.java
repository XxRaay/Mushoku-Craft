package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mushokucraft.magic.entity.AbsoluteBastionEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class AbsoluteBastionRenderer extends EntityRenderer<AbsoluteBastionEntity> {

    private static final ResourceLocation DOME_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/block/barrier_wall.png");
    private static final ResourceLocation CIRCLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/barrier_ground.png");

    public AbsoluteBastionRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(AbsoluteBastionEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(AbsoluteBastionEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        float age = entity.tickCount + partialTicks;
        float r = entity.getBastionRadius();

        VertexConsumer circleConsumer = buffer.getBuffer(RenderType.entityTranslucent(CIRCLE_TEXTURE));
        BarrierRenderHelper.renderGroundQuad(poseStack, circleConsumer, r, age * 0.55F, 255, 225, 115, 210);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 0.3F));
        VertexConsumer domeConsumer = buffer.getBuffer(RenderType.entityTranslucent(DOME_TEXTURE));
        Matrix4f mat = poseStack.last().pose();
        float uvScroll = age * 0.01F;

        // Outer golden imperial fortress dome + inner bright ivory-gold resonance shell
        BarrierRenderHelper.renderHemisphereShell(domeConsumer, mat, r, 16, 32, uvScroll, 255, 215, 95, 130, false);
        BarrierRenderHelper.renderHemisphereShell(domeConsumer, mat, r * 0.985F, 16, 32, -uvScroll, 255, 245, 185, 95, true);
        poseStack.popPose();

        // Twin interlocking Saint-rank sacred orbital rings
        BarrierRenderHelper.renderOrbitalBand(poseStack, domeConsumer, r * 1.012F, 0.32F, 36, r * 0.42F, age * 1.4F, 24.0F, 0.0F, 255, 235, 145, 185);
        BarrierRenderHelper.renderOrbitalBand(poseStack, domeConsumer, r * 1.022F, 0.28F, 36, r * 0.42F, -age * 1.1F, -24.0F, 32.0F, 255, 250, 210, 175);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(AbsoluteBastionEntity entity) {
        return DOME_TEXTURE;
    }
}
