package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mushokucraft.client.render.model.IcicleModel;
import com.mushokucraft.magic.entity.IcicleEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class IcicleRenderer extends EntityRenderer<IcicleEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/icicle.png");
    private final IcicleModel<IcicleEntity> model;

    public IcicleRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
        this.model = new IcicleModel<>(pContext.bakeLayer(IcicleModel.LAYER_LOCATION));
    }

    @Override
    public void render(IcicleEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        pPoseStack.pushPose();
        pPoseStack.translate(0.0F, 0.90F, 0.0F);
        pPoseStack.scale(1.25F, 1.25F, 1.25F);
        // Flip Y from Blockbench EntityModel space (+Y down) so the sharp tip points downward
        pPoseStack.mulPose(Axis.XP.rotationDegrees(180.0F));

        float ageInTicks = pEntity.tickCount + pPartialTicks;
        this.model.setupAnim(pEntity, 0.0F, 0.0F, ageInTicks, 0.0F, 0.0F);

        int fullBright = 0xF000F0;
        VertexConsumer vertexconsumer = pBuffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
        this.model.renderToBuffer(pPoseStack, vertexconsumer, fullBright, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);

        pPoseStack.popPose();
        super.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(IcicleEntity pEntity) {
        return TEXTURE;
    }
}
