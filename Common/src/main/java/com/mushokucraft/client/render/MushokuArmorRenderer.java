package com.mushokucraft.client.render;

import com.mushokucraft.armor.MushokuArmorItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.Color;

public class MushokuArmorRenderer extends GeoArmorRenderer<MushokuArmorItem> {

    public MushokuArmorRenderer(String setId) {
        super(new MushokuArmorModel(setId));
    }

    private boolean isCamouflaged() {
        if (ClientSandstormTracker.isCurrentEntityCamouflaged()) {
            return true;
        }
        return getCurrentEntity() instanceof LivingEntity living && ClientSandstormTracker.isCamouflaged(living);
    }

    @Override
    public RenderType getRenderType(MushokuArmorItem animatable, ResourceLocation texture,
                                    @Nullable MultiBufferSource bufferSource, float partialTick) {
        if (isCamouflaged()) {
            return RenderType.entityTranslucent(texture);
        }
        return RenderType.armorCutoutNoCull(texture);
    }

    @Override
    public Color getRenderColor(MushokuArmorItem animatable, float partialTick, int packedLight) {
        if (isCamouflaged()) {
            int argb = ClientSandstormTracker.isCurrentEntityCamouflaged()
                    ? ClientSandstormTracker.getCurrentColor()
                    : ClientSandstormTracker.getColor((LivingEntity) getCurrentEntity());
            return new Color(argb);
        }
        return super.getRenderColor(animatable, partialTick, packedLight);
    }
}
