package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.RiftStalkerModel;
import com.mushokucraft.entity.monster.DeadRiftStalkerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DeadRiftStalkerRenderer extends GeoEntityRenderer<DeadRiftStalkerEntity> {
    public DeadRiftStalkerRenderer(EntityRendererProvider.Context context) {
        super(context, new RiftStalkerModel<>());
        this.shadowRadius = 0.65F;
    }
}
