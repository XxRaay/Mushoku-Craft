package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mushokucraft.client.render.model.RunicBulwarkModel;
import com.mushokucraft.magic.entity.RunicBulwarkEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class RunicBulwarkRenderer extends EntityRenderer<RunicBulwarkEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/runic_bulwark.png");

    private final RunicBulwarkModel model;

    public RunicBulwarkRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new RunicBulwarkModel(context.bakeLayer(RunicBulwarkModel.LAYER_LOCATION));
    }

    @Override
    public boolean shouldRender(RunicBulwarkEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(RunicBulwarkEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        float scale = 1.0f + Math.max(0.0f, entity.getChargeScale() - 1.0f) * 0.35f;
        float wallYaw = entity.getWallYaw();

        poseStack.mulPose(Axis.YP.rotationDegrees(-wallYaw));
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        poseStack.translate(0.0F, -1.5F, 0.0F);

        int fullBright = 0xF000F0;
        VertexConsumer frameConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.model.renderFrame(poseStack, frameConsumer, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);

        float ratio = entity.getHealthRatio();
        int alpha = entity.isCharging() ? 140 : (int) (130 + ratio * 95);
        int shieldColor = (alpha << 24) | 0xFFE588;
        VertexConsumer shieldConsumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
        this.model.renderShield(poseStack, shieldConsumer, fullBright, OverlayTexture.NO_OVERLAY, shieldColor);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(RunicBulwarkEntity entity) {
        return TEXTURE;
    }
}
