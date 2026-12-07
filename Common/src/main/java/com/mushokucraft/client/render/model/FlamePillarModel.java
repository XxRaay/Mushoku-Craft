package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.FlamePillarEntity;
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

public class FlamePillarModel extends EntityModel<FlamePillarEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "flame_pillar"), "main");

    private final ModelPart baseEruption;
    private final ModelPart coreSpire;
    private final ModelPart lowerVortex;
    private final ModelPart lowerVortexSpin;
    private final ModelPart midVortex;
    private final ModelPart midVortexSpin;
    private final ModelPart crownFlare;

    public FlamePillarModel(ModelPart root) {
        this.baseEruption = root.getChild("base_eruption");
        this.coreSpire = root.getChild("core_spire");
        this.lowerVortex = root.getChild("lower_vortex");
        this.lowerVortexSpin = this.lowerVortex.getChild("lower_vortex_spin");
        this.midVortex = root.getChild("mid_vortex");
        this.midVortexSpin = this.midVortex.getChild("mid_vortex_spin");
        this.crownFlare = root.getChild("crown_flare");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition baseEruption = partdefinition.addOrReplaceChild("base_eruption", CubeListBuilder.create()
                        .texOffs(53, 147).addBox(-7.0F, -8.0F, -7.0F, 14.0F, 8.0F, 14.0F, new CubeDeformation(0.05F))
                        .texOffs(0, 194).addBox(-6.0F, -6.0F, -17.0F, 12.0F, 6.0F, 4.0F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        baseEruption.addOrReplaceChild("base_spur_8_r1", CubeListBuilder.create().texOffs(34, 147).addBox(-2.0F, -20.0F, -2.0F, 4.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-15.706F, 0.0F, -6.5056F, -0.4887F, 1.1781F, 0.0F));
        baseEruption.addOrReplaceChild("base_spur_7_r1", CubeListBuilder.create().texOffs(17, 147).addBox(-2.0F, -20.0F, -2.0F, 4.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.5056F, 0.0F, -15.706F, -0.4887F, 0.3927F, 0.0F));
        baseEruption.addOrReplaceChild("base_spur_6_r1", CubeListBuilder.create().texOffs(0, 147).addBox(-2.0F, -20.0F, -2.0F, 4.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.5056F, 0.0F, -15.706F, -0.4887F, -0.3927F, 0.0F));
        baseEruption.addOrReplaceChild("base_spur_5_r1", CubeListBuilder.create().texOffs(96, 120).addBox(-2.0F, -20.0F, -2.0F, 4.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(15.706F, 0.0F, -6.5056F, -0.4887F, -1.1781F, 0.0F));
        baseEruption.addOrReplaceChild("base_spur_4_r1", CubeListBuilder.create().texOffs(26, 120).addBox(-2.0F, -20.0F, -2.0F, 4.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(15.706F, 0.0F, 6.5056F, -0.4887F, -1.9635F, 0.0F));
        baseEruption.addOrReplaceChild("base_spur_3_r1", CubeListBuilder.create().texOffs(79, 120).addBox(-2.0F, -20.0F, -2.0F, 4.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.5056F, 0.0F, 15.706F, -0.4887F, -2.7489F, 0.0F));
        baseEruption.addOrReplaceChild("base_spur_2_r1", CubeListBuilder.create().texOffs(62, 120).addBox(-2.0F, -20.0F, -2.0F, 4.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.5056F, 0.0F, 15.706F, -0.4887F, 2.7489F, 0.0F));
        baseEruption.addOrReplaceChild("base_spur_1_r1", CubeListBuilder.create().texOffs(45, 120).addBox(-2.0F, -20.0F, -2.0F, 4.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-15.706F, 0.0F, 6.5056F, -0.4887F, 1.9635F, 0.0F));
        baseEruption.addOrReplaceChild("base_ring_8_r1", CubeListBuilder.create().texOffs(33, 194).addBox(-6.0F, -3.0F, -2.0F, 12.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.6773F, -3.0F, -10.6773F, 0.0F, 0.7854F, 0.0F));
        baseEruption.addOrReplaceChild("base_ring_6_r1", CubeListBuilder.create().texOffs(66, 183).addBox(-6.0F, -3.0F, -2.0F, 12.0F, 6.0F, 4.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(10.6773F, -3.0F, -10.6773F, 0.0F, -0.7854F, 0.0F));
        baseEruption.addOrReplaceChild("base_ring_5_r1", CubeListBuilder.create().texOffs(33, 183).addBox(-6.0F, -3.0F, -2.0F, 12.0F, 6.0F, 4.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(15.0F, -3.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        baseEruption.addOrReplaceChild("base_ring_4_r1", CubeListBuilder.create().texOffs(0, 183).addBox(-6.0F, -3.0F, -2.0F, 12.0F, 6.0F, 4.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(10.6773F, -3.0F, 10.6773F, 0.0F, -2.3562F, 0.0F));
        baseEruption.addOrReplaceChild("base_ring_3_r1", CubeListBuilder.create().texOffs(66, 172).addBox(-6.0F, -3.0F, -2.0F, 12.0F, 6.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0.0F, -3.0F, 15.0F, 0.0F, 3.1416F, 0.0F));
        baseEruption.addOrReplaceChild("base_ring_2_r1", CubeListBuilder.create().texOffs(33, 172).addBox(-6.0F, -3.0F, -2.0F, 12.0F, 6.0F, 4.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(-10.6773F, -3.0F, 10.6773F, 0.0F, 2.3562F, 0.0F));
        baseEruption.addOrReplaceChild("base_ring_1_r1", CubeListBuilder.create().texOffs(0, 172).addBox(-6.0F, -3.0F, -2.0F, 12.0F, 6.0F, 4.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(-15.0F, -3.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        PartDefinition coreSpire = partdefinition.addOrReplaceChild("core_spire", CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-3.0F, -48.0F, -3.0F, 6.0F, 48.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(13, 83).addBox(-2.0F, -116.0F, -2.0F, 4.0F, 28.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0).addBox(-1.0F, -86.0F, -4.2F, 2.0F, 80.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(9, 0).addBox(-1.0F, -86.0F, 2.2F, 2.0F, 80.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(18, 0).addBox(2.2F, -86.0F, -1.0F, 2.0F, 80.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(27, 0).addBox(-4.2F, -86.0F, -1.0F, 2.0F, 80.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        coreSpire.addOrReplaceChild("core_tip_glow_r1", CubeListBuilder.create()
                        .texOffs(110, 147).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(61, 0).addBox(-2.5F, 30.0F, -2.5F, 5.0F, 44.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -120.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        PartDefinition lowerVortex = partdefinition.addOrReplaceChild("lower_vortex", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, -0.1222F, 0.0F, -0.0873F));

        PartDefinition lowerVortexSpin = lowerVortex.addOrReplaceChild("lower_vortex_spin", CubeListBuilder.create()
                        .texOffs(0, 214).addBox(-5.5F, -2.5F, -15.5F, 11.0F, 5.0F, 3.0F, new CubeDeformation(0.05F)),
                PartPose.ZERO);

        lowerVortexSpin.addOrReplaceChild("lower_blade_4_r1", CubeListBuilder.create().texOffs(0, 83).addBox(-2.0F, -17.0F, -1.0F, 4.0F, 34.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.0F, -11.0F, -0.3142F, -0.4363F, 0.0F));
        lowerVortexSpin.addOrReplaceChild("lower_blade_3_r1", CubeListBuilder.create().texOffs(108, 0).addBox(-2.0F, -17.0F, -1.0F, 4.0F, 34.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(11.0F, -2.0F, 0.0F, -0.3142F, -2.0071F, 0.0F));
        lowerVortexSpin.addOrReplaceChild("lower_blade_2_r1", CubeListBuilder.create().texOffs(95, 0).addBox(-2.0F, -17.0F, -1.0F, 4.0F, 34.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.0F, 11.0F, -0.3142F, 2.7053F, 0.0F));
        lowerVortexSpin.addOrReplaceChild("lower_blade_1_r1", CubeListBuilder.create().texOffs(82, 0).addBox(-2.0F, -17.0F, -1.0F, 4.0F, 34.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-11.0F, -2.0F, 0.0F, -0.3142F, 1.1345F, 0.0F));
        lowerVortexSpin.addOrReplaceChild("lower_ring_8_r1", CubeListBuilder.create().texOffs(29, 214).addBox(-5.5F, -2.5F, -1.5F, 11.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.9702F, 0.0F, -9.9702F, 0.0F, 0.7854F, 0.0F));
        lowerVortexSpin.addOrReplaceChild("lower_ring_6_r1", CubeListBuilder.create().texOffs(87, 205).addBox(-5.5F, -2.5F, -1.5F, 11.0F, 5.0F, 3.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(9.9702F, 0.0F, -9.9702F, 0.0F, -0.7854F, 0.0F));
        lowerVortexSpin.addOrReplaceChild("lower_ring_5_r1", CubeListBuilder.create().texOffs(58, 205).addBox(-5.5F, -2.5F, -1.5F, 11.0F, 5.0F, 3.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(14.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        lowerVortexSpin.addOrReplaceChild("lower_ring_4_r1", CubeListBuilder.create().texOffs(29, 205).addBox(-5.5F, -2.5F, -1.5F, 11.0F, 5.0F, 3.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(9.9702F, 0.0F, 9.9702F, 0.0F, -2.3562F, 0.0F));
        lowerVortexSpin.addOrReplaceChild("lower_ring_3_r1", CubeListBuilder.create().texOffs(0, 205).addBox(-5.5F, -2.5F, -1.5F, 11.0F, 5.0F, 3.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0.0F, 0.0F, 14.0F, 0.0F, 3.1416F, 0.0F));
        lowerVortexSpin.addOrReplaceChild("lower_ring_2_r1", CubeListBuilder.create().texOffs(95, 194).addBox(-5.5F, -2.5F, -1.5F, 11.0F, 5.0F, 3.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(-9.9702F, 0.0F, 9.9702F, 0.0F, 2.3562F, 0.0F));
        lowerVortexSpin.addOrReplaceChild("lower_ring_1_r1", CubeListBuilder.create().texOffs(66, 194).addBox(-5.5F, -2.5F, -1.5F, 11.0F, 5.0F, 3.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(-14.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        PartDefinition midVortex = partdefinition.addOrReplaceChild("mid_vortex", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -46.0F, 0.0F, 0.1396F, 0.0F, 0.1047F));

        PartDefinition midVortexSpin = midVortex.addOrReplaceChild("mid_vortex_spin", CubeListBuilder.create()
                        .texOffs(100, 223).addBox(-4.5F, -2.0F, -12.5F, 9.0F, 4.0F, 3.0F, new CubeDeformation(0.05F)),
                PartPose.ZERO);

        midVortexSpin.addOrReplaceChild("mid_blade_4_r1", CubeListBuilder.create().texOffs(63, 83).addBox(-1.5F, -15.0F, -1.0F, 3.0F, 30.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.364F, -2.0F, -6.364F, -0.2793F, 1.2741F, 0.0F));
        midVortexSpin.addOrReplaceChild("mid_blade_3_r1", CubeListBuilder.create().texOffs(52, 83).addBox(-1.5F, -15.0F, -1.0F, 3.0F, 30.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.364F, -2.0F, -6.364F, -0.2793F, -0.2967F, 0.0F));
        midVortexSpin.addOrReplaceChild("mid_blade_2_r1", CubeListBuilder.create().texOffs(41, 83).addBox(-1.5F, -15.0F, -1.0F, 3.0F, 30.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.364F, -2.0F, 6.364F, -0.2793F, -1.8675F, 0.0F));
        midVortexSpin.addOrReplaceChild("mid_blade_1_r1", CubeListBuilder.create().texOffs(30, 83).addBox(-1.5F, -15.0F, -1.0F, 3.0F, 30.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.364F, -2.0F, 6.364F, -0.2793F, 2.8449F, 0.0F));
        midVortexSpin.addOrReplaceChild("mid_ring_8_r1", CubeListBuilder.create().texOffs(0, 231).addBox(-4.5F, -2.0F, -1.5F, 9.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-7.8489F, 0.0F, -7.8489F, 0.0F, 0.7854F, 0.0F));
        midVortexSpin.addOrReplaceChild("mid_ring_6_r1", CubeListBuilder.create().texOffs(75, 223).addBox(-4.5F, -2.0F, -1.5F, 9.0F, 4.0F, 3.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(7.8489F, 0.0F, -7.8489F, 0.0F, -0.7854F, 0.0F));
        midVortexSpin.addOrReplaceChild("mid_ring_5_r1", CubeListBuilder.create().texOffs(50, 223).addBox(-4.5F, -2.0F, -1.5F, 9.0F, 4.0F, 3.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(11.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        midVortexSpin.addOrReplaceChild("mid_ring_4_r1", CubeListBuilder.create().texOffs(25, 223).addBox(-4.5F, -2.0F, -1.5F, 9.0F, 4.0F, 3.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(7.8489F, 0.0F, 7.8489F, 0.0F, -2.3562F, 0.0F));
        midVortexSpin.addOrReplaceChild("mid_ring_3_r1", CubeListBuilder.create().texOffs(0, 223).addBox(-4.5F, -2.0F, -1.5F, 9.0F, 4.0F, 3.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0.0F, 0.0F, 11.0F, 0.0F, 3.1416F, 0.0F));
        midVortexSpin.addOrReplaceChild("mid_ring_2_r1", CubeListBuilder.create().texOffs(83, 214).addBox(-4.5F, -2.0F, -1.5F, 9.0F, 4.0F, 3.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(-7.8489F, 0.0F, 7.8489F, 0.0F, 2.3562F, 0.0F));
        midVortexSpin.addOrReplaceChild("mid_ring_1_r1", CubeListBuilder.create().texOffs(58, 214).addBox(-4.5F, -2.0F, -1.5F, 9.0F, 4.0F, 3.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(-11.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        PartDefinition crownFlare = partdefinition.addOrReplaceChild("crown_flare", CubeListBuilder.create(), PartPose.offset(0.0F, -80.0F, 0.0F));

        crownFlare.addOrReplaceChild("crown_ember_glow_6_r1", CubeListBuilder.create().texOffs(70, 231).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.5263F, -16.0F, -5.5F, -0.2618F, 0.5236F, 0.0F));
        crownFlare.addOrReplaceChild("crown_ember_glow_5_r1", CubeListBuilder.create().texOffs(61, 231).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -16.0F, -11.0F, -0.2618F, -0.5236F, 0.0F));
        crownFlare.addOrReplaceChild("crown_ember_glow_4_r1", CubeListBuilder.create().texOffs(52, 231).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(9.5263F, -16.0F, -5.5F, -0.2618F, -1.5708F, 0.0F));
        crownFlare.addOrReplaceChild("crown_ember_glow_3_r1", CubeListBuilder.create().texOffs(43, 231).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(9.5263F, -16.0F, 5.5F, -0.2618F, -2.618F, 0.0F));
        crownFlare.addOrReplaceChild("crown_ember_glow_2_r1", CubeListBuilder.create().texOffs(34, 231).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -16.0F, 11.0F, -0.2618F, 2.618F, 0.0F));
        crownFlare.addOrReplaceChild("crown_ember_glow_1_r1", CubeListBuilder.create().texOffs(25, 231).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.5263F, -16.0F, 5.5F, -0.2618F, 1.5708F, 0.0F));
        crownFlare.addOrReplaceChild("crown_tongue_glow_6_r1", CubeListBuilder.create().texOffs(13, 120).addBox(-2.0F, -24.0F, -1.0F, 4.0F, 24.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.5F, 2.0F, -6.0622F, -0.384F, 0.5236F, 0.0F));
        crownFlare.addOrReplaceChild("crown_tongue_glow_5_r1", CubeListBuilder.create().texOffs(0, 120).addBox(-2.0F, -24.0F, -1.0F, 4.0F, 24.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5F, 2.0F, -6.0622F, -0.384F, -0.5236F, 0.0F));
        crownFlare.addOrReplaceChild("crown_tongue_glow_4_r1", CubeListBuilder.create().texOffs(113, 83).addBox(-2.0F, -24.0F, -1.0F, 4.0F, 24.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(7.0F, 2.0F, 0.0F, -0.384F, -1.5708F, 0.0F));
        crownFlare.addOrReplaceChild("crown_tongue_glow_3_r1", CubeListBuilder.create().texOffs(100, 83).addBox(-2.0F, -24.0F, -1.0F, 4.0F, 24.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(3.5F, 2.0F, 6.0622F, -0.384F, -2.618F, 0.0F));
        crownFlare.addOrReplaceChild("crown_tongue_glow_2_r1", CubeListBuilder.create().texOffs(87, 83).addBox(-2.0F, -24.0F, -1.0F, 4.0F, 24.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-3.5F, 2.0F, 6.0622F, -0.384F, 2.618F, 0.0F));
        crownFlare.addOrReplaceChild("crown_tongue_glow_1_r1", CubeListBuilder.create().texOffs(74, 83).addBox(-2.0F, -24.0F, -1.0F, 4.0F, 24.0F, 2.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(-7.0F, 2.0F, 0.0F, -0.384F, 1.5708F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 256);
    }

    @Override
    public void setupAnim(FlamePillarEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float eruptionProgress = 1.0F;
        if (entity.isErupting()) {
            int ticks = entity.getEruptionTicks();
            if (ticks < 4) {
                eruptionProgress = (float) Math.sin((ticks / 4.0F) * (Math.PI / 2.0));
            } else if (ticks > 27) {
                eruptionProgress = Math.max(0.0F, 1.0F - ((ticks - 27) / 5.0F));
            }
        } else if (entity.isCharging()) {
            eruptionProgress = 0.05F;
        }

        float yOffset = (1.0F - eruptionProgress) * 110.0F;
        this.baseEruption.y = 24.0F + yOffset * 0.25F;
        this.coreSpire.y = 24.0F + yOffset;
        this.lowerVortex.y = -8.0F + yOffset * 0.75F;
        this.midVortex.y = -46.0F + yOffset * 0.90F;
        this.crownFlare.y = -80.0F + yOffset * 1.05F;

        this.baseEruption.yRot = ageInTicks * 0.04F;
        this.coreSpire.yRot = -ageInTicks * 0.12F;
        this.lowerVortexSpin.yRot = ageInTicks * 0.16F;
        this.midVortexSpin.yRot = -ageInTicks * 0.18F;
        this.crownFlare.yRot = ageInTicks * 0.14F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        int rgb = color & 0x00FFFFFF;
        int alpha = (color >>> 24) & 0xFF;

        baseEruption.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        coreSpire.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        int vortexColor = rgb | ((int) (alpha * 0.85F) << 24);
        lowerVortex.render(poseStack, vertexConsumer, packedLight, packedOverlay, vortexColor);
        midVortex.render(poseStack, vertexConsumer, packedLight, packedOverlay, vortexColor);
        int crownColor = rgb | ((int) (alpha * 0.92F) << 24);
        crownFlare.render(poseStack, vertexConsumer, packedLight, packedOverlay, crownColor);
    }
}
