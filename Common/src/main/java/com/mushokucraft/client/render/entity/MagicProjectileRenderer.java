package com.mushokucraft.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mushokucraft.client.render.model.MagicProjectileModel;
import com.mushokucraft.magic.entity.AbstractMagicProjectileEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class MagicProjectileRenderer extends EntityRenderer<AbstractMagicProjectileEntity> {
    private final ResourceLocation texture;
    private final MagicProjectileModel<AbstractMagicProjectileEntity> model;

    public MagicProjectileRenderer(EntityRendererProvider.Context pContext, String textureName, net.minecraft.client.model.geom.ModelLayerLocation layer) {
        super(pContext);
        this.texture = ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/" + textureName);
        this.model = new MagicProjectileModel<>(pContext.bakeLayer(layer));
    }

    @Override
    public void render(AbstractMagicProjectileEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        pPoseStack.pushPose();
        
        float entityYRot = net.minecraft.util.Mth.lerp(pPartialTicks, pEntity.yRotO, pEntity.getYRot());
        float entityXRot = net.minecraft.util.Mth.lerp(pPartialTicks, pEntity.xRotO, pEntity.getXRot());

        if (pEntity.isCharging() && pEntity.getOwner() == net.minecraft.client.Minecraft.getInstance().player && net.minecraft.client.Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            double entityX = net.minecraft.util.Mth.lerp((double)pPartialTicks, pEntity.xo, pEntity.getX());
            double entityY = net.minecraft.util.Mth.lerp((double)pPartialTicks, pEntity.yo, pEntity.getY());
            double entityZ = net.minecraft.util.Mth.lerp((double)pPartialTicks, pEntity.zo, pEntity.getZ());

            net.minecraft.client.Camera camera = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera();
            double camX = camera.getPosition().x;
            double camY = camera.getPosition().y;
            double camZ = camera.getPosition().z;

            float xRot = camera.getXRot();
            float yRot = camera.getYRot();

            float f = xRot * ((float)Math.PI / 180F);
            float f1 = -yRot * ((float)Math.PI / 180F);
            float f2 = net.minecraft.util.Mth.cos(f1);
            float f3 = net.minecraft.util.Mth.sin(f1);
            float f4 = net.minecraft.util.Mth.cos(f);
            float f5 = net.minecraft.util.Mth.sin(f);
            
            double exactX = camX + f3 * f4 * 1.2;
            double exactY = camY - f5 * 1.2 - 0.4;
            double exactZ = camZ + f2 * f4 * 1.2;
            
            pPoseStack.translate(exactX - entityX, exactY - entityY, exactZ - entityZ);
            entityYRot = yRot;
            entityXRot = xRot;
        } else if (pEntity.isCharging() && pEntity.getOwner() instanceof net.minecraft.world.entity.LivingEntity owner) {
            double entityX = net.minecraft.util.Mth.lerp((double)pPartialTicks, pEntity.xo, pEntity.getX());
            double entityY = net.minecraft.util.Mth.lerp((double)pPartialTicks, pEntity.yo, pEntity.getY());
            double entityZ = net.minecraft.util.Mth.lerp((double)pPartialTicks, pEntity.zo, pEntity.getZ());

            net.minecraft.world.phys.Vec3 ownerEye = owner.getEyePosition(pPartialTicks);
            net.minecraft.world.phys.Vec3 ownerLook = owner.getViewVector(pPartialTicks);
            net.minecraft.world.phys.Vec3 targetPos = ownerEye.add(ownerLook.scale(1.2)).subtract(0.0, 0.4, 0.0);

            pPoseStack.translate(targetPos.x - entityX, targetPos.y - entityY, targetPos.z - entityZ);
            entityYRot = owner.getViewYRot(pPartialTicks);
            entityXRot = owner.getViewXRot(pPartialTicks);
        }

        pPoseStack.mulPose(Axis.YP.rotationDegrees(entityYRot + 90.0F));
        pPoseStack.mulPose(Axis.ZP.rotationDegrees(-entityXRot));
        
        float spin = pEntity.getSpin(pPartialTicks);
        if (spin != 0) {
            pPoseStack.mulPose(Axis.XP.rotationDegrees(spin));
        }
        
        if (pEntity.scalesWithCharge()) {
            float scale = pEntity.getChargeScale();
            pPoseStack.scale(scale, scale, scale);
        }

        VertexConsumer vertexconsumer = pBuffer.getBuffer(this.model.renderType(this.texture));
        this.model.renderToBuffer(pPoseStack, vertexconsumer, pPackedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        
        pPoseStack.popPose();
        super.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractMagicProjectileEntity pEntity) {
        return texture;
    }
}





