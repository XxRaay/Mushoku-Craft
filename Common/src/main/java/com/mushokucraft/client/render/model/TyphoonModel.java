package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.TyphoonEntity;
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

public class TyphoonModel extends EntityModel<TyphoonEntity> {
	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "typhoon"), "main");
	private final ModelPart hurricane_crown;
	private final ModelPart feeder_band;
	private final ModelPart eyewall;
	private final ModelPart storm_eye;

	public TyphoonModel(ModelPart root) {
		this.hurricane_crown = root.getChild("hurricane_crown");
		this.feeder_band = root.getChild("feeder_band");
		this.eyewall = root.getChild("eyewall");
		this.storm_eye = root.getChild("storm_eye");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition hurricane_crown = partdefinition.addOrReplaceChild("hurricane_crown", CubeListBuilder.create().texOffs(70, 72).addBox(-5.5F, -2.5F, -24.12F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -12.0F, 0.0F));

		PartDefinition crown_crest_glow_6_r1 = hurricane_crown.addOrReplaceChild("crown_crest_glow_6_r1", CubeListBuilder.create().texOffs(30, 96).addBox(-1.5F, -3.5F, -2.0F, 3.0F, 7.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-16.4207F, 3.0F, -4.3999F, -0.3491F, 1.7279F, 0.0F));

		PartDefinition crown_crest_glow_5_r1 = hurricane_crown.addOrReplaceChild("crown_crest_glow_5_r1", CubeListBuilder.create().texOffs(15, 96).addBox(-1.5F, -3.5F, -2.0F, 3.0F, 7.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-4.3999F, 3.0F, -16.4207F, -0.3491F, 0.6807F, 0.0F));

		PartDefinition crown_crest_glow_4_r1 = hurricane_crown.addOrReplaceChild("crown_crest_glow_4_r1", CubeListBuilder.create().texOffs(0, 96).addBox(-1.5F, -3.5F, -2.0F, 3.0F, 7.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(12.0208F, 3.0F, -12.0208F, -0.3491F, -0.3665F, 0.0F));

		PartDefinition crown_crest_glow_3_r1 = hurricane_crown.addOrReplaceChild("crown_crest_glow_3_r1", CubeListBuilder.create().texOffs(100, 84).addBox(-1.5F, -3.5F, -2.0F, 3.0F, 7.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(16.4207F, 3.0F, 4.3999F, -0.3491F, -1.4137F, 0.0F));

		PartDefinition crown_crest_glow_2_r1 = hurricane_crown.addOrReplaceChild("crown_crest_glow_2_r1", CubeListBuilder.create().texOffs(85, 84).addBox(-1.5F, -3.5F, -2.0F, 3.0F, 7.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(4.3999F, 3.0F, 16.4207F, -0.3491F, -2.4609F, 0.0F));

		PartDefinition crown_crest_glow_1_r1 = hurricane_crown.addOrReplaceChild("crown_crest_glow_1_r1", CubeListBuilder.create().texOffs(70, 84).addBox(-1.5F, -3.5F, -2.0F, 3.0F, 7.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-12.0208F, 3.0F, 12.0208F, -0.3491F, 2.7751F, 0.0F));

		PartDefinition crown_spiral_arm_6_r1 = hurricane_crown.addOrReplaceChild("crown_spiral_arm_6_r1", CubeListBuilder.create().texOffs(78, 17).addBox(-3.5F, -2.0F, -6.0F, 7.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-17.6777F, -1.0F, -17.6777F, 0.1396F, 0.1745F, 0.1396F));

		PartDefinition crown_spiral_arm_5_r1 = hurricane_crown.addOrReplaceChild("crown_spiral_arm_5_r1", CubeListBuilder.create().texOffs(39, 17).addBox(-3.5F, -2.0F, -6.0F, 7.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.4705F, -1.0F, -24.1481F, 0.1396F, -0.8727F, 0.1396F));

		PartDefinition crown_spiral_arm_4_r1 = hurricane_crown.addOrReplaceChild("crown_spiral_arm_4_r1", CubeListBuilder.create().texOffs(0, 17).addBox(-3.5F, -2.0F, -6.0F, 7.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(24.1481F, -1.0F, -6.4705F, 0.1396F, -1.9199F, 0.1396F));

		PartDefinition crown_spiral_arm_3_r1 = hurricane_crown.addOrReplaceChild("crown_spiral_arm_3_r1", CubeListBuilder.create().texOffs(78, 0).addBox(-3.5F, -2.0F, -6.0F, 7.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(17.6777F, -1.0F, 17.6777F, 0.1396F, -2.9671F, 0.1396F));

		PartDefinition crown_spiral_arm_2_r1 = hurricane_crown.addOrReplaceChild("crown_spiral_arm_2_r1", CubeListBuilder.create().texOffs(39, 0).addBox(-3.5F, -2.0F, -6.0F, 7.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.4705F, -1.0F, 24.1481F, 0.1396F, 2.2689F, 0.1396F));

		PartDefinition crown_spiral_arm_1_r1 = hurricane_crown.addOrReplaceChild("crown_spiral_arm_1_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -2.0F, -6.0F, 7.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-24.1481F, -1.0F, 6.4705F, 0.1396F, 1.2217F, 0.1396F));

		PartDefinition crown_cloud_ring_12_r1 = hurricane_crown.addOrReplaceChild("crown_cloud_ring_12_r1", CubeListBuilder.create().texOffs(35, 84).addBox(-5.5F, -2.5F, -3.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-18.2905F, 0.0F, -10.56F, 0.0F, 1.0472F, 0.0F));

		PartDefinition crown_cloud_ring_11_r1 = hurricane_crown.addOrReplaceChild("crown_cloud_ring_11_r1", CubeListBuilder.create().texOffs(0, 84).addBox(-5.5F, -2.5F, -3.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-10.5F, 0.0F, -18.1865F, 0.0F, 0.5236F, 0.0F));

		PartDefinition crown_cloud_ring_9_r1 = hurricane_crown.addOrReplaceChild("crown_cloud_ring_9_r1", CubeListBuilder.create().texOffs(35, 72).addBox(-5.5F, -2.5F, -3.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(10.5F, 0.0F, -18.1865F, 0.0F, -0.5236F, 0.0F));

		PartDefinition crown_cloud_ring_8_r1 = hurricane_crown.addOrReplaceChild("crown_cloud_ring_8_r1", CubeListBuilder.create().texOffs(0, 72).addBox(-5.5F, -2.5F, -3.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(18.2905F, 0.0F, -10.56F, 0.0F, -1.0472F, 0.0F));

		PartDefinition crown_cloud_ring_7_r1 = hurricane_crown.addOrReplaceChild("crown_cloud_ring_7_r1", CubeListBuilder.create().texOffs(70, 60).addBox(-5.5F, -2.5F, -3.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(21.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition crown_cloud_ring_6_r1 = hurricane_crown.addOrReplaceChild("crown_cloud_ring_6_r1", CubeListBuilder.create().texOffs(35, 60).addBox(-5.5F, -2.5F, -3.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(18.2905F, 0.0F, 10.56F, 0.0F, -2.0944F, 0.0F));

		PartDefinition crown_cloud_ring_5_r1 = hurricane_crown.addOrReplaceChild("crown_cloud_ring_5_r1", CubeListBuilder.create().texOffs(0, 60).addBox(-5.5F, -2.5F, -3.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(10.5F, 0.0F, 18.1865F, 0.0F, -2.618F, 0.0F));

		PartDefinition crown_cloud_ring_4_r1 = hurricane_crown.addOrReplaceChild("crown_cloud_ring_4_r1", CubeListBuilder.create().texOffs(70, 48).addBox(-5.5F, -2.5F, -3.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(0.0F, 0.0F, 21.12F, 0.0F, 3.1416F, 0.0F));

		PartDefinition crown_cloud_ring_3_r1 = hurricane_crown.addOrReplaceChild("crown_cloud_ring_3_r1", CubeListBuilder.create().texOffs(35, 48).addBox(-5.5F, -2.5F, -3.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(-10.5F, 0.0F, 18.1865F, 0.0F, 2.618F, 0.0F));

		PartDefinition crown_cloud_ring_2_r1 = hurricane_crown.addOrReplaceChild("crown_cloud_ring_2_r1", CubeListBuilder.create().texOffs(0, 48).addBox(-5.5F, -2.5F, -3.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-18.2905F, 0.0F, 10.56F, 0.0F, 2.0944F, 0.0F));

		PartDefinition crown_cloud_ring_1_r1 = hurricane_crown.addOrReplaceChild("crown_cloud_ring_1_r1", CubeListBuilder.create().texOffs(68, 34).addBox(-5.5F, -2.5F, -3.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-21.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition feeder_band = partdefinition.addOrReplaceChild("feeder_band", CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, 0.0F));

		PartDefinition feeder_blade_glow_5_r1 = feeder_band.addOrReplaceChild("feeder_blade_glow_5_r1", CubeListBuilder.create().texOffs(57, 34).addBox(-1.0F, -4.5F, -1.5F, 2.0F, 9.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-10.9371F, 3.0F, -3.5537F, -0.4189F, 0.7679F, 0.0F));

		PartDefinition feeder_blade_glow_4_r1 = feeder_band.addOrReplaceChild("feeder_blade_glow_4_r1", CubeListBuilder.create().texOffs(46, 34).addBox(-1.0F, -4.5F, -1.5F, 2.0F, 9.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, 3.0F, -11.5F, -0.4189F, -0.4887F, 0.0F));

		PartDefinition feeder_blade_glow_3_r1 = feeder_band.addOrReplaceChild("feeder_blade_glow_3_r1", CubeListBuilder.create().texOffs(35, 34).addBox(-1.0F, -4.5F, -1.5F, 2.0F, 9.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(10.9371F, 3.0F, -3.5537F, -0.4189F, -1.7453F, 0.0F));

		PartDefinition feeder_blade_glow_2_r1 = feeder_band.addOrReplaceChild("feeder_blade_glow_2_r1", CubeListBuilder.create().texOffs(24, 34).addBox(-1.0F, -4.5F, -1.5F, 2.0F, 9.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(6.7595F, 3.0F, 9.3037F, -0.4189F, -3.002F, 0.0F));

		PartDefinition feeder_blade_glow_1_r1 = feeder_band.addOrReplaceChild("feeder_blade_glow_1_r1", CubeListBuilder.create().texOffs(13, 34).addBox(-1.0F, -4.5F, -1.5F, 2.0F, 9.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-6.7595F, 3.0F, 9.3037F, -0.4189F, 2.0246F, 0.0F));

		PartDefinition feeder_shelf_5_r1 = feeder_band.addOrReplaceChild("feeder_shelf_5_r1", CubeListBuilder.create().texOffs(27, 108).addBox(-2.5F, -1.5F, -4.0F, 5.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.1107F, 1.0F, -12.5398F, 0.2094F, 1.1868F, 0.0F));

		PartDefinition feeder_shelf_4_r1 = feeder_band.addOrReplaceChild("feeder_shelf_4_r1", CubeListBuilder.create().texOffs(0, 108).addBox(-2.5F, -1.5F, -4.0F, 5.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(9.1107F, 1.0F, -12.5398F, 0.2094F, -0.0698F, 0.0F));

		PartDefinition feeder_shelf_3_r1 = feeder_band.addOrReplaceChild("feeder_shelf_3_r1", CubeListBuilder.create().texOffs(101, 96).addBox(-2.5F, -1.5F, -4.0F, 5.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(14.7414F, 1.0F, 4.7898F, 0.2094F, -1.3265F, 0.0F));

		PartDefinition feeder_shelf_2_r1 = feeder_band.addOrReplaceChild("feeder_shelf_2_r1", CubeListBuilder.create().texOffs(74, 96).addBox(-2.5F, -1.5F, -4.0F, 5.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 1.0F, 15.5F, 0.2094F, 3.7001F, 0.0F));

		PartDefinition feeder_shelf_1_r1 = feeder_band.addOrReplaceChild("feeder_shelf_1_r1", CubeListBuilder.create().texOffs(45, 96).addBox(-2.5F, -1.5F, -4.0F, 5.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-14.7414F, 1.0F, 4.7898F, 0.2094F, 2.4435F, 0.0F));

		PartDefinition feeder_ring_10_r1 = feeder_band.addOrReplaceChild("feeder_ring_10_r1", CubeListBuilder.create().texOffs(75, 129).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-11.4233F, 0.0F, -8.2995F, 0.0F, 0.9425F, 0.0F));

		PartDefinition feeder_ring_9_r1 = feeder_band.addOrReplaceChild("feeder_ring_9_r1", CubeListBuilder.create().texOffs(50, 129).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-4.3262F, 0.0F, -13.3148F, 0.0F, 0.3142F, 0.0F));

		PartDefinition feeder_ring_8_r1 = feeder_band.addOrReplaceChild("feeder_ring_8_r1", CubeListBuilder.create().texOffs(25, 129).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(4.3633F, 0.0F, -13.4289F, 0.0F, -0.3142F, 0.0F));

		PartDefinition feeder_ring_7_r1 = feeder_band.addOrReplaceChild("feeder_ring_7_r1", CubeListBuilder.create().texOffs(0, 129).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(11.3262F, 0.0F, -8.229F, 0.0F, -0.9425F, 0.0F));

		PartDefinition feeder_ring_6_r1 = feeder_band.addOrReplaceChild("feeder_ring_6_r1", CubeListBuilder.create().texOffs(100, 120).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(14.12F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition feeder_ring_5_r1 = feeder_band.addOrReplaceChild("feeder_ring_5_r1", CubeListBuilder.create().texOffs(75, 120).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(11.3262F, 0.0F, 8.229F, 0.0F, -2.1991F, 0.0F));

		PartDefinition feeder_ring_4_r1 = feeder_band.addOrReplaceChild("feeder_ring_4_r1", CubeListBuilder.create().texOffs(50, 120).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(4.3633F, 0.0F, 13.4289F, 0.0F, -2.8274F, 0.0F));

		PartDefinition feeder_ring_3_r1 = feeder_band.addOrReplaceChild("feeder_ring_3_r1", CubeListBuilder.create().texOffs(25, 120).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(-4.3262F, 0.0F, 13.3148F, 0.0F, 2.8274F, 0.0F));

		PartDefinition feeder_ring_2_r1 = feeder_band.addOrReplaceChild("feeder_ring_2_r1", CubeListBuilder.create().texOffs(0, 120).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.4F)), PartPose.offsetAndRotation(-11.4233F, 0.0F, 8.2995F, 0.0F, 2.1991F, 0.0F));

		PartDefinition feeder_ring_1_r1 = feeder_band.addOrReplaceChild("feeder_ring_1_r1", CubeListBuilder.create().texOffs(98, 108).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.45F)), PartPose.offsetAndRotation(-14.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition eyewall = partdefinition.addOrReplaceChild("eyewall", CubeListBuilder.create().texOffs(0, 146).addBox(-3.0F, -2.0F, -10.0F, 6.0F, 4.0F, 3.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, 8.0F, 0.0F));

		PartDefinition eyewall_fin_glow_4_r1 = eyewall.addOrReplaceChild("eyewall_fin_glow_4_r1", CubeListBuilder.create().texOffs(87, 108).addBox(-1.0F, -4.0F, -1.5F, 2.0F, 8.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-4.5962F, 4.0F, -4.5962F, 0.4363F, 1.1694F, 0.0F));

		PartDefinition eyewall_fin_glow_3_r1 = eyewall.addOrReplaceChild("eyewall_fin_glow_3_r1", CubeListBuilder.create().texOffs(76, 108).addBox(-1.0F, -4.0F, -1.5F, 2.0F, 8.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(4.5962F, 4.0F, -4.5962F, 0.4363F, -0.4014F, 0.0F));

		PartDefinition eyewall_fin_glow_2_r1 = eyewall.addOrReplaceChild("eyewall_fin_glow_2_r1", CubeListBuilder.create().texOffs(65, 108).addBox(-1.0F, -4.0F, -1.5F, 2.0F, 8.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(4.5962F, 4.0F, 4.5962F, 0.4363F, -1.9722F, 0.0F));

		PartDefinition eyewall_fin_glow_1_r1 = eyewall.addOrReplaceChild("eyewall_fin_glow_1_r1", CubeListBuilder.create().texOffs(54, 108).addBox(-1.0F, -4.0F, -1.5F, 2.0F, 8.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-4.5962F, 4.0F, 4.5962F, 0.4363F, 2.7402F, 0.0F));

		PartDefinition eyewall_ring_8_r1 = eyewall.addOrReplaceChild("eyewall_ring_8_r1", CubeListBuilder.create().texOffs(19, 146).addBox(-3.0F, -2.0F, -1.5F, 6.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.0953F, 0.0F, -6.0953F, 0.0F, 0.7854F, 0.0F));

		PartDefinition eyewall_ring_6_r1 = eyewall.addOrReplaceChild("eyewall_ring_6_r1", CubeListBuilder.create().texOffs(95, 138).addBox(-3.0F, -2.0F, -1.5F, 6.0F, 4.0F, 3.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(6.0953F, 0.0F, -6.0953F, 0.0F, -0.7854F, 0.0F));

		PartDefinition eyewall_ring_5_r1 = eyewall.addOrReplaceChild("eyewall_ring_5_r1", CubeListBuilder.create().texOffs(76, 138).addBox(-3.0F, -2.0F, -1.5F, 6.0F, 4.0F, 3.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(8.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition eyewall_ring_4_r1 = eyewall.addOrReplaceChild("eyewall_ring_4_r1", CubeListBuilder.create().texOffs(57, 138).addBox(-3.0F, -2.0F, -1.5F, 6.0F, 4.0F, 3.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(6.0953F, 0.0F, 6.0953F, 0.0F, -2.3562F, 0.0F));

		PartDefinition eyewall_ring_3_r1 = eyewall.addOrReplaceChild("eyewall_ring_3_r1", CubeListBuilder.create().texOffs(38, 138).addBox(-3.0F, -2.0F, -1.5F, 6.0F, 4.0F, 3.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0.0F, 0.0F, 8.5F, 0.0F, 3.1416F, 0.0F));

		PartDefinition eyewall_ring_2_r1 = eyewall.addOrReplaceChild("eyewall_ring_2_r1", CubeListBuilder.create().texOffs(19, 138).addBox(-3.0F, -2.0F, -1.5F, 6.0F, 4.0F, 3.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(-6.0953F, 0.0F, 6.0953F, 0.0F, 2.3562F, 0.0F));

		PartDefinition eyewall_ring_1_r1 = eyewall.addOrReplaceChild("eyewall_ring_1_r1", CubeListBuilder.create().texOffs(0, 138).addBox(-3.0F, -2.0F, -1.5F, 6.0F, 4.0F, 3.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-8.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition storm_eye = partdefinition.addOrReplaceChild("storm_eye", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));

		PartDefinition eye_pillar_glow_r1 = storm_eye.addOrReplaceChild("eye_pillar_glow_r1", CubeListBuilder.create().texOffs(0, 34).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 10.0F, 3.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

		PartDefinition eye_core_glow_r1 = storm_eye.addOrReplaceChild("eye_core_glow_r1", CubeListBuilder.create().texOffs(100, 129).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.7854F, -0.7854F, 0.0F));

		PartDefinition eye_shard_glow_4_r1 = storm_eye.addOrReplaceChild("eye_shard_glow_4_r1", CubeListBuilder.create().texOffs(67, 146).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, 0.0F, -4.2F, -0.3142F, -0.4363F, 0.0F));

		PartDefinition eye_shard_glow_3_r1 = storm_eye.addOrReplaceChild("eye_shard_glow_3_r1", CubeListBuilder.create().texOffs(58, 146).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(4.2F, 0.0F, 0.0F, -0.3142F, -2.0071F, 0.0F));

		PartDefinition eye_shard_glow_2_r1 = storm_eye.addOrReplaceChild("eye_shard_glow_2_r1", CubeListBuilder.create().texOffs(49, 146).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, 0.0F, 4.2F, -0.3142F, 2.7053F, 0.0F));

		PartDefinition eye_shard_glow_1_r1 = storm_eye.addOrReplaceChild("eye_shard_glow_1_r1", CubeListBuilder.create().texOffs(40, 146).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-4.2F, 0.0F, 0.0F, -0.3142F, 1.1345F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 256);
	}

	@Override
	public void setupAnim(TyphoonEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.hurricane_crown.yRot = ageInTicks * 0.035F;
		this.feeder_band.yRot = -ageInTicks * 0.065F;
		this.eyewall.yRot = ageInTicks * 0.11F;
		this.storm_eye.yRot = -ageInTicks * 0.18F;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
		int rgb = color & 0x00FFFFFF;
		int alpha = (color >>> 24) & 0xFF;

		int crownColor = rgb | ((int) (alpha * 0.80F) << 24);
		hurricane_crown.render(poseStack, vertexConsumer, packedLight, packedOverlay, crownColor);
		int feederColor = rgb | ((int) (alpha * 0.85F) << 24);
		feeder_band.render(poseStack, vertexConsumer, packedLight, packedOverlay, feederColor);
		int eyewallColor = rgb | ((int) (alpha * 0.90F) << 24);
		eyewall.render(poseStack, vertexConsumer, packedLight, packedOverlay, eyewallColor);
		storm_eye.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
	}
}