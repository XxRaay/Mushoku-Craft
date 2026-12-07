package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.SabertoothWolfModel;
import com.mushokucraft.entity.monster.SabertoothWolfEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SabertoothWolfRenderer extends GeoEntityRenderer<SabertoothWolfEntity> {
    public SabertoothWolfRenderer(EntityRendererProvider.Context context) {
        super(context, new SabertoothWolfModel<>());
        this.shadowRadius = 0.5f;
    }

    @Override
    protected float getDeathMaxRotation(SabertoothWolfEntity animatable) {
        return 0.0F; // Prevent vanilla 90-degree death flip
    }
}
