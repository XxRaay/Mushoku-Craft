package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import net.minecraft.world.entity.Entity;

public class IcicleBreakTargetModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "icicle_break_target"), "main");

    private final ModelPart outerRing;
    private final ModelPart innerSigil;

    public IcicleBreakTargetModel(ModelPart root) {
        this.outerRing = root.getChild("outer_ring");
        this.innerSigil = root.getChild("inner_sigil");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition outerRing = partdefinition.addOrReplaceChild("outer_ring", CubeListBuilder.create()
                        .texOffs(0, 42).addBox(-23.0F, 0.0F, -6.224F, 2.0F, 1.0F, 12.448F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 23.0F, 0.0F));

        outerRing.addOrReplaceChild("diag_shard_4_r1", CubeListBuilder.create().texOffs(117, 86).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-15.5563F, -1.0F, -15.5563F, 0.0F, 0.7854F, 0.384F));
        outerRing.addOrReplaceChild("diag_shard_3_r1", CubeListBuilder.create().texOffs(108, 86).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(15.5563F, -1.0F, -15.5563F, 0.0F, -0.7854F, 0.384F));
        outerRing.addOrReplaceChild("diag_shard_2_r1", CubeListBuilder.create().texOffs(99, 86).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(15.5563F, -1.0F, 15.5563F, 0.0F, -2.3562F, 0.384F));
        outerRing.addOrReplaceChild("diag_shard_1_r1", CubeListBuilder.create().texOffs(90, 86).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-15.5563F, -1.0F, 15.5563F, 0.0F, 2.3562F, 0.384F));

        outerRing.addOrReplaceChild("cardinal_pylon_4_r1", CubeListBuilder.create().texOffs(81, 86).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, -2.0F, -22.0F, 0.0F, 0.0F, 0.2618F));
        outerRing.addOrReplaceChild("cardinal_pylon_3_r1", CubeListBuilder.create().texOffs(72, 86).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(22.0F, -2.0F, 0.0F, 0.0F, -1.5708F, 0.2618F));
        outerRing.addOrReplaceChild("cardinal_pylon_2_r1", CubeListBuilder.create().texOffs(63, 86).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, -2.0F, 22.0F, 0.0F, 3.1416F, 0.2618F));
        outerRing.addOrReplaceChild("cardinal_pylon_1_r1", CubeListBuilder.create().texOffs(54, 86).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-22.0F, -2.0F, 0.0F, 0.0F, 1.5708F, 0.2618F));

        outerRing.addOrReplaceChild("outer_frost_ring_12_r1", CubeListBuilder.create().texOffs(93, 26).addBox(-23.0F, -0.52F, -6.224F, 2.0F, 1.04F, 12.448F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, -0.5236F, 0.0F));
        outerRing.addOrReplaceChild("outer_frost_ring_11_r1", CubeListBuilder.create().texOffs(31, 57).addBox(-23.0F, -0.5F, -6.224F, 2.0F, 1.0F, 12.448F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, -1.0472F, 0.0F));
        outerRing.addOrReplaceChild("outer_frost_ring_10_r1", CubeListBuilder.create().texOffs(62, 26).addBox(-23.0F, -0.52F, -6.224F, 2.0F, 1.04F, 12.448F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, -1.5708F, 0.0F));
        outerRing.addOrReplaceChild("outer_frost_ring_9_r1", CubeListBuilder.create().texOffs(0, 57).addBox(-23.0F, -0.5F, -6.224F, 2.0F, 1.0F, 12.448F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, -2.0944F, 0.0F));
        outerRing.addOrReplaceChild("outer_frost_ring_8_r1", CubeListBuilder.create().texOffs(31, 26).addBox(-23.0F, -0.52F, -6.224F, 2.0F, 1.04F, 12.448F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, -2.618F, 0.0F));
        outerRing.addOrReplaceChild("outer_frost_ring_7_r1", CubeListBuilder.create().texOffs(93, 42).addBox(-23.0F, -0.5F, -6.224F, 2.0F, 1.0F, 12.448F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, 3.1416F, 0.0F));
        outerRing.addOrReplaceChild("outer_frost_ring_6_r1", CubeListBuilder.create().texOffs(0, 26).addBox(-23.0F, -0.52F, -6.224F, 2.0F, 1.04F, 12.448F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, 2.618F, 0.0F));
        outerRing.addOrReplaceChild("outer_frost_ring_5_r1", CubeListBuilder.create().texOffs(62, 42).addBox(-23.0F, -0.5F, -6.224F, 2.0F, 1.0F, 12.448F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, 2.0944F, 0.0F));
        outerRing.addOrReplaceChild("outer_frost_ring_4_r1", CubeListBuilder.create().texOffs(82, 0).addBox(-23.0F, -0.52F, -6.224F, 2.0F, 1.04F, 12.448F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, 1.5708F, 0.0F));
        outerRing.addOrReplaceChild("outer_frost_ring_3_r1", CubeListBuilder.create().texOffs(31, 42).addBox(-23.0F, -0.5F, -6.224F, 2.0F, 1.0F, 12.448F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, 1.0472F, 0.0F));
        outerRing.addOrReplaceChild("outer_frost_ring_2_r1", CubeListBuilder.create().texOffs(51, 0).addBox(-23.0F, -0.52F, -6.224F, 2.0F, 1.04F, 12.448F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, 0.5236F, 0.0F));

        PartDefinition innerSigil = partdefinition.addOrReplaceChild("inner_sigil", CubeListBuilder.create()
                        .texOffs(54, 72).addBox(-13.0F, 0.0F, -5.439F, 2.0F, 1.0F, 10.878F, new CubeDeformation(0.05F))
                        .texOffs(13, 99).addBox(-12.0F, 0.0F, -0.5F, 24.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
                        .texOffs(0, 0).addBox(-0.5F, 0.0F, -12.0F, 1.0F, 1.0F, 24.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 23.0F, 0.0F));

        innerSigil.addOrReplaceChild("core_diamond_r1", CubeListBuilder.create()
                        .texOffs(0, 99).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.2F))
                        .texOffs(64, 99).addBox(-10.0F, 0.0F, -0.5F, 20.0F, 1.0F, 1.0F, new CubeDeformation(0.15F))
                        .texOffs(27, 72).addBox(-13.0F, -0.02F, -5.439F, 2.0F, 1.04F, 10.878F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        innerSigil.addOrReplaceChild("rune_diag_b_r1", CubeListBuilder.create()
                        .texOffs(0, 105).addBox(-10.0F, -0.5F, -0.5F, 20.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
                        .texOffs(62, 57).addBox(-13.0F, -0.52F, -5.439F, 2.0F, 1.04F, 10.878F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, 0.7854F, 0.0F));

        innerSigil.addOrReplaceChild("inner_frost_ring_7_r1", CubeListBuilder.create().texOffs(27, 86).addBox(-13.0F, -0.5F, -5.439F, 2.0F, 1.0F, 10.878F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, -1.5708F, 0.0F));
        innerSigil.addOrReplaceChild("inner_frost_ring_6_r1", CubeListBuilder.create().texOffs(0, 72).addBox(-13.0F, -0.52F, -5.439F, 2.0F, 1.04F, 10.878F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, -2.3562F, 0.0F));
        innerSigil.addOrReplaceChild("inner_frost_ring_5_r1", CubeListBuilder.create().texOffs(0, 86).addBox(-13.0F, -0.5F, -5.439F, 2.0F, 1.0F, 10.878F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, 3.1416F, 0.0F));
        innerSigil.addOrReplaceChild("inner_frost_ring_4_r1", CubeListBuilder.create().texOffs(89, 57).addBox(-13.0F, -0.52F, -5.439F, 2.0F, 1.04F, 10.878F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, 2.3562F, 0.0F));
        innerSigil.addOrReplaceChild("inner_frost_ring_3_r1", CubeListBuilder.create().texOffs(81, 72).addBox(-13.0F, -0.5F, -5.439F, 2.0F, 1.0F, 10.878F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, 1.5708F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.outerRing.yRot = ageInTicks * 0.06F;
        this.innerSigil.yRot = -ageInTicks * 0.10F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        int rgb = color & 0x00FFFFFF;
        int alpha = (color >>> 24) & 0xFF;

        outerRing.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        int innerColor = rgb | ((int) (alpha * 0.80F) << 24);
        innerSigil.render(poseStack, vertexConsumer, packedLight, packedOverlay, innerColor);
    }
}
