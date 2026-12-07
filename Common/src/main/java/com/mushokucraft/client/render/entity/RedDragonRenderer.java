package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.RedDragonModel;
import com.mushokucraft.entity.monster.RedDragonEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class RedDragonRenderer extends GeoEntityRenderer<RedDragonEntity> {
    public RedDragonRenderer(EntityRendererProvider.Context context) {
        super(context, new RedDragonModel());
        this.shadowRadius = 2.2F;
    }

    @Override
    protected float getDeathMaxRotation(RedDragonEntity animatable) {
        return 0.0F;
    }
}
