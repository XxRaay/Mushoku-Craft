package com.mushokucraft.client.render.model;

import com.mushokucraft.entity.monster.DeadEntEntity;
import com.mushokucraft.entity.monster.EntEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class EntModel<T extends GeoAnimatable> extends GeoModel<T> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("mushokucraft", "geo/ent.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/ent.png");
    private static final ResourceLocation ANIMATIONS = ResourceLocation.fromNamespaceAndPath("mushokucraft", "animations/ent.animation.json");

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
        if (animatable instanceof DeadEntEntity) {
            return;
        }
        if (animatable instanceof EntEntity ent && !ent.isAwake()) {
            return;
        }
        GeoBone head = getAnimationProcessor().getBone("head");
        if (head != null) {
            EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
            if (entityData != null) {
                head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD * 0.5F);
                head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD * 0.5F);
            }
        }
    }
}
