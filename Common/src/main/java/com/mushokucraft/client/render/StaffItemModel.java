package com.mushokucraft.client.render;

import com.mushokucraft.staff.StaffItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class StaffItemModel extends GeoModel<StaffItem> {
    private final String modelName;

    public StaffItemModel(String modelName) {
        this.modelName = modelName;
    }

    @Override
    public ResourceLocation getModelResource(StaffItem animatable) {
        return ResourceLocation.fromNamespaceAndPath("mushokucraft", "geo/" + this.modelName + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(StaffItem animatable) {
        return ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/item/" + this.modelName + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(StaffItem animatable) {
        return ResourceLocation.fromNamespaceAndPath("mushokucraft", "animations/" + this.modelName + ".animation.json");
    }
}
