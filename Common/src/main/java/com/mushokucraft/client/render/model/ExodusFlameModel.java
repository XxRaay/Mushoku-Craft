package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.ExodusFlameEntity;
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

public class ExodusFlameModel extends EntityModel<ExodusFlameEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "exodus_flame"), "main");

    private final ModelPart core;
    private final ModelPart mantle;
    private final ModelPart innerCorona;
    private final ModelPart innerCoronaSpin;
    private final ModelPart outerCorona;
    private final ModelPart outerCoronaSpin;
    private final ModelPart equatorRing;
    private final ModelPart equatorRingSpin;

    public ExodusFlameModel(ModelPart root) {
        this.core = root.getChild("core");
        this.mantle = root.getChild("mantle");
        this.innerCorona = root.getChild("inner_corona");
        this.innerCoronaSpin = this.innerCorona.getChild("inner_corona_spin");
        this.outerCorona = root.getChild("outer_corona");
        this.outerCoronaSpin = this.outerCorona.getChild("outer_corona_spin");
        this.equatorRing = root.getChild("equator_ring");
        this.equatorRingSpin = this.equatorRing.getChild("equator_ring_spin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition core = partdefinition.addOrReplaceChild("core", CubeListBuilder.create()
                        .texOffs(66, 21).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        core.addOrReplaceChild("core_star_glow_r1", CubeListBuilder.create()
                        .texOffs(41, 21).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.7854F, -0.7854F, 0.0F));

        PartDefinition mantle = partdefinition.addOrReplaceChild("mantle", CubeListBuilder.create()
                        .texOffs(0, 21).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.15F))
                        .texOffs(0, 0).addBox(-4.0F, -6.0F, -4.0F, 8.0F, 12.0F, 8.0F, new CubeDeformation(0.1F))
                        .texOffs(33, 0).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 8.0F, 12.0F, new CubeDeformation(0.05F))
                        .texOffs(0, 47).addBox(-2.0F, -2.0F, -7.5F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(13, 47).addBox(-2.0F, -2.0F, 5.5F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(26, 47).addBox(-2.0F, 5.5F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(43, 47).addBox(-2.0F, -7.5F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(87, 21).addBox(5.5F, -2.0F, -2.0F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(100, 21).addBox(-7.5F, -2.0F, -2.0F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        mantle.addOrReplaceChild("mantle_diag_r1", CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        PartDefinition innerCorona = partdefinition.addOrReplaceChild("inner_corona", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5585F, 0.0F, -0.4189F));

        PartDefinition innerCoronaSpin = innerCorona.addOrReplaceChild("inner_corona_spin", CubeListBuilder.create()
                        .texOffs(0, 59).addBox(-3.0F, -1.0F, -11.1F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.ZERO);

        innerCoronaSpin.addOrReplaceChild("corona_flare_glow_6_r1", CubeListBuilder.create().texOffs(110, 38).addBox(-1.5F, -2.5F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.0933F, 0.0F, -5.25F, 0.4189F, 1.0472F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("corona_flare_glow_5_r1", CubeListBuilder.create().texOffs(99, 38).addBox(-1.5F, -2.5F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -10.5F, 0.4189F, 0.0F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("corona_flare_glow_4_r1", CubeListBuilder.create().texOffs(88, 38).addBox(-1.5F, -2.5F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(9.0933F, 0.0F, -5.25F, 0.4189F, -1.0472F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("corona_flare_glow_3_r1", CubeListBuilder.create().texOffs(77, 38).addBox(-1.5F, -2.5F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(9.0933F, 0.0F, 5.25F, 0.4189F, -2.0944F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("corona_flare_glow_2_r1", CubeListBuilder.create().texOffs(66, 38).addBox(-1.5F, -2.5F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 10.5F, 0.4189F, 3.1416F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("corona_flare_glow_1_r1", CubeListBuilder.create().texOffs(55, 38).addBox(-1.5F, -2.5F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.0933F, 0.0F, 5.25F, 0.4189F, 2.0944F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("inner_corona_arc_12_r1", CubeListBuilder.create().texOffs(34, 59).addBox(-3.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.7469F, 0.0F, -5.05F, 0.0F, 1.0472F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("inner_corona_arc_11_r1", CubeListBuilder.create().texOffs(17, 59).addBox(-3.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-5.0F, 0.0F, -8.6603F, 0.0F, 0.5236F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("inner_corona_arc_9_r1", CubeListBuilder.create().texOffs(102, 54).addBox(-3.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(5.0F, 0.0F, -8.6603F, 0.0F, -0.5236F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("inner_corona_arc_8_r1", CubeListBuilder.create().texOffs(85, 54).addBox(-3.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(8.7469F, 0.0F, -5.05F, 0.0F, -1.0472F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("inner_corona_arc_7_r1", CubeListBuilder.create().texOffs(68, 54).addBox(-3.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(10.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("inner_corona_arc_6_r1", CubeListBuilder.create().texOffs(51, 54).addBox(-3.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(8.7469F, 0.0F, 5.05F, 0.0F, -2.0944F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("inner_corona_arc_5_r1", CubeListBuilder.create().texOffs(34, 54).addBox(-3.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(5.0F, 0.0F, 8.6603F, 0.0F, -2.618F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("inner_corona_arc_4_r1", CubeListBuilder.create().texOffs(17, 54).addBox(-3.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(0.0F, 0.0F, 10.1F, 0.0F, 3.1416F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("inner_corona_arc_3_r1", CubeListBuilder.create().texOffs(0, 54).addBox(-3.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(-5.0F, 0.0F, 8.6603F, 0.0F, 2.618F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("inner_corona_arc_2_r1", CubeListBuilder.create().texOffs(99, 47).addBox(-3.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.7469F, 0.0F, 5.05F, 0.0F, 2.0944F, 0.0F));
        innerCoronaSpin.addOrReplaceChild("inner_corona_arc_1_r1", CubeListBuilder.create().texOffs(82, 47).addBox(-3.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-10.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        PartDefinition outerCorona = partdefinition.addOrReplaceChild("outer_corona", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 0.4887F));

        PartDefinition outerCoronaSpin = outerCorona.addOrReplaceChild("outer_corona_spin", CubeListBuilder.create()
                        .texOffs(95, 64).addBox(-3.5F, -1.0F, -14.1F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.1F)),
                PartPose.ZERO);

        outerCoronaSpin.addOrReplaceChild("ember_orb_glow_6_r1", CubeListBuilder.create().texOffs(65, 69).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-13.4234F, -1.5F, -7.75F, -0.4363F, 0.2618F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("ember_orb_glow_5_r1", CubeListBuilder.create().texOffs(56, 69).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.5F, -15.5F, -0.4363F, -0.7854F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("ember_orb_glow_4_r1", CubeListBuilder.create().texOffs(47, 69).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(13.4234F, -1.5F, -7.75F, -0.4363F, -1.8326F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("ember_orb_glow_3_r1", CubeListBuilder.create().texOffs(71, 47).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(13.4234F, -1.5F, 7.75F, -0.4363F, -2.8798F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("ember_orb_glow_2_r1", CubeListBuilder.create().texOffs(38, 69).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.5F, 15.5F, -0.4363F, 2.3562F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("ember_orb_glow_1_r1", CubeListBuilder.create().texOffs(60, 47).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-13.4234F, -1.5F, 7.75F, -0.4363F, 1.309F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("apocalypse_blade_6_r1", CubeListBuilder.create().texOffs(44, 38).addBox(-1.5F, -3.0F, -1.0F, 3.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.75F, 0.0F, -11.6913F, 0.4887F, 0.1396F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("apocalypse_blade_5_r1", CubeListBuilder.create().texOffs(33, 38).addBox(-1.5F, -3.0F, -1.0F, 3.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.75F, 0.0F, -11.6913F, 0.4887F, -0.9076F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("apocalypse_blade_4_r1", CubeListBuilder.create().texOffs(22, 38).addBox(-1.5F, -3.0F, -1.0F, 3.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(13.5F, 0.0F, 0.0F, 0.4887F, -1.9548F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("apocalypse_blade_3_r1", CubeListBuilder.create().texOffs(11, 38).addBox(-1.5F, -3.0F, -1.0F, 3.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.75F, 0.0F, 11.6913F, 0.4887F, -3.002F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("apocalypse_blade_2_r1", CubeListBuilder.create().texOffs(0, 38).addBox(-1.5F, -3.0F, -1.0F, 3.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.75F, 0.0F, 11.6913F, 0.4887F, 2.234F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("apocalypse_blade_1_r1", CubeListBuilder.create().texOffs(113, 21).addBox(-1.5F, -3.0F, -1.0F, 3.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-13.5F, 0.0F, 0.0F, 0.4887F, 1.1868F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("outer_corona_arc_12_r1", CubeListBuilder.create().texOffs(19, 69).addBox(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-11.3449F, 0.0F, -6.55F, 0.0F, 1.0472F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("outer_corona_arc_11_r1", CubeListBuilder.create().texOffs(0, 69).addBox(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-6.5F, 0.0F, -11.2583F, 0.0F, 0.5236F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("outer_corona_arc_9_r1", CubeListBuilder.create().texOffs(76, 64).addBox(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(6.5F, 0.0F, -11.2583F, 0.0F, -0.5236F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("outer_corona_arc_8_r1", CubeListBuilder.create().texOffs(57, 64).addBox(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(11.3449F, 0.0F, -6.55F, 0.0F, -1.0472F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("outer_corona_arc_7_r1", CubeListBuilder.create().texOffs(38, 64).addBox(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(13.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("outer_corona_arc_6_r1", CubeListBuilder.create().texOffs(19, 64).addBox(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(11.3449F, 0.0F, 6.55F, 0.0F, -2.0944F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("outer_corona_arc_5_r1", CubeListBuilder.create().texOffs(0, 64).addBox(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(6.5F, 0.0F, 11.2583F, 0.0F, -2.618F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("outer_corona_arc_4_r1", CubeListBuilder.create().texOffs(108, 59).addBox(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(0.0F, 0.0F, 13.1F, 0.0F, 3.1416F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("outer_corona_arc_3_r1", CubeListBuilder.create().texOffs(89, 59).addBox(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(-6.5F, 0.0F, 11.2583F, 0.0F, 2.618F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("outer_corona_arc_2_r1", CubeListBuilder.create().texOffs(70, 59).addBox(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(-11.3449F, 0.0F, 6.55F, 0.0F, 2.0944F, 0.0F));
        outerCoronaSpin.addOrReplaceChild("outer_corona_arc_1_r1", CubeListBuilder.create().texOffs(51, 59).addBox(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(-13.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        PartDefinition equatorRing = partdefinition.addOrReplaceChild("equator_ring", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1047F, 0.0F, 0.1745F));

        PartDefinition equatorRingSpin = equatorRing.addOrReplaceChild("equator_ring_spin", CubeListBuilder.create()
                        .texOffs(92, 74).addBox(-4.5F, -0.5F, -12.5F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)),
                PartPose.ZERO);

        equatorRingSpin.addOrReplaceChild("equator_arc_glow_8_r1", CubeListBuilder.create().texOffs(0, 78).addBox(-4.5F, -0.5F, -1.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.2024F, 0.0F, -8.2024F, 0.0F, 0.7854F, 0.0F));
        equatorRingSpin.addOrReplaceChild("equator_arc_glow_6_r1", CubeListBuilder.create().texOffs(69, 74).addBox(-4.5F, -0.5F, -1.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(8.2024F, 0.0F, -8.2024F, 0.0F, -0.7854F, 0.0F));
        equatorRingSpin.addOrReplaceChild("equator_arc_glow_5_r1", CubeListBuilder.create().texOffs(46, 74).addBox(-4.5F, -0.5F, -1.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(11.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        equatorRingSpin.addOrReplaceChild("equator_arc_glow_4_r1", CubeListBuilder.create().texOffs(23, 74).addBox(-4.5F, -0.5F, -1.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(8.2024F, 0.0F, 8.2024F, 0.0F, -2.3562F, 0.0F));
        equatorRingSpin.addOrReplaceChild("equator_arc_glow_3_r1", CubeListBuilder.create().texOffs(0, 74).addBox(-4.5F, -0.5F, -1.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0.0F, 0.0F, 11.5F, 0.0F, 3.1416F, 0.0F));
        equatorRingSpin.addOrReplaceChild("equator_arc_glow_2_r1", CubeListBuilder.create().texOffs(97, 69).addBox(-4.5F, -0.5F, -1.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(-8.2024F, 0.0F, 8.2024F, 0.0F, 2.3562F, 0.0F));
        equatorRingSpin.addOrReplaceChild("equator_arc_glow_1_r1", CubeListBuilder.create().texOffs(74, 69).addBox(-4.5F, -0.5F, -1.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(-11.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(ExodusFlameEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float speedMult = entity.isCharging() ? 0.40F : 0.75F;
        this.core.yRot = ageInTicks * 0.06F * speedMult;
        this.mantle.yRot = -ageInTicks * 0.04F * speedMult;
        // Spin child parts inside their already-tilted parent planes (zero precession wobble)
        this.innerCoronaSpin.yRot = ageInTicks * 0.10F * speedMult;
        this.outerCoronaSpin.yRot = -ageInTicks * 0.07F * speedMult;
        this.equatorRingSpin.yRot = ageInTicks * 0.13F * speedMult;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        int rgb = color & 0x00FFFFFF;
        int alpha = (color >>> 24) & 0xFF;

        core.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        int mantleColor = rgb | ((int) (alpha * 0.62F) << 24);
        mantle.render(poseStack, vertexConsumer, packedLight, packedOverlay, mantleColor);
        int innerColor = rgb | ((int) (alpha * 0.90F) << 24);
        innerCorona.render(poseStack, vertexConsumer, packedLight, packedOverlay, innerColor);
        equatorRing.render(poseStack, vertexConsumer, packedLight, packedOverlay, innerColor);
        int outerColor = rgb | ((int) (alpha * 0.85F) << 24);
        outerCorona.render(poseStack, vertexConsumer, packedLight, packedOverlay, outerColor);
    }
}
