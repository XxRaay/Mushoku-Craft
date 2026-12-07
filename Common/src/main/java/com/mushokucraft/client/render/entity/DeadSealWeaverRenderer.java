package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.SealWeaverModel;
import com.mushokucraft.entity.monster.DeadSealWeaverEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DeadSealWeaverRenderer extends GeoEntityRenderer<DeadSealWeaverEntity> {
    public DeadSealWeaverRenderer(EntityRendererProvider.Context context) {
        super(context, new SealWeaverModel<>());
        this.shadowRadius = 0.55F;
    }
}
