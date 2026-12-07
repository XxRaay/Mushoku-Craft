package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mushokucraft.client.render.model.ExodusFlameModel;
import com.mushokucraft.magic.entity.ExodusFlameEntity;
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

public class ExodusFlameRenderer extends EntityRenderer<ExodusFlameEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/exodus_flame.png");

    private final ExodusFlameModel model;

    public ExodusFlameRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ExodusFlameModel(context.bakeLayer(ExodusFlameModel.LAYER_LOCATION));
    }

    @Override
    public void render(ExodusFlameEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        float entityYRot = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
        float entityXRot = Mth.rotLerp(partialTicks, entity.xRotO, entity.getXRot());

        // First person positioning in the caster's hand during charge
        boolean isFirstPersonCharge = entity.isCharging() && entity.getOwner() == Minecraft.getInstance().player
                && Minecraft.getInstance().options.getCameraType().isFirstPerson();

        if (isFirstPersonCharge) {
            double entityX = Mth.lerp(partialTicks, entity.xo, entity.getX());
            double entityY = Mth.lerp(partialTicks, entity.yo, entity.getY());
            double entityZ = Mth.lerp(partialTicks, entity.zo, entity.getZ());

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

            // Forward vector
            double fwdX = f3 * f4;
            double fwdY = -f5;
            double fwdZ = f2 * f4;

            // Right vector (horizontal perpendicular to forward)
            double rightX = f2;
            double rightZ = -f3;

            // Positioned gracefully in caster's right hand (unobstructing crosshairs)
            double exactX = camX + fwdX * 0.85 + rightX * 0.36;
            double exactY = camY + fwdY * 0.85 - 0.28;
            double exactZ = camZ + fwdZ * 0.85 + rightZ * 0.36;

            poseStack.translate(exactX - entityX, exactY - entityY, exactZ - entityZ);
            entityYRot = yRot;
            entityXRot = xRot;
        } else if (entity.isCharging() && entity.getOwner() instanceof LivingEntity owner) {
            // Smooth client-side anchor to caster in third-person (eliminates server-sync position/rotation jitter)
            double entityX = Mth.lerp(partialTicks, entity.xo, entity.getX());
            double entityY = Mth.lerp(partialTicks, entity.yo, entity.getY());
            double entityZ = Mth.lerp(partialTicks, entity.zo, entity.getZ());

            Vec3 ownerEye = owner.getEyePosition(partialTicks);
            Vec3 ownerLook = owner.getViewVector(partialTicks);
            Vec3 targetPos = ownerEye.add(ownerLook.scale(1.2)).subtract(0.0, 0.4, 0.0);

            poseStack.translate(targetPos.x - entityX, targetPos.y - entityY, targetPos.z - entityZ);
            entityYRot = owner.getViewYRot(partialTicks);
            entityXRot = owner.getViewXRot(partialTicks);
        }

        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYRot));
        poseStack.mulPose(Axis.XP.rotationDegrees(-entityXRot));

        float charge = entity.getChargeScale();
        float visualScale = isFirstPersonCharge
                ? (0.45f + Math.min(1.0f, charge) * 0.35f)
                : (1.0f + (charge - 1.0f) * 0.65f);
        poseStack.scale(visualScale, visualScale, visualScale);

        float ageInTicks = entity.tickCount + partialTicks;
        this.model.setupAnim(entity, 0, 0, ageInTicks, 0, 0);

        int fullBright = 0xF000F0;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
        this.model.renderToBuffer(poseStack, consumer, fullBright, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ExodusFlameEntity entity) {
        return TEXTURE;
    }
}
