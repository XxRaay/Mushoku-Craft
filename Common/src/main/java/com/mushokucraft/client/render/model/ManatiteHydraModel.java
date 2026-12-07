package com.mushokucraft.client.render.model;

import com.mushokucraft.entity.monster.DeadManatiteHydraEntity;
import com.mushokucraft.entity.monster.ManatiteHydraEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class ManatiteHydraModel<T extends GeoAnimatable> extends GeoModel<T> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("mushokucraft", "geo/manatite_hydra.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/manatite_hydra.png");
    private static final ResourceLocation ANIMATIONS = ResourceLocation.fromNamespaceAndPath("mushokucraft", "animations/manatite_hydra.animation.json");

    @Override
    public ResourceLocation getModelResource(T animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return ANIMATIONS;
    }

    @Override
    public void setCustomAnimations(T animatable, long instanceId, AnimationState<T> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        if (animatable instanceof DeadManatiteHydraEntity || (animatable instanceof ManatiteHydraEntity living && living.isDeadOrDying())) {
            return;
        }
        EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        if (entityData == null) {
            return;
        }
        float pitch = Mth.clamp(entityData.headPitch(), -35.0F, 35.0F) * Mth.DEG_TO_RAD;
        float yaw = Mth.clamp(entityData.netHeadYaw(), -45.0F, 45.0F) * Mth.DEG_TO_RAD;

        GeoBone centerHead = getAnimationProcessor().getBone("head");
        if (centerHead != null) {
            centerHead.setRotX(centerHead.getRotX() + pitch * 0.75F);
            centerHead.setRotY(centerHead.getRotY() + yaw * 0.75F);
        }
        GeoBone rightHead = getAnimationProcessor().getBone("head_side_right");
        if (rightHead != null) {
            rightHead.setRotX(rightHead.getRotX() + pitch * 0.5F);
            rightHead.setRotY(rightHead.getRotY() + yaw * 0.5F);
        }
        GeoBone leftHead = getAnimationProcessor().getBone("head_side_left");
        if (leftHead != null) {
            leftHead.setRotX(leftHead.getRotX() + pitch * 0.5F);
            leftHead.setRotY(leftHead.getRotY() + yaw * 0.5F);
        }
    }
}
