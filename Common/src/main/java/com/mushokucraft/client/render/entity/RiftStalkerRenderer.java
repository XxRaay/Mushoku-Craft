package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.RiftStalkerModel;
import com.mushokucraft.entity.monster.RiftStalkerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class RiftStalkerRenderer extends GeoEntityRenderer<RiftStalkerEntity> {
    public RiftStalkerRenderer(EntityRendererProvider.Context context) {
        super(context, new RiftStalkerModel<>());
        this.shadowRadius = 0.65F;
    }

    @Override
    protected float getDeathMaxRotation(RiftStalkerEntity animatable) {
        return 0.0F;
    }
}
