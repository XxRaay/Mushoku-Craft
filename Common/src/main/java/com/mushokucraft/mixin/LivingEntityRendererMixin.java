package com.mushokucraft.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mushokucraft.client.render.ClientSandstormTracker;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mushokucraft.client.render.WaterGodStanceTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>>
        extends EntityRenderer<T> implements RenderLayerParent<T, M> {

    @Unique private static boolean mushokucraft$isPlayerLocked = false;
    @Unique private static float mushokucraft$savedBodyRot;
    @Unique private static float mushokucraft$savedBodyRotO;
    @Unique private static float mushokucraft$savedHeadRot;
    @Unique private static float mushokucraft$savedHeadRotO;
    @Unique private static float mushokucraft$savedYRot;
    @Unique private static float mushokucraft$savedYRotO;
    @Unique private static float mushokucraft$savedXRot;
    @Unique private static float mushokucraft$savedXRotO;

    protected LivingEntityRendererMixin(EntityRendererProvider.Context context) {
        super(context);
    }

    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
    private void mushokucraft$sandstormRenderType(T entity, boolean bodyVisible, boolean translucent, boolean appearsGlowing, CallbackInfoReturnable<RenderType> cir) {
        if (ClientSandstormTracker.isCamouflaged(entity)) {
            cir.setReturnValue(RenderType.entityTranslucent(this.getTextureLocation(entity)));
        }
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"))
    private void mushokucraft$onRenderHead(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        ClientSandstormTracker.setCurrentEntity(entity);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && entity == mc.player && WaterGodStanceTracker.isLocked()) {
            mushokucraft$isPlayerLocked = true;
            mushokucraft$savedBodyRot = entity.yBodyRot;
            mushokucraft$savedBodyRotO = entity.yBodyRotO;
            mushokucraft$savedHeadRot = entity.yHeadRot;
            mushokucraft$savedHeadRotO = entity.yHeadRotO;
            mushokucraft$savedYRot = entity.getYRot();
            mushokucraft$savedYRotO = entity.yRotO;
            mushokucraft$savedXRot = entity.getXRot();
            mushokucraft$savedXRotO = entity.xRotO;

            float yaw = WaterGodStanceTracker.getLockedYaw();
            float pitch = WaterGodStanceTracker.getLockedPitch();

            entity.yBodyRot = yaw;
            entity.yBodyRotO = yaw;
            entity.yHeadRot = yaw;
            entity.yHeadRotO = yaw;
            entity.setYRot(yaw);
            entity.yRotO = yaw;
            entity.setXRot(pitch);
            entity.xRotO = pitch;
        }
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("RETURN"))
    private void mushokucraft$onRenderReturn(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        ClientSandstormTracker.clearCurrentEntity();
        Minecraft mc = Minecraft.getInstance();
        if (mushokucraft$isPlayerLocked && mc.player != null && entity == mc.player) {
            entity.yBodyRot = mushokucraft$savedBodyRot;
            entity.yBodyRotO = mushokucraft$savedBodyRotO;
            entity.yHeadRot = mushokucraft$savedHeadRot;
            entity.yHeadRotO = mushokucraft$savedHeadRotO;
            entity.setYRot(mushokucraft$savedYRot);
            entity.yRotO = mushokucraft$savedYRotO;
            entity.setXRot(mushokucraft$savedXRot);
            entity.xRotO = mushokucraft$savedXRotO;
            mushokucraft$isPlayerLocked = false;
        }
    }

    @ModifyArg(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"),
            index = 4
    )
    private int mushokucraft$modifyRenderColor(int originalColor) {
        if (ClientSandstormTracker.isCurrentEntityCamouflaged()) {
            return ClientSandstormTracker.getCurrentColor();
        }
        return originalColor;
    }
}
