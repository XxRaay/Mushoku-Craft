package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.ManatiteHydraModel;
import com.mushokucraft.entity.monster.DeadManatiteHydraEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DeadManatiteHydraRenderer extends GeoEntityRenderer<DeadManatiteHydraEntity> {
    public DeadManatiteHydraRenderer(EntityRendererProvider.Context context) {
        super(context, new ManatiteHydraModel<>());
        this.shadowRadius = 1.4F;
    }
}
