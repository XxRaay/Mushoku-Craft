package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.SabertoothWolfModel;
import com.mushokucraft.entity.monster.DeadSabertoothWolfEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DeadSabertoothWolfRenderer extends GeoEntityRenderer<DeadSabertoothWolfEntity> {
    public DeadSabertoothWolfRenderer(EntityRendererProvider.Context context) {
        super(context, new SabertoothWolfModel<>());
        this.shadowRadius = 0.5f;
    }
}
