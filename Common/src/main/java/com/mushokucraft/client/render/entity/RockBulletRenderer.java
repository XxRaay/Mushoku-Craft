package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mushokucraft.client.render.model.RockBulletModel;
import com.mushokucraft.magic.entity.RockBulletEntity;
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

public class RockBulletRenderer extends EntityRenderer<RockBulletEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/rockbullet.png");

    private final RockBulletModel model;

    public RockBulletRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new RockBulletModel(context.bakeLayer(RockBulletModel.LAYER_LOCATION));
    }

    @Override
    public void render(RockBulletEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        float entityYRot = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
        float entityXRot = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());

        boolean isFirstPersonCharge = entity.isCharging()
                && entity.getOwner() == Minecraft.getInstance().player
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

            double exactX = camX + f3 * f4 * 1.2;
            double exactY = camY - f5 * 1.2 - 0.35;
            double exactZ = camZ + f2 * f4 * 1.2;

            poseStack.translate(exactX - entityX, exactY - entityY, exactZ - entityZ);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yRot));
            poseStack.mulPose(Axis.XP.rotationDegrees(-xRot));
        } else if (entity.isCharging()) {
            if (entity.getOwner() instanceof LivingEntity owner) {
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
        } else {
            // During flight, align model's -Z nose directly along the synced launch direction (exact even at high speed)
            net.minecraft.world.phys.Vec3 dir = entity.getLaunchDirection();
            if (dir.lengthSqr() <= 1.0E-6) {
                dir = entity.getDeltaMovement();
            }
            if (dir.lengthSqr() > 1.0E-6) {
                double horiz = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
                float flightYaw = (float) (Mth.atan2(-dir.x, -dir.z) * (180.0 / Math.PI));
                float flightPitch = (float) (Mth.atan2(dir.y, horiz) * (180.0 / Math.PI));
                poseStack.mulPose(Axis.YP.rotationDegrees(flightYaw));
                poseStack.mulPose(Axis.XP.rotationDegrees(flightPitch));
            } else {
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYRot));
                poseStack.mulPose(Axis.XP.rotationDegrees(-entityXRot));
            }
        }

        float visualScale = isFirstPersonCharge ? 0.75F : 1.0F;
        poseStack.scale(visualScale, visualScale, visualScale);

        float ageInTicks = entity.tickCount + partialTicks;
        this.model.setupAnim(entity, 0.0F, 0.0F, ageInTicks, 0.0F, 0.0F);

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(RockBulletEntity entity) {
        return TEXTURE;
    }
}
