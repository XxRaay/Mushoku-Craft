package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.WarpSentinelModel;
import com.mushokucraft.entity.monster.WarpSentinelEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class WarpSentinelRenderer extends GeoEntityRenderer<WarpSentinelEntity> {
    public WarpSentinelRenderer(EntityRendererProvider.Context context) {
        super(context, new WarpSentinelModel<>());
        this.shadowRadius = 0.55F;
    }

    @Override
    protected float getDeathMaxRotation(WarpSentinelEntity animatable) {
        return 0.0F;
    }
}
