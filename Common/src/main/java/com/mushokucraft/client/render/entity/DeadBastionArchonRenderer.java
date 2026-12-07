package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.BastionArchonModel;
import com.mushokucraft.entity.monster.DeadBastionArchonEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DeadBastionArchonRenderer extends GeoEntityRenderer<DeadBastionArchonEntity> {
    public DeadBastionArchonRenderer(EntityRendererProvider.Context context) {
        super(context, new BastionArchonModel<>());
        this.shadowRadius = 1.0F;
    }
}
