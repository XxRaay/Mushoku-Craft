package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.StonePillarEntity;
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

public class StonePillarModel extends EntityModel<StonePillarEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "stone_pillar"), "main");

    private final ModelPart pillar;

    public StonePillarModel(ModelPart root) {
        this.pillar = root.getChild("pillar");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition pillar = partdefinition.addOrReplaceChild("pillar", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition buttresses = pillar.addOrReplaceChild("buttresses", CubeListBuilder.create()
                        .texOffs(0, 136).addBox(-12.0F, -16.0F, -12.0F, 24.0F, 16.0F, 24.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        buttresses.addOrReplaceChild("slab_sw_r1", CubeListBuilder.create().texOffs(0, 272).addBox(-3.0F, -18.0F, -3.0F, 6.0F, 18.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(11.0F, 0.0F, 11.0F, -0.2793F, 0.0F, 0.2793F));
        buttresses.addOrReplaceChild("slab_se_r1", CubeListBuilder.create().texOffs(212, 244).addBox(-3.0F, -18.0F, -3.0F, 6.0F, 18.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-11.0F, 0.0F, 11.0F, -0.2793F, 0.0F, -0.2793F));
        buttresses.addOrReplaceChild("slab_nw_r1", CubeListBuilder.create().texOffs(187, 244).addBox(-3.0F, -18.0F, -3.0F, 6.0F, 18.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(11.0F, 0.0F, -11.0F, 0.2793F, 0.0F, 0.2793F));
        buttresses.addOrReplaceChild("slab_ne_r1", CubeListBuilder.create().texOffs(162, 244).addBox(-3.0F, -18.0F, -3.0F, 6.0F, 18.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-11.0F, 0.0F, -11.0F, 0.2793F, 0.0F, -0.2793F));
        buttresses.addOrReplaceChild("buttress_w_r1", CubeListBuilder.create().texOffs(191, 177).addBox(-3.0F, -24.0F, -4.0F, 6.0F, 24.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(12.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2443F));
        buttresses.addOrReplaceChild("buttress_e_r1", CubeListBuilder.create().texOffs(162, 177).addBox(-3.0F, -24.0F, -4.0F, 6.0F, 24.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-12.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2443F));
        buttresses.addOrReplaceChild("buttress_s_r1", CubeListBuilder.create().texOffs(98, 212).addBox(-4.0F, -24.0F, -3.0F, 8.0F, 24.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 12.0F, 0.2443F, 0.0F, 0.0F));
        buttresses.addOrReplaceChild("buttress_n_r1", CubeListBuilder.create().texOffs(69, 212).addBox(-4.0F, -24.0F, -3.0F, 8.0F, 24.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -12.0F, -0.2443F, 0.0F, 0.0F));
        buttresses.addOrReplaceChild("pediment_diag_r1", CubeListBuilder.create().texOffs(97, 136).addBox(-11.0F, -7.0F, -11.0F, 22.0F, 14.0F, 22.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        PartDefinition lowerColumn = pillar.addOrReplaceChild("lower_column", CubeListBuilder.create()
                        .texOffs(122, 0).addBox(-9.0F, -64.0F, -9.0F, 18.0F, 48.0F, 18.0F, new CubeDeformation(0.0F))
                        .texOffs(99, 73).addBox(-2.5F, -63.0F, -11.0F, 5.0F, 46.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(116, 73).addBox(-2.5F, -63.0F, 8.0F, 5.0F, 46.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(65, 73).addBox(-11.0F, -63.0F, -2.5F, 3.0F, 46.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(82, 73).addBox(8.0F, -63.0F, -2.5F, 3.0F, 46.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        lowerColumn.addOrReplaceChild("lower_vein_sw_glow_r1", CubeListBuilder.create().texOffs(200, 73).addBox(-1.0F, -20.0F, -1.0F, 2.0F, 40.0F, 2.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(8.8F, -40.0F, 8.8F, 0.0F, -0.7854F, 0.0F));
        lowerColumn.addOrReplaceChild("lower_vein_se_glow_r1", CubeListBuilder.create().texOffs(187, 73).addBox(-1.0F, -20.0F, -1.0F, 2.0F, 40.0F, 2.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(-8.8F, -40.0F, 8.8F, 0.0F, -0.7854F, 0.0F));
        lowerColumn.addOrReplaceChild("lower_vein_nw_glow_r1", CubeListBuilder.create().texOffs(174, 73).addBox(-1.0F, -20.0F, -1.0F, 2.0F, 40.0F, 2.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(8.8F, -40.0F, -8.8F, 0.0F, -0.7854F, 0.0F));
        lowerColumn.addOrReplaceChild("lower_vein_ne_glow_r1", CubeListBuilder.create().texOffs(161, 73).addBox(-1.0F, -20.0F, -1.0F, 2.0F, 40.0F, 2.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(-8.8F, -40.0F, -8.8F, 0.0F, -0.7854F, 0.0F));
        lowerColumn.addOrReplaceChild("lower_diag_r1", CubeListBuilder.create().texOffs(0, 73).addBox(-8.0F, -23.0F, -8.0F, 16.0F, 46.0F, 16.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(0.0F, -40.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        PartDefinition runeBelt = pillar.addOrReplaceChild("rune_belt", CubeListBuilder.create()
                        .texOffs(0, 177).addBox(-11.0F, -6.0F, -11.0F, 22.0F, 12.0F, 22.0F, new CubeDeformation(0.0F))
                        .texOffs(127, 212).addBox(-12.0F, -7.5F, -12.0F, 24.0F, 3.0F, 24.0F, new CubeDeformation(0.1F))
                        .texOffs(0, 244).addBox(-12.0F, 4.5F, -12.0F, 24.0F, 3.0F, 24.0F, new CubeDeformation(0.1F))
                        .texOffs(219, 297).addBox(-3.0F, -3.0F, -12.2F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.15F))
                        .texOffs(234, 297).addBox(-3.0F, -3.0F, 11.2F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.15F))
                        .texOffs(137, 297).addBox(-12.2F, -3.0F, -3.0F, 1.0F, 6.0F, 6.0F, new CubeDeformation(0.15F))
                        .texOffs(152, 297).addBox(11.2F, -3.0F, -3.0F, 1.0F, 6.0F, 6.0F, new CubeDeformation(0.15F)),
                PartPose.offset(0.0F, -71.0F, 0.0F));

        runeBelt.addOrReplaceChild("belt_diag_r1", CubeListBuilder.create().texOffs(97, 244).addBox(-8.0F, -5.0F, -8.0F, 16.0F, 10.0F, 16.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        PartDefinition upperColumn = pillar.addOrReplaceChild("upper_column", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8.0F, -134.0F, -8.0F, 16.0F, 56.0F, 16.0F, new CubeDeformation(0.0F))
                        .texOffs(25, 272).addBox(-9.5F, -94.5F, -9.5F, 19.0F, 5.0F, 19.0F, new CubeDeformation(0.15F))
                        .texOffs(183, 272).addBox(-9.0F, -126.0F, -9.0F, 18.0F, 4.0F, 18.0F, new CubeDeformation(0.15F))
                        .texOffs(147, 73).addBox(-1.0F, -129.0F, -10.2F, 2.0F, 46.0F, 1.0F, new CubeDeformation(0.15F))
                        .texOffs(154, 73).addBox(-1.0F, -129.0F, 9.2F, 2.0F, 46.0F, 1.0F, new CubeDeformation(0.15F))
                        .texOffs(133, 73).addBox(-10.2F, -129.0F, -1.0F, 1.0F, 46.0F, 2.0F, new CubeDeformation(0.15F))
                        .texOffs(140, 73).addBox(9.2F, -129.0F, -1.0F, 1.0F, 46.0F, 2.0F, new CubeDeformation(0.15F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        upperColumn.addOrReplaceChild("strata_mid_r1", CubeListBuilder.create()
                        .texOffs(0, 297).addBox(-8.5F, -2.0F, -8.5F, 17.0F, 4.0F, 17.0F, new CubeDeformation(0.2F))
                        .texOffs(65, 0).addBox(-7.0F, -23.0F, -7.0F, 14.0F, 54.0F, 14.0F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(0.0F, -110.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        PartDefinition crown = pillar.addOrReplaceChild("crown", CubeListBuilder.create()
                        .texOffs(89, 177).addBox(-9.0F, -8.0F, -9.0F, 18.0F, 16.0F, 18.0F, new CubeDeformation(0.0F))
                        .texOffs(102, 272).addBox(-10.0F, -10.0F, -10.0F, 20.0F, 4.0F, 20.0F, new CubeDeformation(0.0F))
                        .texOffs(193, 297).addBox(-2.0F, -5.0F, -10.5F, 4.0F, 6.0F, 2.0F, new CubeDeformation(0.1F))
                        .texOffs(206, 297).addBox(-2.0F, -5.0F, 8.5F, 4.0F, 6.0F, 2.0F, new CubeDeformation(0.1F))
                        .texOffs(167, 297).addBox(-10.5F, -5.0F, -2.0F, 2.0F, 6.0F, 4.0F, new CubeDeformation(0.1F))
                        .texOffs(180, 297).addBox(8.5F, -5.0F, -2.0F, 2.0F, 6.0F, 4.0F, new CubeDeformation(0.1F)),
                PartPose.offset(0.0F, -142.0F, 0.0F));

        crown.addOrReplaceChild("tooth_sw_r1", CubeListBuilder.create().texOffs(120, 297).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(9.0F, -5.0F, 9.0F, -0.2094F, 0.0F, 0.2094F));
        crown.addOrReplaceChild("tooth_se_r1", CubeListBuilder.create().texOffs(103, 297).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.0F, -5.0F, 9.0F, -0.2094F, 0.0F, -0.2094F));
        crown.addOrReplaceChild("tooth_nw_r1", CubeListBuilder.create().texOffs(86, 297).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(9.0F, -5.0F, -9.0F, 0.2094F, 0.0F, 0.2094F));
        crown.addOrReplaceChild("tooth_ne_r1", CubeListBuilder.create().texOffs(69, 297).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.0F, -5.0F, -9.0F, 0.2094F, 0.0F, -0.2094F));
        crown.addOrReplaceChild("crown_diag_r1", CubeListBuilder.create().texOffs(0, 212).addBox(-8.5F, -7.0F, -8.5F, 17.0F, 14.0F, 17.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        return LayerDefinition.create(meshdefinition, 256, 512);
    }

    @Override
    public void setupAnim(StonePillarEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float eruptionProgress = 1.0F;
        if (entity.isErupting()) {
            int ticks = entity.getEruptionTicks();
            if (ticks < 6) {
                eruptionProgress = (float) Math.sin((ticks / 6.0F) * (Math.PI / 2.0));
            } else if (ticks > 72) {
                float crumble = (ticks - 72) / 8.0F;
                eruptionProgress = Math.max(0.0F, 1.0F - crumble);
                this.pillar.xRot = (float) Math.sin(ticks * 2.0) * 0.03F;
                this.pillar.zRot = (float) Math.cos(ticks * 2.0) * 0.03F;
            } else {
                this.pillar.xRot = 0.0F;
                this.pillar.zRot = 0.0F;
            }
        } else if (entity.isCharging()) {
            eruptionProgress = 0.05F;
        }

        float yOffset = (1.0F - eruptionProgress) * 156.0F;
        this.pillar.y = 24.0F + yOffset;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        pillar.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
