package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.EntModel;
import com.mushokucraft.entity.monster.DeadEntEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DeadEntRenderer extends GeoEntityRenderer<DeadEntEntity> {
    public DeadEntRenderer(EntityRendererProvider.Context context) {
        super(context, new EntModel<>());
        this.shadowRadius = 0.75f;
    }
}
