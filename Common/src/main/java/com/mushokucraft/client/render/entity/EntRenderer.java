package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.EntModel;
import com.mushokucraft.entity.monster.EntEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class EntRenderer extends GeoEntityRenderer<EntEntity> {
    public EntRenderer(EntityRendererProvider.Context context) {
        super(context, new EntModel<>());
        this.shadowRadius = 0.75f;
    }

    @Override
    protected float getDeathMaxRotation(EntEntity animatable) {
        return 0.0F;
    }
}
