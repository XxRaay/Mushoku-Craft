package com.mushokucraft.client.render.entity;

import com.mushokucraft.entity.monster.DeadRedDragonEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DeadRedDragonRenderer extends GeoEntityRenderer<DeadRedDragonEntity> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("mushokucraft", "geo/red_dragon.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/red_dragon.png");
    private static final ResourceLocation ANIMATIONS = ResourceLocation.fromNamespaceAndPath("mushokucraft", "animations/red_dragon.animation.json");

    public DeadRedDragonRenderer(EntityRendererProvider.Context context) {
        super(context, new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(DeadRedDragonEntity animatable) {
                return MODEL;
            }

            @Override
            public ResourceLocation getTextureResource(DeadRedDragonEntity animatable) {
                return TEXTURE;
            }

            @Override
            public ResourceLocation getAnimationResource(DeadRedDragonEntity animatable) {
                return ANIMATIONS;
            }
        });
        this.shadowRadius = 1.8f;
    }
}
