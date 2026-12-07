package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mushokucraft.client.render.model.FireballModel;
import com.mushokucraft.magic.entity.FireballEntity;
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

public class FireballRenderer extends EntityRenderer<FireballEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/fireball.png");

    private final FireballModel model;

    public FireballRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new FireballModel(context.bakeLayer(FireballModel.LAYER_LOCATION));
    }

    @Override
    public void render(FireballEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        float entityYRot = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
        float entityXRot = Mth.rotLerp(partialTicks, entity.xRotO, entity.getXRot());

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

            double exactX = camX + f3 * f4 * 1.1;
            double exactY = camY - f5 * 1.1 - 0.35;
            double exactZ = camZ + f2 * f4 * 1.1;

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

        float chargeScale = entity.getChargeScale();
        float visualScale = isFirstPersonCharge
                ? (0.55F + Math.min(1.0F, chargeScale) * 0.25F)
                : (0.85F * chargeScale);
        poseStack.scale(visualScale, visualScale, visualScale);

        float ageInTicks = entity.tickCount + partialTicks;
        this.model.setupAnim(entity, 0.0F, 0.0F, ageInTicks, 0.0F, 0.0F);

        int fullBright = 0xF000F0;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
        this.model.renderToBuffer(poseStack, consumer, fullBright, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(FireballEntity entity) {
        return TEXTURE;
    }
}
