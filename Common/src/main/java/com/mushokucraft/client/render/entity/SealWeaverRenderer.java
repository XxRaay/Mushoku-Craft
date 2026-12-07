package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.SealWeaverModel;
import com.mushokucraft.entity.monster.SealWeaverEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SealWeaverRenderer extends GeoEntityRenderer<SealWeaverEntity> {
    public SealWeaverRenderer(EntityRendererProvider.Context context) {
        super(context, new SealWeaverModel<>());
        this.shadowRadius = 0.55F;
    }

    @Override
    protected float getDeathMaxRotation(SealWeaverEntity animatable) {
        return 0.0F;
    }
}
