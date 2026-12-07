package com.mushokucraft.client.render.model;

import com.mushokucraft.entity.monster.RedDragonEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class RedDragonModel extends GeoModel<RedDragonEntity> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("mushokucraft", "geo/red_dragon.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/red_dragon.png");
    private static final ResourceLocation ANIMATIONS = ResourceLocation.fromNamespaceAndPath("mushokucraft", "animations/red_dragon.animation.json");

    @Override
    public ResourceLocation getModelResource(RedDragonEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(RedDragonEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(RedDragonEntity animatable) {
        return ANIMATIONS;
    }

    @Override
    public void setCustomAnimations(RedDragonEntity animatable, long instanceId, AnimationState<RedDragonEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        if (animatable.isDeadOrDying()) {
            return;
        }
        GeoBone head = getAnimationProcessor().getBone("head");
        if (head != null) {
            EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
            if (entityData != null) {
                float pitch = Mth.clamp(entityData.headPitch(), -35.0F, 35.0F);
                float yaw = Mth.clamp(entityData.netHeadYaw(), -45.0F, 45.0F);
                head.setRotX(head.getRotX() + pitch * Mth.DEG_TO_RAD * 0.5F);
                head.setRotY(head.getRotY() + yaw * Mth.DEG_TO_RAD * 0.5F);
            }
        }
    }
}
