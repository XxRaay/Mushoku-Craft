package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.FlashoverEntity;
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

public class FlashoverModel extends EntityModel<FlashoverEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "flashover"), "main");

    private final ModelPart solarCrown;
    private final ModelPart thermalMid;
    private final ModelPart ignitionEye;
    private final ModelPart outerEmbers;

    public FlashoverModel(ModelPart root) {
        this.solarCrown = root.getChild("solar_crown");
        this.thermalMid = root.getChild("thermal_mid");
        this.ignitionEye = root.getChild("ignition_eye");
        this.outerEmbers = root.getChild("outer_embers");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition solarCrown = partdefinition.addOrReplaceChild("solar_crown", CubeListBuilder.create()
                        .texOffs(66, 44).addBox(-5.5F, -2.0F, -22.6F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.1F)),
                PartPose.offset(0.0F, 4.0F, 0.0F));

        solarCrown.addOrReplaceChild("crown_ray_glow_6_r1", CubeListBuilder.create().texOffs(112, 54).addBox(-1.5F, -3.5F, -1.0F, 3.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-14.4889F, 3.0F, -3.8823F, -0.3142F, 1.309F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ray_glow_5_r1", CubeListBuilder.create().texOffs(99, 54).addBox(-1.5F, -3.5F, -1.0F, 3.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.8823F, 3.0F, -14.4889F, -0.3142F, 0.2618F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ray_glow_4_r1", CubeListBuilder.create().texOffs(88, 54).addBox(-1.5F, -3.5F, -1.0F, 3.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(10.6066F, 3.0F, -10.6066F, -0.3142F, -0.7854F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ray_glow_3_r1", CubeListBuilder.create().texOffs(62, 12).addBox(-1.5F, -3.5F, -1.0F, 3.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(14.4889F, 3.0F, 3.8823F, -0.3142F, -1.8326F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ray_glow_2_r1", CubeListBuilder.create().texOffs(77, 54).addBox(-1.5F, -3.5F, -1.0F, 3.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.8823F, 3.0F, 14.4889F, -0.3142F, -2.8798F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ray_glow_1_r1", CubeListBuilder.create().texOffs(66, 54).addBox(-1.5F, -3.5F, -1.0F, 3.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.6066F, 3.0F, 10.6066F, -0.3142F, 2.3562F, 0.0F));
        solarCrown.addOrReplaceChild("crown_flare_6_r1", CubeListBuilder.create().texOffs(31, 12).addBox(-4.5F, -2.5F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-14.8492F, -1.0F, -14.8492F, 0.2094F, 0.7854F, 0.0F));
        solarCrown.addOrReplaceChild("crown_flare_5_r1", CubeListBuilder.create().texOffs(0, 12).addBox(-4.5F, -2.5F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.4352F, -1.0F, -20.2844F, 0.2094F, -0.2618F, 0.0F));
        solarCrown.addOrReplaceChild("crown_flare_4_r1", CubeListBuilder.create().texOffs(93, 0).addBox(-4.5F, -2.5F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(20.2844F, -1.0F, -5.4352F, 0.2094F, -1.309F, 0.0F));
        solarCrown.addOrReplaceChild("crown_flare_3_r1", CubeListBuilder.create().texOffs(62, 0).addBox(-4.5F, -2.5F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(14.8492F, -1.0F, 14.8492F, 0.2094F, -2.3562F, 0.0F));
        solarCrown.addOrReplaceChild("crown_flare_2_r1", CubeListBuilder.create().texOffs(31, 0).addBox(-4.5F, -2.5F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.4352F, -1.0F, 20.2844F, 0.2094F, 2.8798F, 0.0F));
        solarCrown.addOrReplaceChild("crown_flare_1_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -2.5F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-20.2844F, -1.0F, 5.4352F, 0.2094F, 1.8326F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ring_12_r1", CubeListBuilder.create().texOffs(33, 54).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-17.4071F, 0.0F, -10.05F, 0.0F, 1.0472F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ring_11_r1", CubeListBuilder.create().texOffs(0, 54).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-10.0F, 0.0F, -17.3205F, 0.0F, 0.5236F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ring_9_r1", CubeListBuilder.create().texOffs(33, 44).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(10.0F, 0.0F, -17.3205F, 0.0F, -0.5236F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ring_8_r1", CubeListBuilder.create().texOffs(0, 44).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(17.4071F, 0.0F, -10.05F, 0.0F, -1.0472F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ring_7_r1", CubeListBuilder.create().texOffs(66, 34).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(20.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ring_6_r1", CubeListBuilder.create().texOffs(33, 34).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(17.4071F, 0.0F, 10.05F, 0.0F, -2.0944F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ring_5_r1", CubeListBuilder.create().texOffs(0, 34).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(10.0F, 0.0F, 17.3205F, 0.0F, -2.618F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ring_4_r1", CubeListBuilder.create().texOffs(66, 24).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(0.0F, 0.0F, 20.1F, 0.0F, 3.1416F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ring_3_r1", CubeListBuilder.create().texOffs(33, 24).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(-10.0F, 0.0F, 17.3205F, 0.0F, 2.618F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ring_2_r1", CubeListBuilder.create().texOffs(0, 24).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(-17.4071F, 0.0F, 10.05F, 0.0F, 2.0944F, 0.0F));
        solarCrown.addOrReplaceChild("crown_ring_1_r1", CubeListBuilder.create().texOffs(75, 12).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.4F)), PartPose.offsetAndRotation(-20.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        PartDefinition thermalMid = partdefinition.addOrReplaceChild("thermal_mid", CubeListBuilder.create()
                        .texOffs(0, 84).addBox(-5.5F, -2.0F, -16.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 11.0F, 0.0F));

        thermalMid.addOrReplaceChild("mid_ember_glow_8_r1", CubeListBuilder.create().texOffs(78, 94).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-14.7821F, 0.0F, -6.1229F, 0.3142F, 0.829F, 0.0F));
        thermalMid.addOrReplaceChild("mid_ember_glow_7_r1", CubeListBuilder.create().texOffs(57, 94).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.1229F, 0.0F, -14.7821F, 0.3142F, 0.0436F, 0.0F));
        thermalMid.addOrReplaceChild("mid_ember_glow_6_r1", CubeListBuilder.create().texOffs(38, 94).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.1229F, 0.0F, -14.7821F, 0.3142F, -0.7418F, 0.0F));
        thermalMid.addOrReplaceChild("mid_ember_glow_5_r1", CubeListBuilder.create().texOffs(19, 94).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(14.7821F, 0.0F, -6.1229F, 0.3142F, -1.5272F, 0.0F));
        thermalMid.addOrReplaceChild("mid_ember_glow_4_r1", CubeListBuilder.create().texOffs(0, 94).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(14.7821F, 0.0F, 6.1229F, 0.3142F, -2.3126F, 0.0F));
        thermalMid.addOrReplaceChild("mid_ember_glow_3_r1", CubeListBuilder.create().texOffs(106, 84).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.1229F, 0.0F, 14.7821F, 0.3142F, -3.098F, 0.0F));
        thermalMid.addOrReplaceChild("mid_ember_glow_2_r1", CubeListBuilder.create().texOffs(87, 84).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.1229F, 0.0F, 14.7821F, 0.3142F, 2.3998F, 0.0F));
        thermalMid.addOrReplaceChild("mid_ember_glow_1_r1", CubeListBuilder.create().texOffs(66, 84).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-14.7821F, 0.0F, 6.1229F, 0.3142F, 1.6144F, 0.0F));
        thermalMid.addOrReplaceChild("mid_ring_8_r1", CubeListBuilder.create().texOffs(33, 84).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.9702F, 0.0F, -9.9702F, 0.0F, 0.7854F, 0.0F));
        thermalMid.addOrReplaceChild("mid_ring_6_r1", CubeListBuilder.create().texOffs(66, 74).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(9.9702F, 0.0F, -9.9702F, 0.0F, -0.7854F, 0.0F));
        thermalMid.addOrReplaceChild("mid_ring_5_r1", CubeListBuilder.create().texOffs(33, 74).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(14.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        thermalMid.addOrReplaceChild("mid_ring_4_r1", CubeListBuilder.create().texOffs(0, 74).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(9.9702F, 0.0F, 9.9702F, 0.0F, -2.3562F, 0.0F));
        thermalMid.addOrReplaceChild("mid_ring_3_r1", CubeListBuilder.create().texOffs(66, 64).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0.0F, 0.0F, 14.0F, 0.0F, 3.1416F, 0.0F));
        thermalMid.addOrReplaceChild("mid_ring_2_r1", CubeListBuilder.create().texOffs(33, 64).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(-9.9702F, 0.0F, 9.9702F, 0.0F, 2.3562F, 0.0F));
        thermalMid.addOrReplaceChild("mid_ring_1_r1", CubeListBuilder.create().texOffs(0, 64).addBox(-5.5F, -2.0F, -2.5F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(-14.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        PartDefinition ignitionEye = partdefinition.addOrReplaceChild("ignition_eye", CubeListBuilder.create()
                        .texOffs(17, 103).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.05F))
                        .texOffs(19, 111).addBox(-3.0F, -1.5F, -8.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 18.0F, 0.0F));

        ignitionEye.addOrReplaceChild("eye_bolt_glow_4_r1", CubeListBuilder.create().texOffs(120, 94).addBox(-1.0F, -3.5F, -0.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, -5.0F, -0.384F, 0.0F, 0.0F));
        ignitionEye.addOrReplaceChild("eye_bolt_glow_3_r1", CubeListBuilder.create().texOffs(113, 94).addBox(-1.0F, -3.5F, -0.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, 4.0F, 0.0F, -0.384F, -1.5708F, 0.0F));
        ignitionEye.addOrReplaceChild("eye_bolt_glow_2_r1", CubeListBuilder.create().texOffs(106, 94).addBox(-1.0F, -3.5F, -0.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, 5.0F, -0.384F, 3.1416F, 0.0F));
        ignitionEye.addOrReplaceChild("eye_bolt_glow_1_r1", CubeListBuilder.create().texOffs(99, 94).addBox(-1.0F, -3.5F, -0.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 4.0F, 0.0F, -0.384F, 1.5708F, 0.0F));
        ignitionEye.addOrReplaceChild("eye_ring_glow_8_r1", CubeListBuilder.create().texOffs(38, 111).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0205F, 0.0F, -5.0205F, 0.0F, 0.7854F, 0.0F));
        ignitionEye.addOrReplaceChild("eye_ring_glow_6_r1", CubeListBuilder.create().texOffs(0, 111).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(5.0205F, 0.0F, -5.0205F, 0.0F, -0.7854F, 0.0F));
        ignitionEye.addOrReplaceChild("eye_ring_glow_5_r1", CubeListBuilder.create().texOffs(104, 103).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        ignitionEye.addOrReplaceChild("eye_ring_glow_4_r1", CubeListBuilder.create().texOffs(85, 103).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(5.0205F, 0.0F, 5.0205F, 0.0F, -2.3562F, 0.0F));
        ignitionEye.addOrReplaceChild("eye_ring_glow_3_r1", CubeListBuilder.create().texOffs(66, 103).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 7.0F, 0.0F, 3.1416F, 0.0F));
        ignitionEye.addOrReplaceChild("eye_ring_glow_2_r1", CubeListBuilder.create().texOffs(45, 103).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0205F, 0.0F, 5.0205F, 0.0F, 2.3562F, 0.0F));
        ignitionEye.addOrReplaceChild("eye_ring_glow_1_r1", CubeListBuilder.create().texOffs(26, 103).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        ignitionEye.addOrReplaceChild("eye_core_glow_r1", CubeListBuilder.create().texOffs(0, 103).addBox(-2.0F, -1.5F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        PartDefinition outerEmbers = partdefinition.addOrReplaceChild("outer_embers", CubeListBuilder.create(), PartPose.offset(0.0F, 8.0F, 0.0F));

        outerEmbers.addOrReplaceChild("domain_ember_glow_6_r1", CubeListBuilder.create().texOffs(0, 118).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-21.6506F, 0.0F, -12.5F, -0.2618F, 0.4363F, 0.0F));
        outerEmbers.addOrReplaceChild("domain_ember_glow_5_r1", CubeListBuilder.create().texOffs(109, 111).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -25.0F, -0.2618F, -0.6109F, 0.0F));
        outerEmbers.addOrReplaceChild("domain_ember_glow_4_r1", CubeListBuilder.create().texOffs(96, 111).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(21.6506F, 0.0F, -12.5F, -0.2618F, -1.6581F, 0.0F));
        outerEmbers.addOrReplaceChild("domain_ember_glow_3_r1", CubeListBuilder.create().texOffs(83, 111).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(21.6506F, 0.0F, 12.5F, -0.2618F, -2.7053F, 0.0F));
        outerEmbers.addOrReplaceChild("domain_ember_glow_2_r1", CubeListBuilder.create().texOffs(70, 111).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 25.0F, -0.2618F, 2.5307F, 0.0F));
        outerEmbers.addOrReplaceChild("domain_ember_glow_1_r1", CubeListBuilder.create().texOffs(57, 111).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-21.6506F, 0.0F, 12.5F, -0.2618F, 1.4835F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 256);
    }

    @Override
    public void setupAnim(FlashoverEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.solarCrown.yRot = ageInTicks * 0.035F;
        this.thermalMid.yRot = -ageInTicks * 0.060F;
        this.ignitionEye.yRot = ageInTicks * 0.110F;
        this.outerEmbers.yRot = -ageInTicks * 0.025F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        int rgb = color & 0x00FFFFFF;
        int alpha = (color >>> 24) & 0xFF;

        ignitionEye.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        int midColor = rgb | ((int) (alpha * 0.88F) << 24);
        thermalMid.render(poseStack, vertexConsumer, packedLight, packedOverlay, midColor);
        int crownColor = rgb | ((int) (alpha * 0.82F) << 24);
        solarCrown.render(poseStack, vertexConsumer, packedLight, packedOverlay, crownColor);
        int emberColor = rgb | ((int) (alpha * 0.90F) << 24);
        outerEmbers.render(poseStack, vertexConsumer, packedLight, packedOverlay, emberColor);
    }
}
