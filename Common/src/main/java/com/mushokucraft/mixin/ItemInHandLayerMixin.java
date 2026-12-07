package com.mushokucraft.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mushokucraft.client.render.WaterGodStanceTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin<T extends LivingEntity, M extends EntityModel<T> & ArmedModel>
        extends RenderLayer<T, M> {

    @Shadow
    @Final
    private ItemInHandRenderer itemInHandRenderer;

    protected ItemInHandLayerMixin(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Inject(
            method = "renderArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"
            )
    )
    private void mushokucraft$orientWaterGodSword(
            LivingEntity livingEntity,
            ItemStack itemStack,
            ItemDisplayContext itemDisplayContext,
            HumanoidArm humanoidArm,
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int packedLight,
            CallbackInfo ci
    ) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && livingEntity == mc.player
                && WaterGodStanceTracker.isLocked()
                && humanoidArm == HumanoidArm.RIGHT
                && itemStack.getItem() instanceof SwordItem) {
            // Rotate the blade downwards into the floor (classic Water God defensive stance)
            // Default vanilla item display points upward-forward at +55 deg relative to hand
            // mulPose around X tilts blade down; Z rotation aligns blade vertical between hands
            poseStack.mulPose(Axis.XP.rotationDegrees(120.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(-15.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(10.0F));
            poseStack.translate(0.02F, -0.18F, -0.15F);
        }
    }
}
