package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mushokucraft.client.render.model.FlamePillarModel;
import com.mushokucraft.magic.entity.FlamePillarEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class FlamePillarRenderer extends EntityRenderer<FlamePillarEntity> {
    private static final ResourceLocation GROUND_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/flame_pillar_ground.png");
    private static final ResourceLocation PILLAR_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/flame_pillar.png");

    private final FlamePillarModel model;

    public FlamePillarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new FlamePillarModel(context.bakeLayer(FlamePillarModel.LAYER_LOCATION));
    }

    @Override
    public void render(FlamePillarEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        float ageInTicks = entity.tickCount + partialTicks;
        float charge = entity.getChargeScale();
        float widthScale = 1.0f + (charge - 1.0f) * 0.45f;
        float heightScale = 1.0f + (charge - 1.0f) * 0.6f;
        int fullBright = 0xF000F0;

        // 1. Render glowing ground summoning rune with full UV and dynamic rotation
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.02F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(ageInTicks * 2.5F));

        float r = 2.4F * widthScale;
        VertexConsumer runeConsumer = buffer.getBuffer(RenderType.entityTranslucent(GROUND_TEXTURE));
        int runeAlpha = entity.isCharging() ? Math.min(255, (int)(180 + charge * 35)) : 230;

        Matrix4f mat = poseStack.last().pose();
        // Top face
        runeConsumer.addVertex(mat, -r, 0.0F, -r).setColor(255, 255, 255, runeAlpha).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0.0F, 1.0F, 0.0F);
        runeConsumer.addVertex(mat, -r, 0.0F, r).setColor(255, 255, 255, runeAlpha).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0.0F, 1.0F, 0.0F);
        runeConsumer.addVertex(mat, r, 0.0F, r).setColor(255, 255, 255, runeAlpha).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0.0F, 1.0F, 0.0F);
        runeConsumer.addVertex(mat, r, 0.0F, -r).setColor(255, 255, 255, runeAlpha).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0.0F, 1.0F, 0.0F);

        // Bottom face
        runeConsumer.addVertex(mat, r, -0.005F, -r).setColor(255, 255, 255, runeAlpha).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0.0F, -1.0F, 0.0F);
        runeConsumer.addVertex(mat, r, -0.005F, r).setColor(255, 255, 255, runeAlpha).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0.0F, -1.0F, 0.0F);
        runeConsumer.addVertex(mat, -r, -0.005F, r).setColor(255, 255, 255, runeAlpha).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0.0F, -1.0F, 0.0F);
        runeConsumer.addVertex(mat, -r, -0.005F, -r).setColor(255, 255, 255, runeAlpha).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullBright).setNormal(0.0F, -1.0F, 0.0F);
        poseStack.popPose();

        // 2. If actively erupting, render the roaring 3D Blockbench Flame Pillar model
        if (entity.isErupting()) {
            poseStack.pushPose();
            poseStack.scale(1.3F * widthScale, 1.05F * heightScale, 1.3F * widthScale);
            poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
            poseStack.translate(0.0F, -1.5F, 0.0F);

            this.model.setupAnim(entity, 0.0F, 0.0F, ageInTicks, 0.0F, 0.0F);
            VertexConsumer pillarConsumer = buffer.getBuffer(RenderType.entityTranslucent(PILLAR_TEXTURE));
            this.model.renderToBuffer(poseStack, pillarConsumer, fullBright, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            poseStack.popPose();
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public boolean shouldRender(FlamePillarEntity entity, net.minecraft.client.renderer.culling.Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(FlamePillarEntity entity) {
        return PILLAR_TEXTURE;
    }
}
