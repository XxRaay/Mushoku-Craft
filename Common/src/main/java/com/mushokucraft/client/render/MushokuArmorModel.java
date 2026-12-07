package com.mushokucraft.client.render;

import com.mushokucraft.armor.MushokuArmorItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MushokuArmorModel extends GeoModel<MushokuArmorItem> {

    private final ResourceLocation modelResource;
    private final ResourceLocation textureResource;
    private final ResourceLocation animationResource;

    public MushokuArmorModel(String setId) {
        this.modelResource = ResourceLocation.fromNamespaceAndPath("mushokucraft", "geo/armor/" + setId + ".geo.json");
        this.textureResource = ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/armor/" + setId + ".png");
        this.animationResource = ResourceLocation.fromNamespaceAndPath("mushokucraft", "animations/armor/" + setId + ".animation.json");
    }

    @Override
    public ResourceLocation getModelResource(MushokuArmorItem animatable) {
        return modelResource;
    }

    @Override
    public ResourceLocation getTextureResource(MushokuArmorItem animatable) {
        return textureResource;
    }

    @Override
    public ResourceLocation getAnimationResource(MushokuArmorItem animatable) {
        return animationResource;
    }
}
