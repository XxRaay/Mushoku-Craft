package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.AirStrikeEntity;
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

public class AirStrikeModel extends EntityModel<AirStrikeEntity> {
	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "air_strike"), "main");
	private final ModelPart gale_core;
	private final ModelPart crescent_wings;
	private final ModelPart vortex_ring_inner;
	private final ModelPart vortex_ring_outer;

	public AirStrikeModel(ModelPart root) {
		this.gale_core = root.getChild("gale_core");
		this.crescent_wings = root.getChild("crescent_wings");
		this.vortex_ring_inner = root.getChild("vortex_ring_inner");
		this.vortex_ring_outer = root.getChild("vortex_ring_outer");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition gale_core = partdefinition.addOrReplaceChild("gale_core", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition core_wake_tail_r1 = gale_core.addOrReplaceChild("core_wake_tail_r1", CubeListBuilder.create().texOffs(20, 9).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.1F))
		.texOffs(17, 21).addBox(-0.5F, -0.5F, -13.4F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.15F))
		.texOffs(9, 9).addBox(-0.5F, -0.5F, -11.6F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.05F))
		.texOffs(0, 0).addBox(-1.0F, -1.0F, -8.3F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 3.8F, 0.0F, 0.0F, 0.7854F));

		PartDefinition core_heart_glow_r1 = gale_core.addOrReplaceChild("core_heart_glow_r1", CubeListBuilder.create().texOffs(17, 0).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.7854F, -0.7854F, 0.0F));

		PartDefinition crescent_wings = partdefinition.addOrReplaceChild("crescent_wings", CubeListBuilder.create().texOffs(22, 15).addBox(-2.5F, -0.5F, -4.1F, 5.0F, 1.0F, 3.0F, new CubeDeformation(-0.1F))
		.texOffs(31, 9).addBox(-2.5F, -1.0F, -2.3F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition wake_ribbon_right_r1 = crescent_wings.addOrReplaceChild("wake_ribbon_right_r1", CubeListBuilder.create().texOffs(11, 15).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(-2.6F, 0.0F, 2.8F, 0.0F, 0.3142F, 0.0F));

		PartDefinition wake_ribbon_left_r1 = crescent_wings.addOrReplaceChild("wake_ribbon_left_r1", CubeListBuilder.create().texOffs(0, 15).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(2.6F, 0.0F, 2.8F, 0.0F, -0.3142F, 0.0F));

		PartDefinition fin_ventral_r1 = crescent_wings.addOrReplaceChild("fin_ventral_r1", CubeListBuilder.create().texOffs(55, 9).addBox(-0.5F, -1.5F, -1.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, 1.6F, 0.5F, 0.384F, 0.0F, 0.0F));

		PartDefinition fin_dorsal_r1 = crescent_wings.addOrReplaceChild("fin_dorsal_r1", CubeListBuilder.create().texOffs(48, 9).addBox(-0.5F, -1.5F, -1.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, -1.6F, 0.5F, -0.384F, 0.0F, 0.0F));

		PartDefinition wing_tip_right_glow_r1 = crescent_wings.addOrReplaceChild("wing_tip_right_glow_r1", CubeListBuilder.create().texOffs(33, 39).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.18F)), PartPose.offsetAndRotation(-8.6F, 0.0F, 4.2F, 0.0F, 1.1868F, 0.1745F));

		PartDefinition wing_tip_left_glow_r1 = crescent_wings.addOrReplaceChild("wing_tip_left_glow_r1", CubeListBuilder.create().texOffs(22, 39).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.18F)), PartPose.offsetAndRotation(8.6F, 0.0F, 4.2F, 0.0F, -1.1868F, -0.1745F));

		PartDefinition wing_outer_right_r1 = crescent_wings.addOrReplaceChild("wing_outer_right_r1", CubeListBuilder.create().texOffs(15, 26).addBox(-2.5F, -0.5F, -1.0F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-7.2F, 0.0F, 1.2F, 0.0F, 0.9076F, 0.1047F));

		PartDefinition wing_outer_left_r1 = crescent_wings.addOrReplaceChild("wing_outer_left_r1", CubeListBuilder.create().texOffs(0, 26).addBox(-2.5F, -0.5F, -1.0F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.2F, 0.0F, 1.2F, 0.0F, -0.9076F, -0.1047F));

		PartDefinition wing_edge_right_glow_r1 = crescent_wings.addOrReplaceChild("wing_edge_right_glow_r1", CubeListBuilder.create().texOffs(39, 21).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(-4.2F, 0.0F, -2.9F, 0.0F, 0.4887F, 0.0F));

		PartDefinition wing_edge_left_glow_r1 = crescent_wings.addOrReplaceChild("wing_edge_left_glow_r1", CubeListBuilder.create().texOffs(24, 21).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(4.2F, 0.0F, -2.9F, 0.0F, -0.4887F, 0.0F));

		PartDefinition wing_mid_right_r1 = crescent_wings.addOrReplaceChild("wing_mid_right_r1", CubeListBuilder.create().texOffs(0, 21).addBox(-2.5F, -0.5F, -1.5F, 5.0F, 1.0F, 3.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-3.8F, 0.0F, -1.2F, 0.0F, 0.4887F, 0.0F));

		PartDefinition wing_mid_left_r1 = crescent_wings.addOrReplaceChild("wing_mid_left_r1", CubeListBuilder.create().texOffs(39, 15).addBox(-2.5F, -0.5F, -1.5F, 5.0F, 1.0F, 3.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(3.8F, 0.0F, -1.2F, 0.0F, -0.4887F, 0.0F));

		PartDefinition vortex_ring_inner = partdefinition.addOrReplaceChild("vortex_ring_inner", CubeListBuilder.create().texOffs(33, 30).addBox(-2.0F, -0.5F, -5.1F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3491F, 0.0F, 0.2618F));

		PartDefinition inner_gale_arc_8_r1 = vortex_ring_inner.addOrReplaceChild("inner_gale_arc_8_r1", CubeListBuilder.create().texOffs(44, 30).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.3234F, 0.0F, -3.3234F, 0.0F, 0.7854F, 0.0F));

		PartDefinition inner_gale_arc_6_r1 = vortex_ring_inner.addOrReplaceChild("inner_gale_arc_6_r1", CubeListBuilder.create().texOffs(22, 30).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(3.3234F, 0.0F, -3.3234F, 0.0F, -0.7854F, 0.0F));

		PartDefinition inner_gale_arc_5_r1 = vortex_ring_inner.addOrReplaceChild("inner_gale_arc_5_r1", CubeListBuilder.create().texOffs(11, 30).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(4.6F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition inner_gale_arc_4_r1 = vortex_ring_inner.addOrReplaceChild("inner_gale_arc_4_r1", CubeListBuilder.create().texOffs(0, 30).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(3.3234F, 0.0F, 3.3234F, 0.0F, -2.3562F, 0.0F));

		PartDefinition inner_gale_arc_3_r1 = vortex_ring_inner.addOrReplaceChild("inner_gale_arc_3_r1", CubeListBuilder.create().texOffs(52, 26).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0.0F, 0.0F, 4.6F, 0.0F, 3.1416F, 0.0F));

		PartDefinition inner_gale_arc_2_r1 = vortex_ring_inner.addOrReplaceChild("inner_gale_arc_2_r1", CubeListBuilder.create().texOffs(41, 26).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(-3.3234F, 0.0F, 3.3234F, 0.0F, 2.3562F, 0.0F));

		PartDefinition inner_gale_arc_1_r1 = vortex_ring_inner.addOrReplaceChild("inner_gale_arc_1_r1", CubeListBuilder.create().texOffs(30, 26).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(-4.6F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition vortex_ring_outer = partdefinition.addOrReplaceChild("vortex_ring_outer", CubeListBuilder.create().texOffs(44, 36).addBox(-2.0F, -0.5F, -7.6F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.384F, 0.0F, -0.3142F));

		PartDefinition ring_crest_glow_4_r1 = vortex_ring_outer.addOrReplaceChild("ring_crest_glow_4_r1", CubeListBuilder.create().texOffs(0, 9).addBox(-0.5F, -1.0F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(-5.3033F, 0.0F, -5.3033F, 0.0F, 0.1745F, 0.3142F));

		PartDefinition ring_crest_glow_3_r1 = vortex_ring_outer.addOrReplaceChild("ring_crest_glow_3_r1", CubeListBuilder.create().texOffs(48, 0).addBox(-0.5F, -1.0F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(5.3033F, 0.0F, -5.3033F, 0.0F, -1.3963F, 0.3142F));

		PartDefinition ring_crest_glow_2_r1 = vortex_ring_outer.addOrReplaceChild("ring_crest_glow_2_r1", CubeListBuilder.create().texOffs(39, 0).addBox(-0.5F, -1.0F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(5.3033F, 0.0F, 5.3033F, 0.0F, -2.9671F, 0.3142F));

		PartDefinition ring_crest_glow_1_r1 = vortex_ring_outer.addOrReplaceChild("ring_crest_glow_1_r1", CubeListBuilder.create().texOffs(30, 0).addBox(-0.5F, -1.0F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(-5.3033F, 0.0F, 5.3033F, 0.0F, 1.7453F, 0.3142F));

		PartDefinition outer_gale_arc_12_r1 = vortex_ring_outer.addOrReplaceChild("outer_gale_arc_12_r1", CubeListBuilder.create().texOffs(11, 39).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.1488F, 0.0F, -3.55F, 0.0F, 1.0472F, 0.0F));

		PartDefinition outer_gale_arc_11_r1 = vortex_ring_outer.addOrReplaceChild("outer_gale_arc_11_r1", CubeListBuilder.create().texOffs(0, 39).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-3.5F, 0.0F, -6.0622F, 0.0F, 0.5236F, 0.0F));

		PartDefinition outer_gale_arc_9_r1 = vortex_ring_outer.addOrReplaceChild("outer_gale_arc_9_r1", CubeListBuilder.create().texOffs(33, 36).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(3.5F, 0.0F, -6.0622F, 0.0F, -0.5236F, 0.0F));

		PartDefinition outer_gale_arc_8_r1 = vortex_ring_outer.addOrReplaceChild("outer_gale_arc_8_r1", CubeListBuilder.create().texOffs(22, 36).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(6.1488F, 0.0F, -3.55F, 0.0F, -1.0472F, 0.0F));

		PartDefinition outer_gale_arc_7_r1 = vortex_ring_outer.addOrReplaceChild("outer_gale_arc_7_r1", CubeListBuilder.create().texOffs(11, 36).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition outer_gale_arc_6_r1 = vortex_ring_outer.addOrReplaceChild("outer_gale_arc_6_r1", CubeListBuilder.create().texOffs(0, 36).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(6.1488F, 0.0F, 3.55F, 0.0F, -2.0944F, 0.0F));

		PartDefinition outer_gale_arc_5_r1 = vortex_ring_outer.addOrReplaceChild("outer_gale_arc_5_r1", CubeListBuilder.create().texOffs(46, 33).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5F, 0.0F, 6.0622F, 0.0F, -2.618F, 0.0F));

		PartDefinition outer_gale_arc_4_r1 = vortex_ring_outer.addOrReplaceChild("outer_gale_arc_4_r1", CubeListBuilder.create().texOffs(35, 33).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 7.1F, 0.0F, 3.1416F, 0.0F));

		PartDefinition outer_gale_arc_3_r1 = vortex_ring_outer.addOrReplaceChild("outer_gale_arc_3_r1", CubeListBuilder.create().texOffs(24, 33).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(-3.5F, 0.0F, 6.0622F, 0.0F, 2.618F, 0.0F));

		PartDefinition outer_gale_arc_2_r1 = vortex_ring_outer.addOrReplaceChild("outer_gale_arc_2_r1", CubeListBuilder.create().texOffs(11, 33).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(-6.1488F, 0.0F, 3.55F, 0.0F, 2.0944F, 0.0F));

		PartDefinition outer_gale_arc_1_r1 = vortex_ring_outer.addOrReplaceChild("outer_gale_arc_1_r1", CubeListBuilder.create().texOffs(0, 33).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(AirStrikeEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		float speedMult = entity.isCharging() ? 0.55F : 1.0F;
		this.gale_core.zRot = ageInTicks * 0.24F * speedMult;
		this.crescent_wings.zRot = Mth.sin(ageInTicks * 0.25F) * 0.08F;
		this.vortex_ring_inner.yRot = ageInTicks * 0.28F * speedMult;
		this.vortex_ring_outer.yRot = -ageInTicks * 0.20F * speedMult;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
		int rgb = color & 0x00FFFFFF;
		int alpha = (color >>> 24) & 0xFF;

		gale_core.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
		int wingColor = rgb | ((int) (alpha * 0.86F) << 24);
		crescent_wings.render(poseStack, vertexConsumer, packedLight, packedOverlay, wingColor);
		int ringColor = rgb | ((int) (alpha * 0.78F) << 24);
		vortex_ring_inner.render(poseStack, vertexConsumer, packedLight, packedOverlay, ringColor);
		vortex_ring_outer.render(poseStack, vertexConsumer, packedLight, packedOverlay, ringColor);
	}
}