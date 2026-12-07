package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.WarpSentinelModel;
import com.mushokucraft.entity.monster.DeadWarpSentinelEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DeadWarpSentinelRenderer extends GeoEntityRenderer<DeadWarpSentinelEntity> {
    public DeadWarpSentinelRenderer(EntityRendererProvider.Context context) {
        super(context, new WarpSentinelModel<>());
        this.shadowRadius = 0.55F;
    }
}
