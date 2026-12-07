package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.WaterSliceEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class WaterSliceModel extends EntityModel<WaterSliceEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "water_slice"), "main");

    private final ModelPart bladeCore;
    private final ModelPart bladeBody;
    private final ModelPart wakeFins;

    public WaterSliceModel(ModelPart root) {
        this.bladeCore = root.getChild("blade_core");
        this.bladeBody = root.getChild("blade_body");
        this.wakeFins = root.getChild("wake_fins");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition bladeCore = partdefinition.addOrReplaceChild("blade_core", CubeListBuilder.create()
                        .texOffs(39, 12).addBox(-2.0F, -0.5F, -6.0F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.1F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        bladeCore.addOrReplaceChild("edge_tip_left_r1", CubeListBuilder.create().texOffs(45, 18).addBox(-2.5F, -0.5F, -1.0F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(7.7F, 0.0F, -0.8F, 0.0F, -0.9425F, 0.0F));
        bladeCore.addOrReplaceChild("edge_tip_right_r1", CubeListBuilder.create().texOffs(30, 18).addBox(-2.5F, -0.5F, -1.0F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-7.7F, 0.0F, -0.8F, 0.0F, 0.9425F, 0.0F));
        bladeCore.addOrReplaceChild("edge_mid_left_r1", CubeListBuilder.create().texOffs(15, 18).addBox(-2.5F, -0.5F, -1.0F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.2F, 0.0F, -3.8F, 0.0F, -0.4887F, 0.0F));
        bladeCore.addOrReplaceChild("edge_mid_right_r1", CubeListBuilder.create().texOffs(0, 18).addBox(-2.5F, -0.5F, -1.0F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.2F, 0.0F, -3.8F, 0.0F, 0.4887F, 0.0F));

        PartDefinition bladeBody = partdefinition.addOrReplaceChild("blade_body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.0F, -1.0F, -4.5F, 4.0F, 2.0F, 3.0F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        bladeBody.addOrReplaceChild("body_tip_left_r1", CubeListBuilder.create().texOffs(26, 12).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(6.7F, 0.0F, 0.2F, 0.0F, -0.9425F, 0.0F));
        bladeBody.addOrReplaceChild("body_tip_right_r1", CubeListBuilder.create().texOffs(13, 12).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-6.7F, 0.0F, 0.2F, 0.0F, 0.9425F, 0.0F));
        bladeBody.addOrReplaceChild("body_wing_left_r1", CubeListBuilder.create().texOffs(32, 0).addBox(-2.5F, -1.0F, -1.5F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.8F, 0.0F, -2.0F, 0.0F, -0.4887F, 0.0F));
        bladeBody.addOrReplaceChild("body_wing_right_r1", CubeListBuilder.create().texOffs(15, 0).addBox(-2.5F, -1.0F, -1.5F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.8F, 0.0F, -2.0F, 0.0F, 0.4887F, 0.0F));

        PartDefinition wakeFins = partdefinition.addOrReplaceChild("wake_fins", CubeListBuilder.create()
                        .texOffs(0, 6).addBox(-2.0F, -0.5F, -2.5F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        wakeFins.addOrReplaceChild("wake_trail_left_r1", CubeListBuilder.create().texOffs(0, 12).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.8F, 0.0F, 2.5F, 0.0F, -0.3491F, 0.0F));
        wakeFins.addOrReplaceChild("wake_trail_right_r1", CubeListBuilder.create().texOffs(47, 6).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-7.8F, 0.0F, 2.5F, 0.0F, 0.3491F, 0.0F));
        wakeFins.addOrReplaceChild("wake_fin_left_r1", CubeListBuilder.create().texOffs(32, 6).addBox(-1.5F, -0.5F, -2.0F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.2F, -0.5F, 0.5F, 0.0F, -0.4887F, 0.1745F));
        wakeFins.addOrReplaceChild("wake_fin_right_r1", CubeListBuilder.create().texOffs(17, 6).addBox(-1.5F, -0.5F, -2.0F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.2F, -0.5F, 0.5F, 0.0F, 0.4887F, -0.1745F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(WaterSliceEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.wakeFins.xRot = Mth.sin(ageInTicks * 0.45F) * 0.07F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        int rgb = color & 0x00FFFFFF;
        int alpha = (color >>> 24) & 0xFF;

        bladeCore.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        int bodyColor = rgb | ((int) (alpha * 0.85F) << 24);
        bladeBody.render(poseStack, vertexConsumer, packedLight, packedOverlay, bodyColor);
        int wakeColor = rgb | ((int) (alpha * 0.65F) << 24);
        wakeFins.render(poseStack, vertexConsumer, packedLight, packedOverlay, wakeColor);
    }
}
