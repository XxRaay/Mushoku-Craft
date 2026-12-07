package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.LivingAegisModel;
import com.mushokucraft.entity.monster.DeadLivingAegisEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DeadLivingAegisRenderer extends GeoEntityRenderer<DeadLivingAegisEntity> {
    public DeadLivingAegisRenderer(EntityRendererProvider.Context context) {
        super(context, new LivingAegisModel<>());
        this.shadowRadius = 0.65F;
    }
}
