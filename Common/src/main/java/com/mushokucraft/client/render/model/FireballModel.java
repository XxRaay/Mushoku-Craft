package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.FireballEntity;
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

public class FireballModel extends EntityModel<FireballEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "fireball"), "main");

    private final ModelPart core;
    private final ModelPart shell;
    private final ModelPart ringInner;
    private final ModelPart ringInnerSpin;
    private final ModelPart ringOuter;
    private final ModelPart ringOuterSpin;

    public FireballModel(ModelPart root) {
        this.core = root.getChild("core");
        this.shell = root.getChild("shell");
        this.ringInner = root.getChild("ring_inner");
        this.ringInnerSpin = this.ringInner.getChild("ring_inner_spin");
        this.ringOuter = root.getChild("ring_outer");
        this.ringOuterSpin = this.ringOuter.getChild("ring_outer_spin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition core = partdefinition.addOrReplaceChild("core", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        core.addOrReplaceChild("core_crystal_glow_r1", CubeListBuilder.create()
                        .texOffs(0, 11).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.7854F, 0.0F));

        partdefinition.addOrReplaceChild("shell", CubeListBuilder.create()
                        .texOffs(38, 0).addBox(-3.0F, -2.0F, -2.0F, 6.0F, 4.0F, 4.0F, new CubeDeformation(0.1F))
                        .texOffs(0, 0).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.05F))
                        .texOffs(17, 0).addBox(-2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(27, 11).addBox(-1.0F, -1.0F, -3.7F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(34, 11).addBox(-1.0F, -1.0F, 2.7F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(41, 11).addBox(-1.0F, 2.7F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(50, 11).addBox(-1.0F, -3.7F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(13, 11).addBox(2.7F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(20, 11).addBox(-3.7F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition ringInner = partdefinition.addOrReplaceChild("ring_inner", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.4363F, 0.0F, -0.3142F));

        PartDefinition ringInnerSpin = ringInner.addOrReplaceChild("ring_inner_spin", CubeListBuilder.create()
                        .texOffs(33, 22).addBox(-2.0F, -0.5F, -5.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)),
                PartPose.ZERO);

        ringInnerSpin.addOrReplaceChild("ember_spark_glow_4_r1", CubeListBuilder.create().texOffs(39, 31).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.2196F, -1.2F, -5.3585F, -0.2618F, -0.3927F, 0.0F));
        ringInnerSpin.addOrReplaceChild("ember_spark_glow_3_r1", CubeListBuilder.create().texOffs(34, 31).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.3585F, -1.2F, -2.2196F, -0.2618F, -1.9635F, 0.0F));
        ringInnerSpin.addOrReplaceChild("ember_spark_glow_2_r1", CubeListBuilder.create().texOffs(29, 31).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.2196F, -1.2F, 5.3585F, -0.2618F, -3.5343F, 0.0F));
        ringInnerSpin.addOrReplaceChild("ember_spark_glow_1_r1", CubeListBuilder.create().texOffs(24, 31).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.3585F, -1.2F, 2.2196F, -0.2618F, 1.1781F, 0.0F));
        ringInnerSpin.addOrReplaceChild("inner_arc_8_r1", CubeListBuilder.create().texOffs(44, 22).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.5921F, 0.0F, -3.5921F, 0.0F, 0.7854F, 0.0F));
        ringInnerSpin.addOrReplaceChild("inner_arc_6_r1", CubeListBuilder.create().texOffs(22, 22).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(3.5921F, 0.0F, -3.5921F, 0.0F, -0.7854F, 0.0F));
        ringInnerSpin.addOrReplaceChild("inner_arc_5_r1", CubeListBuilder.create().texOffs(11, 22).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        ringInnerSpin.addOrReplaceChild("inner_arc_4_r1", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5921F, 0.0F, 3.5921F, 0.0F, -2.3562F, 0.0F));
        ringInnerSpin.addOrReplaceChild("inner_arc_3_r1", CubeListBuilder.create().texOffs(50, 18).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 5.0F, 0.0F, 3.1416F, 0.0F));
        ringInnerSpin.addOrReplaceChild("inner_arc_2_r1", CubeListBuilder.create().texOffs(39, 18).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(-3.5921F, 0.0F, 3.5921F, 0.0F, 2.3562F, 0.0F));
        ringInnerSpin.addOrReplaceChild("inner_arc_1_r1", CubeListBuilder.create().texOffs(28, 18).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        PartDefinition ringOuter = partdefinition.addOrReplaceChild("ring_outer", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.384F, 0.0F, 0.2793F));

        PartDefinition ringOuterSpin = ringOuter.addOrReplaceChild("ring_outer_spin", CubeListBuilder.create()
                        .texOffs(44, 28).addBox(-2.0F, -0.5F, -7.58F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.ZERO);

        ringOuterSpin.addOrReplaceChild("flame_crest_glow_4_r1", CubeListBuilder.create().texOffs(21, 18).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.1619F, 0.0F, -5.1619F, 0.384F, 0.7854F, 0.0F));
        ringOuterSpin.addOrReplaceChild("flame_crest_glow_3_r1", CubeListBuilder.create().texOffs(14, 18).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.1619F, 0.0F, -5.1619F, 0.384F, -0.7854F, 0.0F));
        ringOuterSpin.addOrReplaceChild("flame_crest_glow_2_r1", CubeListBuilder.create().texOffs(7, 18).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.1619F, 0.0F, 5.1619F, 0.384F, -2.3562F, 0.0F));
        ringOuterSpin.addOrReplaceChild("flame_crest_glow_1_r1", CubeListBuilder.create().texOffs(0, 18).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.1619F, 0.0F, 5.1619F, 0.384F, 2.3562F, 0.0F));
        ringOuterSpin.addOrReplaceChild("outer_arc_12_r1", CubeListBuilder.create().texOffs(11, 31).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.1315F, 0.0F, -3.54F, 0.0F, 1.0472F, 0.0F));
        ringOuterSpin.addOrReplaceChild("outer_arc_11_r1", CubeListBuilder.create().texOffs(0, 31).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-3.5F, 0.0F, -6.0622F, 0.0F, 0.5236F, 0.0F));
        ringOuterSpin.addOrReplaceChild("outer_arc_9_r1", CubeListBuilder.create().texOffs(33, 28).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(3.5F, 0.0F, -6.0622F, 0.0F, -0.5236F, 0.0F));
        ringOuterSpin.addOrReplaceChild("outer_arc_8_r1", CubeListBuilder.create().texOffs(22, 28).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(6.1315F, 0.0F, -3.54F, 0.0F, -1.0472F, 0.0F));
        ringOuterSpin.addOrReplaceChild("outer_arc_7_r1", CubeListBuilder.create().texOffs(11, 28).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        ringOuterSpin.addOrReplaceChild("outer_arc_6_r1", CubeListBuilder.create().texOffs(0, 28).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(6.1315F, 0.0F, 3.54F, 0.0F, -2.0944F, 0.0F));
        ringOuterSpin.addOrReplaceChild("outer_arc_5_r1", CubeListBuilder.create().texOffs(46, 25).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5F, 0.0F, 6.0622F, 0.0F, -2.618F, 0.0F));
        ringOuterSpin.addOrReplaceChild("outer_arc_4_r1", CubeListBuilder.create().texOffs(35, 25).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 7.08F, 0.0F, 3.1416F, 0.0F));
        ringOuterSpin.addOrReplaceChild("outer_arc_3_r1", CubeListBuilder.create().texOffs(24, 25).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(-3.5F, 0.0F, 6.0622F, 0.0F, 2.618F, 0.0F));
        ringOuterSpin.addOrReplaceChild("outer_arc_2_r1", CubeListBuilder.create().texOffs(13, 25).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(-6.1315F, 0.0F, 3.54F, 0.0F, 2.0944F, 0.0F));
        ringOuterSpin.addOrReplaceChild("outer_arc_1_r1", CubeListBuilder.create().texOffs(0, 25).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(FireballEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float speedMult = entity.isCharging() ? 0.35F : 0.75F;
        this.core.yRot = ageInTicks * 0.06F * speedMult;
        this.shell.yRot = -ageInTicks * 0.04F * speedMult;
        // Spin child parts inside their already-tilted parent planes (zero precession wobble)
        this.ringInnerSpin.yRot = ageInTicks * 0.12F * speedMult;
        this.ringOuterSpin.yRot = -ageInTicks * 0.09F * speedMult;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        int rgb = color & 0x00FFFFFF;
        int alpha = (color >>> 24) & 0xFF;

        core.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        int shellColor = rgb | ((int) (alpha * 0.70F) << 24);
        shell.render(poseStack, vertexConsumer, packedLight, packedOverlay, shellColor);
        int ringColor = rgb | ((int) (alpha * 0.90F) << 24);
        ringInner.render(poseStack, vertexConsumer, packedLight, packedOverlay, ringColor);
        ringOuter.render(poseStack, vertexConsumer, packedLight, packedOverlay, ringColor);
    }
}
