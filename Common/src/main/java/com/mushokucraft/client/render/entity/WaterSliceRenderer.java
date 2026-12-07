package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mushokucraft.client.render.model.WaterSliceModel;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.magic.entity.WaterSliceEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class WaterSliceRenderer extends EntityRenderer<WaterSliceEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/waterslice.png");

    private final WaterSliceModel model;

    public WaterSliceRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
        this.model = new WaterSliceModel(pContext.bakeLayer(WaterSliceModel.LAYER_LOCATION));
    }

    @Override
    public void render(WaterSliceEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        pPoseStack.pushPose();

        float entityYRot = Mth.lerp(pPartialTicks, pEntity.yRotO, pEntity.getYRot());
        float entityXRot = Mth.lerp(pPartialTicks, pEntity.xRotO, pEntity.getXRot());

        boolean isFirstPersonCharge = pEntity.isCharging()
                && pEntity.getOwner() == Minecraft.getInstance().player
                && Minecraft.getInstance().options.getCameraType().isFirstPerson();

        if (isFirstPersonCharge) {
            double entityX = Mth.lerp(pPartialTicks, pEntity.xo, pEntity.getX());
            double entityY = Mth.lerp(pPartialTicks, pEntity.yo, pEntity.getY());
            double entityZ = Mth.lerp(pPartialTicks, pEntity.zo, pEntity.getZ());

            Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
            double camX = camera.getPosition().x;
            double camY = camera.getPosition().y;
            double camZ = camera.getPosition().z;

            float xRot = camera.getXRot();
            float yRot = camera.getYRot();

            float f = xRot * ((float) Math.PI / 180F);
            float f1 = -yRot * ((float) Math.PI / 180F);
            float f2 = Mth.cos(f1);
            float f3 = Mth.sin(f1);
            float f4 = Mth.cos(f);
            float f5 = Mth.sin(f);

            double exactX = camX + f3 * f4 * 1.2;
            double exactY = camY - f5 * 1.2 - 0.35;
            double exactZ = camZ + f2 * f4 * 1.2;

            pPoseStack.translate(exactX - entityX, exactY - entityY, exactZ - entityZ);
            entityYRot = yRot;
            entityXRot = xRot;
        } else if (pEntity.isCharging() && pEntity.getOwner() instanceof LivingEntity owner) {
            double entityX = Mth.lerp(pPartialTicks, pEntity.xo, pEntity.getX());
            double entityY = Mth.lerp(pPartialTicks, pEntity.yo, pEntity.getY());
            double entityZ = Mth.lerp(pPartialTicks, pEntity.zo, pEntity.getZ());

            Vec3 ownerEye = owner.getEyePosition(pPartialTicks);
            Vec3 ownerLook = owner.getViewVector(pPartialTicks);
            Vec3 targetPos = ownerEye.add(ownerLook.scale(1.2)).subtract(0.0, 0.4, 0.0);

            pPoseStack.translate(targetPos.x - entityX, targetPos.y - entityY, targetPos.z - entityZ);
            entityYRot = owner.getViewYRot(pPartialTicks);
            entityXRot = owner.getViewXRot(pPartialTicks);
        }

        // Model faces -Z in Blockbench; 180 - yaw aligns -Z with Entity.getLookAngle()
        pPoseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYRot));
        pPoseStack.mulPose(Axis.XP.rotationDegrees(-entityXRot));

        float spin = pEntity.getSpin(pPartialTicks);
        if (spin != 0) {
            pPoseStack.mulPose(Axis.ZP.rotationDegrees(spin));
        }

        float charge = pEntity.getChargeScale();
        float widthScale = 1.0f + (charge - 1.0f) * MushokuConfig.WATER_SLICE_CHARGE_WIDTH_MULT.get().floatValue();
        float finalScale = isFirstPersonCharge ? Math.min(1.0F, 0.55F * widthScale) : widthScale;
        pPoseStack.scale(finalScale, finalScale, finalScale);

        float ageInTicks = pEntity.tickCount + pPartialTicks;
        this.model.setupAnim(pEntity, 0.0F, 0.0F, ageInTicks, 0.0F, 0.0F);

        int fullBright = 0xF000F0;
        VertexConsumer vertexconsumer = pBuffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
        this.model.renderToBuffer(pPoseStack, vertexconsumer, fullBright, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);

        pPoseStack.popPose();
        super.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(WaterSliceEntity pEntity) {
        return TEXTURE;
    }
}
