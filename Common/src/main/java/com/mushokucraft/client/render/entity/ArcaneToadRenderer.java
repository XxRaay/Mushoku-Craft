package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.ArcaneToadModel;
import com.mushokucraft.entity.monster.ArcaneToadEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ArcaneToadRenderer extends GeoEntityRenderer<ArcaneToadEntity> {
    public ArcaneToadRenderer(EntityRendererProvider.Context context) {
        super(context, new ArcaneToadModel<>());
        this.shadowRadius = 0.65f;
    }

    @Override
    protected float getDeathMaxRotation(ArcaneToadEntity animatable) {
        return 0.0F; // Prevent vanilla 90-degree death flip
    }
}
