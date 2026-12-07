package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.TornadoEntity;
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

public class TornadoModel extends EntityModel<TornadoEntity> {
	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "tornado"), "main");
	private final ModelPart vortex_base;
	private final ModelPart vortex_lower;
	private final ModelPart vortex_mid;
	private final ModelPart vortex_crown;

	public TornadoModel(ModelPart root) {
		this.vortex_base = root.getChild("vortex_base");
		this.vortex_lower = root.getChild("vortex_lower");
		this.vortex_mid = root.getChild("vortex_mid");
		this.vortex_crown = root.getChild("vortex_crown");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition vortex_base = partdefinition.addOrReplaceChild("vortex_base", CubeListBuilder.create().texOffs(13, 123).addBox(-2.0F, -1.5F, -6.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, 20.0F, 0.0F));

		PartDefinition core_eye_base_glow_r1 = vortex_base.addOrReplaceChild("core_eye_base_glow_r1", CubeListBuilder.create().texOffs(11, 61).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

		PartDefinition base_blade_glow_4_r1 = vortex_base.addOrReplaceChild("base_blade_glow_4_r1", CubeListBuilder.create().texOffs(57, 61).addBox(-1.0F, -3.5F, -1.5F, 2.0F, 7.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-4.1012F, -1.0F, -4.1012F, -0.384F, 0.2618F, -0.2618F));

		PartDefinition base_blade_glow_3_r1 = vortex_base.addOrReplaceChild("base_blade_glow_3_r1", CubeListBuilder.create().texOffs(46, 61).addBox(-1.0F, -3.5F, -1.5F, 2.0F, 7.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(4.1012F, -1.0F, -4.1012F, -0.384F, -1.309F, -0.2618F));

		PartDefinition base_blade_glow_2_r1 = vortex_base.addOrReplaceChild("base_blade_glow_2_r1", CubeListBuilder.create().texOffs(35, 61).addBox(-1.0F, -3.5F, -1.5F, 2.0F, 7.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(4.1012F, -1.0F, 4.1012F, -0.384F, -2.8798F, -0.2618F));

		PartDefinition base_blade_glow_1_r1 = vortex_base.addOrReplaceChild("base_blade_glow_1_r1", CubeListBuilder.create().texOffs(24, 61).addBox(-1.0F, -3.5F, -1.5F, 2.0F, 7.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-4.1012F, -1.0F, 4.1012F, -0.384F, 1.8326F, -0.2618F));

		PartDefinition base_ring_8_r1 = vortex_base.addOrReplaceChild("base_ring_8_r1", CubeListBuilder.create().texOffs(26, 123).addBox(-2.0F, -1.5F, -1.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.6204F, 0.0F, -3.6204F, 0.0F, 0.7854F, 0.0F));

		PartDefinition base_ring_6_r1 = vortex_base.addOrReplaceChild("base_ring_6_r1", CubeListBuilder.create().texOffs(0, 123).addBox(-2.0F, -1.5F, -1.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(3.6204F, 0.0F, -3.6204F, 0.0F, -0.7854F, 0.0F));

		PartDefinition base_ring_5_r1 = vortex_base.addOrReplaceChild("base_ring_5_r1", CubeListBuilder.create().texOffs(109, 116).addBox(-2.0F, -1.5F, -1.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition base_ring_4_r1 = vortex_base.addOrReplaceChild("base_ring_4_r1", CubeListBuilder.create().texOffs(96, 116).addBox(-2.0F, -1.5F, -1.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(3.6204F, 0.0F, 3.6204F, 0.0F, -2.3562F, 0.0F));

		PartDefinition base_ring_3_r1 = vortex_base.addOrReplaceChild("base_ring_3_r1", CubeListBuilder.create().texOffs(83, 116).addBox(-2.0F, -1.5F, -1.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 5.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition base_ring_2_r1 = vortex_base.addOrReplaceChild("base_ring_2_r1", CubeListBuilder.create().texOffs(70, 116).addBox(-2.0F, -1.5F, -1.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(-3.6204F, 0.0F, 3.6204F, 0.0F, 2.3562F, 0.0F));

		PartDefinition base_ring_1_r1 = vortex_base.addOrReplaceChild("base_ring_1_r1", CubeListBuilder.create().texOffs(57, 116).addBox(-2.0F, -1.5F, -1.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition vortex_lower = partdefinition.addOrReplaceChild("vortex_lower", CubeListBuilder.create().texOffs(19, 116).addBox(-3.0F, -1.5F, -9.7F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, 10.0F, 0.0F));

		PartDefinition core_eye_lower_glow_r1 = vortex_lower.addOrReplaceChild("core_eye_lower_glow_r1", CubeListBuilder.create().texOffs(26, 18).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

		PartDefinition lower_fin_glow_4_r1 = vortex_lower.addOrReplaceChild("lower_fin_glow_4_r1", CubeListBuilder.create().texOffs(13, 18).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 10.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-3.4442F, -1.0F, -8.3149F, 0.4189F, 0.8814F, 0.2094F));

		PartDefinition lower_fin_glow_3_r1 = vortex_lower.addOrReplaceChild("lower_fin_glow_3_r1", CubeListBuilder.create().texOffs(0, 18).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 10.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(8.3149F, -1.0F, -3.4442F, 0.4189F, -0.6894F, 0.2094F));

		PartDefinition lower_fin_glow_2_r1 = vortex_lower.addOrReplaceChild("lower_fin_glow_2_r1", CubeListBuilder.create().texOffs(109, 0).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 10.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(3.4442F, -1.0F, 8.3149F, 0.4189F, -2.2602F, 0.2094F));

		PartDefinition lower_fin_glow_1_r1 = vortex_lower.addOrReplaceChild("lower_fin_glow_1_r1", CubeListBuilder.create().texOffs(96, 0).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 10.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-8.3149F, -1.0F, 3.4442F, 0.4189F, 2.4522F, 0.2094F));

		PartDefinition lower_ring_8_r1 = vortex_lower.addOrReplaceChild("lower_ring_8_r1", CubeListBuilder.create().texOffs(38, 116).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.8831F, 0.0F, -5.8831F, 0.0F, 0.7854F, 0.0F));

		PartDefinition lower_ring_6_r1 = vortex_lower.addOrReplaceChild("lower_ring_6_r1", CubeListBuilder.create().texOffs(0, 116).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(5.8831F, 0.0F, -5.8831F, 0.0F, -0.7854F, 0.0F));

		PartDefinition lower_ring_5_r1 = vortex_lower.addOrReplaceChild("lower_ring_5_r1", CubeListBuilder.create().texOffs(97, 108).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(8.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition lower_ring_4_r1 = vortex_lower.addOrReplaceChild("lower_ring_4_r1", CubeListBuilder.create().texOffs(78, 108).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(5.8831F, 0.0F, 5.8831F, 0.0F, -2.3562F, 0.0F));

		PartDefinition lower_ring_3_r1 = vortex_lower.addOrReplaceChild("lower_ring_3_r1", CubeListBuilder.create().texOffs(59, 108).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0.0F, 0.0F, 8.2F, 0.0F, 3.1416F, 0.0F));

		PartDefinition lower_ring_2_r1 = vortex_lower.addOrReplaceChild("lower_ring_2_r1", CubeListBuilder.create().texOffs(40, 108).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(-5.8831F, 0.0F, 5.8831F, 0.0F, 2.3562F, 0.0F));

		PartDefinition lower_ring_1_r1 = vortex_lower.addOrReplaceChild("lower_ring_1_r1", CubeListBuilder.create().texOffs(21, 108).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(-8.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition vortex_mid = partdefinition.addOrReplaceChild("vortex_mid", CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, 0.0F));

		PartDefinition core_eye_mid_glow_r1 = vortex_mid.addOrReplaceChild("core_eye_mid_glow_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -6.0F, -2.5F, 5.0F, 12.0F, 5.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

		PartDefinition mid_ribbon_glow_5_r1 = vortex_mid.addOrReplaceChild("mid_ribbon_glow_5_r1", CubeListBuilder.create().texOffs(81, 0).addBox(-1.5F, -5.5F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-7.6412F, -1.0F, -10.5172F, -0.4189F, 0.0698F, -0.2793F));

		PartDefinition mid_ribbon_glow_4_r1 = vortex_mid.addOrReplaceChild("mid_ribbon_glow_4_r1", CubeListBuilder.create().texOffs(66, 0).addBox(-1.5F, -5.5F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(7.6412F, -1.0F, -10.5172F, -0.4189F, -1.1868F, -0.2793F));

		PartDefinition mid_ribbon_glow_3_r1 = vortex_mid.addOrReplaceChild("mid_ribbon_glow_3_r1", CubeListBuilder.create().texOffs(51, 0).addBox(-1.5F, -5.5F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(12.3637F, -1.0F, 4.0172F, -0.4189F, -2.4435F, -0.2793F));

		PartDefinition mid_ribbon_glow_2_r1 = vortex_mid.addOrReplaceChild("mid_ribbon_glow_2_r1", CubeListBuilder.create().texOffs(36, 0).addBox(-1.5F, -5.5F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, -1.0F, 13.0F, -0.4189F, 2.5831F, -0.2793F));

		PartDefinition mid_ribbon_glow_1_r1 = vortex_mid.addOrReplaceChild("mid_ribbon_glow_1_r1", CubeListBuilder.create().texOffs(21, 0).addBox(-1.5F, -5.5F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-12.3637F, -1.0F, 4.0172F, -0.4189F, 1.3265F, -0.2793F));

		PartDefinition mid_ring_10_r1 = vortex_mid.addOrReplaceChild("mid_ring_10_r1", CubeListBuilder.create().texOffs(0, 108).addBox(-3.5F, -2.0F, -1.5F, 7.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.8053F, 0.0F, -7.124F, 0.0F, 0.9425F, 0.0F));

		PartDefinition mid_ring_9_r1 = vortex_mid.addOrReplaceChild("mid_ring_9_r1", CubeListBuilder.create().texOffs(105, 100).addBox(-3.5F, -2.0F, -1.5F, 7.0F, 4.0F, 3.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-3.7082F, 0.0F, -11.4127F, 0.0F, 0.3142F, 0.0F));

		PartDefinition mid_ring_8_r1 = vortex_mid.addOrReplaceChild("mid_ring_8_r1", CubeListBuilder.create().texOffs(84, 100).addBox(-3.5F, -2.0F, -1.5F, 7.0F, 4.0F, 3.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(3.7453F, 0.0F, -11.5268F, 0.0F, -0.3142F, 0.0F));

		PartDefinition mid_ring_7_r1 = vortex_mid.addOrReplaceChild("mid_ring_7_r1", CubeListBuilder.create().texOffs(63, 100).addBox(-3.5F, -2.0F, -1.5F, 7.0F, 4.0F, 3.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(9.7082F, 0.0F, -7.0534F, 0.0F, -0.9425F, 0.0F));

		PartDefinition mid_ring_6_r1 = vortex_mid.addOrReplaceChild("mid_ring_6_r1", CubeListBuilder.create().texOffs(42, 100).addBox(-3.5F, -2.0F, -1.5F, 7.0F, 4.0F, 3.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(12.12F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition mid_ring_5_r1 = vortex_mid.addOrReplaceChild("mid_ring_5_r1", CubeListBuilder.create().texOffs(21, 100).addBox(-3.5F, -2.0F, -1.5F, 7.0F, 4.0F, 3.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(9.7082F, 0.0F, 7.0534F, 0.0F, -2.1991F, 0.0F));

		PartDefinition mid_ring_4_r1 = vortex_mid.addOrReplaceChild("mid_ring_4_r1", CubeListBuilder.create().texOffs(0, 100).addBox(-3.5F, -2.0F, -1.5F, 7.0F, 4.0F, 3.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(3.7453F, 0.0F, 11.5268F, 0.0F, -2.8274F, 0.0F));

		PartDefinition mid_ring_3_r1 = vortex_mid.addOrReplaceChild("mid_ring_3_r1", CubeListBuilder.create().texOffs(96, 91).addBox(-3.5F, -2.0F, -1.5F, 7.0F, 4.0F, 3.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(-3.7082F, 0.0F, 11.4127F, 0.0F, 2.8274F, 0.0F));

		PartDefinition mid_ring_2_r1 = vortex_mid.addOrReplaceChild("mid_ring_2_r1", CubeListBuilder.create().texOffs(75, 91).addBox(-3.5F, -2.0F, -1.5F, 7.0F, 4.0F, 3.0F, new CubeDeformation(0.4F)), PartPose.offsetAndRotation(-9.8053F, 0.0F, 7.124F, 0.0F, 2.1991F, 0.0F));

		PartDefinition mid_ring_1_r1 = vortex_mid.addOrReplaceChild("mid_ring_1_r1", CubeListBuilder.create().texOffs(54, 91).addBox(-3.5F, -2.0F, -1.5F, 7.0F, 4.0F, 3.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-12.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition vortex_crown = partdefinition.addOrReplaceChild("vortex_crown", CubeListBuilder.create().texOffs(81, 82).addBox(-4.5F, -2.0F, -19.12F, 9.0F, 4.0F, 4.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, -16.0F, 0.0F));

		PartDefinition core_eye_crown_glow_r1 = vortex_crown.addOrReplaceChild("core_eye_crown_glow_r1", CubeListBuilder.create().texOffs(43, 18).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

		PartDefinition crown_crest_glow_6_r1 = vortex_crown.addOrReplaceChild("crown_crest_glow_6_r1", CubeListBuilder.create().texOffs(0, 61).addBox(-1.0F, -4.0F, -1.5F, 2.0F, 8.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-6.75F, 3.0F, -11.6913F, -0.384F, 0.9599F, 0.0F));

		PartDefinition crown_crest_glow_5_r1 = vortex_crown.addOrReplaceChild("crown_crest_glow_5_r1", CubeListBuilder.create().texOffs(110, 47).addBox(-1.0F, -4.0F, -1.5F, 2.0F, 8.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(6.75F, 3.0F, -11.6913F, -0.384F, -0.0873F, 0.0F));

		PartDefinition crown_crest_glow_4_r1 = vortex_crown.addOrReplaceChild("crown_crest_glow_4_r1", CubeListBuilder.create().texOffs(99, 47).addBox(-1.0F, -4.0F, -1.5F, 2.0F, 8.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(13.5F, 3.0F, 0.0F, -0.384F, -1.1345F, 0.0F));

		PartDefinition crown_crest_glow_3_r1 = vortex_crown.addOrReplaceChild("crown_crest_glow_3_r1", CubeListBuilder.create().texOffs(88, 47).addBox(-1.0F, -4.0F, -1.5F, 2.0F, 8.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(6.75F, 3.0F, 11.6913F, -0.384F, -2.1817F, 0.0F));

		PartDefinition crown_crest_glow_2_r1 = vortex_crown.addOrReplaceChild("crown_crest_glow_2_r1", CubeListBuilder.create().texOffs(77, 47).addBox(-1.0F, -4.0F, -1.5F, 2.0F, 8.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-6.75F, 3.0F, 11.6913F, -0.384F, 3.0543F, 0.0F));

		PartDefinition crown_crest_glow_1_r1 = vortex_crown.addOrReplaceChild("crown_crest_glow_1_r1", CubeListBuilder.create().texOffs(66, 47).addBox(-1.0F, -4.0F, -1.5F, 2.0F, 8.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-13.5F, 3.0F, 0.0F, -0.384F, 2.0071F, 0.0F));

		PartDefinition crown_lobe_6_r1 = vortex_crown.addOrReplaceChild("crown_lobe_6_r1", CubeListBuilder.create().texOffs(33, 47).addBox(-3.5F, -2.0F, -4.5F, 7.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-16.8875F, -1.0F, -9.75F, 0.2618F, 0.5585F, 0.2094F));

		PartDefinition crown_lobe_5_r1 = vortex_crown.addOrReplaceChild("crown_lobe_5_r1", CubeListBuilder.create().texOffs(0, 47).addBox(-3.5F, -2.0F, -4.5F, 7.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, -19.5F, 0.2618F, -0.4887F, 0.2094F));

		PartDefinition crown_lobe_4_r1 = vortex_crown.addOrReplaceChild("crown_lobe_4_r1", CubeListBuilder.create().texOffs(66, 33).addBox(-3.5F, -2.0F, -4.5F, 7.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(16.8875F, -1.0F, -9.75F, 0.2618F, -1.5359F, 0.2094F));

		PartDefinition crown_lobe_3_r1 = vortex_crown.addOrReplaceChild("crown_lobe_3_r1", CubeListBuilder.create().texOffs(33, 33).addBox(-3.5F, -2.0F, -4.5F, 7.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(16.8875F, -1.0F, 9.75F, 0.2618F, -2.5831F, 0.2094F));

		PartDefinition crown_lobe_2_r1 = vortex_crown.addOrReplaceChild("crown_lobe_2_r1", CubeListBuilder.create().texOffs(0, 33).addBox(-3.5F, -2.0F, -4.5F, 7.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, 19.5F, 0.2618F, 2.6529F, 0.2094F));

		PartDefinition crown_lobe_1_r1 = vortex_crown.addOrReplaceChild("crown_lobe_1_r1", CubeListBuilder.create().texOffs(68, 18).addBox(-3.5F, -2.0F, -4.5F, 7.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-16.8875F, -1.0F, 9.75F, 0.2618F, 1.6057F, 0.2094F));

		PartDefinition crown_ring_12_r1 = vortex_crown.addOrReplaceChild("crown_ring_12_r1", CubeListBuilder.create().texOffs(27, 91).addBox(-4.5F, -2.0F, -2.0F, 9.0F, 4.0F, 4.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-14.8264F, 0.0F, -8.56F, 0.0F, 1.0472F, 0.0F));

		PartDefinition crown_ring_11_r1 = vortex_crown.addOrReplaceChild("crown_ring_11_r1", CubeListBuilder.create().texOffs(0, 91).addBox(-4.5F, -2.0F, -2.0F, 9.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.5F, 0.0F, -14.7224F, 0.0F, 0.5236F, 0.0F));

		PartDefinition crown_ring_9_r1 = vortex_crown.addOrReplaceChild("crown_ring_9_r1", CubeListBuilder.create().texOffs(54, 82).addBox(-4.5F, -2.0F, -2.0F, 9.0F, 4.0F, 4.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(8.5F, 0.0F, -14.7224F, 0.0F, -0.5236F, 0.0F));

		PartDefinition crown_ring_8_r1 = vortex_crown.addOrReplaceChild("crown_ring_8_r1", CubeListBuilder.create().texOffs(27, 82).addBox(-4.5F, -2.0F, -2.0F, 9.0F, 4.0F, 4.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(14.8264F, 0.0F, -8.56F, 0.0F, -1.0472F, 0.0F));

		PartDefinition crown_ring_7_r1 = vortex_crown.addOrReplaceChild("crown_ring_7_r1", CubeListBuilder.create().texOffs(0, 82).addBox(-4.5F, -2.0F, -2.0F, 9.0F, 4.0F, 4.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(17.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition crown_ring_6_r1 = vortex_crown.addOrReplaceChild("crown_ring_6_r1", CubeListBuilder.create().texOffs(81, 73).addBox(-4.5F, -2.0F, -2.0F, 9.0F, 4.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(14.8264F, 0.0F, 8.56F, 0.0F, -2.0944F, 0.0F));

		PartDefinition crown_ring_5_r1 = vortex_crown.addOrReplaceChild("crown_ring_5_r1", CubeListBuilder.create().texOffs(54, 73).addBox(-4.5F, -2.0F, -2.0F, 9.0F, 4.0F, 4.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(8.5F, 0.0F, 14.7224F, 0.0F, -2.618F, 0.0F));

		PartDefinition crown_ring_4_r1 = vortex_crown.addOrReplaceChild("crown_ring_4_r1", CubeListBuilder.create().texOffs(27, 73).addBox(-4.5F, -2.0F, -2.0F, 9.0F, 4.0F, 4.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(0.0F, 0.0F, 17.12F, 0.0F, 3.1416F, 0.0F));

		PartDefinition crown_ring_3_r1 = vortex_crown.addOrReplaceChild("crown_ring_3_r1", CubeListBuilder.create().texOffs(0, 73).addBox(-4.5F, -2.0F, -2.0F, 9.0F, 4.0F, 4.0F, new CubeDeformation(0.4F)), PartPose.offsetAndRotation(-8.5F, 0.0F, 14.7224F, 0.0F, 2.618F, 0.0F));

		PartDefinition crown_ring_2_r1 = vortex_crown.addOrReplaceChild("crown_ring_2_r1", CubeListBuilder.create().texOffs(95, 61).addBox(-4.5F, -2.0F, -2.0F, 9.0F, 4.0F, 4.0F, new CubeDeformation(0.45F)), PartPose.offsetAndRotation(-14.8264F, 0.0F, 8.56F, 0.0F, 2.0944F, 0.0F));

		PartDefinition crown_ring_1_r1 = vortex_crown.addOrReplaceChild("crown_ring_1_r1", CubeListBuilder.create().texOffs(68, 61).addBox(-4.5F, -2.0F, -2.0F, 9.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-17.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 256);
	}

	@Override
	public void setupAnim(TornadoEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.vortex_base.yRot = ageInTicks * 0.22F;
		this.vortex_lower.yRot = -ageInTicks * 0.16F;
		this.vortex_mid.yRot = ageInTicks * 0.11F;
		this.vortex_crown.yRot = -ageInTicks * 0.06F;

		this.vortex_mid.y = -2.0F + Mth.sin(ageInTicks * 0.12F) * 0.6F;
		this.vortex_crown.y = -16.0F + Mth.cos(ageInTicks * 0.10F) * 0.8F;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
		int rgb = color & 0x00FFFFFF;
		int alpha = (color >>> 24) & 0xFF;

		int baseColor = rgb | ((int) (alpha * 0.88F) << 24);
		vortex_base.render(poseStack, vertexConsumer, packedLight, packedOverlay, baseColor);
		int lowerColor = rgb | ((int) (alpha * 0.84F) << 24);
		vortex_lower.render(poseStack, vertexConsumer, packedLight, packedOverlay, lowerColor);
		int midColor = rgb | ((int) (alpha * 0.78F) << 24);
		vortex_mid.render(poseStack, vertexConsumer, packedLight, packedOverlay, midColor);
		int crownColor = rgb | ((int) (alpha * 0.74F) << 24);
		vortex_crown.render(poseStack, vertexConsumer, packedLight, packedOverlay, crownColor);
	}
}