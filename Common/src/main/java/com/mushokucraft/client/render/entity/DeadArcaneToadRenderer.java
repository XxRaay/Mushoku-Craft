package com.mushokucraft.client.render.entity;

import com.mushokucraft.client.render.model.ArcaneToadModel;
import com.mushokucraft.entity.monster.DeadArcaneToadEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DeadArcaneToadRenderer extends GeoEntityRenderer<DeadArcaneToadEntity> {
    public DeadArcaneToadRenderer(EntityRendererProvider.Context context) {
        super(context, new ArcaneToadModel<>());
        this.shadowRadius = 0.65f;
    }
}
