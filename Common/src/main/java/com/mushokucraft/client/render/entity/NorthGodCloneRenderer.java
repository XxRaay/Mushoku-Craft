package com.mushokucraft.client.render.entity;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mushokucraft.entity.NorthGodCloneEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public class NorthGodCloneRenderer extends LivingEntityRenderer<NorthGodCloneEntity, PlayerModel<NorthGodCloneEntity>> {

    private final PlayerModel<NorthGodCloneEntity> wideModel;
    private final PlayerModel<NorthGodCloneEntity> slimModel;

    public NorthGodCloneRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        this.wideModel = this.model;
        this.slimModel = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);

        HumanoidModel<NorthGodCloneEntity> innerArmor = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
        HumanoidModel<NorthGodCloneEntity> outerArmor = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));

        this.addLayer(new HumanoidArmorLayer<>(this, innerArmor, outerArmor, context.getModelManager()));
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    protected net.minecraft.client.renderer.RenderType getRenderType(NorthGodCloneEntity entity, boolean bodyVisible, boolean translucent, boolean appearsGlowing) {
        return net.minecraft.client.renderer.RenderType.entityTranslucent(this.getTextureLocation(entity));
    }

    @Override
    public void render(NorthGodCloneEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        com.mushokucraft.client.render.ClientSandstormTracker.setCurrentEntity(entity);
        try {
            UUID ownerId = entity.getOwnerUUID();
            if (ownerId != null) {
                GameProfile profile = new GameProfile(ownerId, entity.getOwnerName());
                PlayerSkin skin = Minecraft.getInstance().getSkinManager().getInsecureSkin(profile);
                if (skin != null && skin.model() == PlayerSkin.Model.SLIM) {
                    this.model = this.slimModel;
                } else {
                    this.model = this.wideModel;
                }
            } else {
                this.model = this.wideModel;
            }

            // Ensure all player skin outer layers (jacket, hat, sleeves, pants) are fully visible
            this.model.setAllVisible(true);
            this.model.hat.visible = true;
            this.model.jacket.visible = true;
            this.model.leftSleeve.visible = true;
            this.model.rightSleeve.visible = true;
            this.model.leftPants.visible = true;
            this.model.rightPants.visible = true;
            this.model.crouching = entity.isShiftKeyDown();

            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        } finally {
            com.mushokucraft.client.render.ClientSandstormTracker.clearCurrentEntity();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(NorthGodCloneEntity entity) {
        UUID ownerId = entity.getOwnerUUID();
        if (ownerId != null) {
            GameProfile profile = new GameProfile(ownerId, entity.getOwnerName());
            PlayerSkin skin = Minecraft.getInstance().getSkinManager().getInsecureSkin(profile);
            if (skin != null && skin.texture() != null) {
                return skin.texture();
            }
            return DefaultPlayerSkin.get(ownerId).texture();
        }
        return DefaultPlayerSkin.getDefaultTexture();
    }
}
