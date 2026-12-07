package com.mushokucraft.client.render.model;

import com.mushokucraft.entity.monster.BastionArchonEntity;
import com.mushokucraft.entity.monster.DeadBastionArchonEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class BastionArchonModel<T extends GeoAnimatable> extends GeoModel<T> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("mushokucraft", "geo/bastion_archon.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/bastion_archon.png");
    private static final ResourceLocation ANIMATIONS = ResourceLocation.fromNamespaceAndPath("mushokucraft", "animations/bastion_archon.animation.json");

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
        if (animatable instanceof DeadBastionArchonEntity || (animatable instanceof BastionArchonEntity living && living.isDeadOrDying())) {
            return;
        }
        GeoBone head = getAnimationProcessor().getBone("head");
        if (head != null) {
            EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
            if (entityData != null) {
                float pitch = Mth.clamp(entityData.headPitch(), -35.0F, 35.0F);
                float yaw = Mth.clamp(entityData.netHeadYaw(), -45.0F, 45.0F);
                head.setRotX(head.getRotX() + pitch * Mth.DEG_TO_RAD);
                head.setRotY(head.getRotY() + yaw * Mth.DEG_TO_RAD);
            }
        }
    }
}
