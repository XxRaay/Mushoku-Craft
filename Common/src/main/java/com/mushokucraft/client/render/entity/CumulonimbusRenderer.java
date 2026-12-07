package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mushokucraft.client.render.model.CumulonimbusModel;
import com.mushokucraft.magic.entity.CumulonimbusStormEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class CumulonimbusRenderer extends EntityRenderer<CumulonimbusStormEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/cumulonimbus.png");

    private final CumulonimbusModel model;

    public CumulonimbusRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new CumulonimbusModel(context.bakeLayer(CumulonimbusModel.LAYER_LOCATION));
    }

    @Override
    public void render(CumulonimbusStormEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        float ageInTicks = entity.tickCount + partialTicks;
        float charge = entity.getChargeScale();
        float xzScale = CumulonimbusStormEntity.getCloudScale(charge);
        float yScale = xzScale * 0.6F;

        // Hover high overhead in the sky without obstructing the caster's view
        poseStack.translate(0.0F, 22.0F, 0.0F);
        poseStack.scale(xzScale, yScale, xzScale);
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        poseStack.translate(0.0F, -1.5F, 0.0F);

        this.model.setupAnim(entity, 0.0F, 0.0F, ageInTicks, 0.0F, 0.0F);

        int fullBright = 0xF000F0;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
        this.model.renderToBuffer(poseStack, consumer, fullBright, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public boolean shouldRender(CumulonimbusStormEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(CumulonimbusStormEntity entity) {
        return TEXTURE;
    }
}
