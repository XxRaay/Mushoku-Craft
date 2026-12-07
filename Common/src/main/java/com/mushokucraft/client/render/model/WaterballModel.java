package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.WaterballEntity;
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

public class WaterballModel extends EntityModel<WaterballEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "waterball"), "main");

    private final ModelPart core;
    private final ModelPart shell;
    private final ModelPart ringInner;
    private final ModelPart ringOuter;

    public WaterballModel(ModelPart root) {
        this.core = root.getChild("core");
        this.shell = root.getChild("shell");
        this.ringInner = root.getChild("ring_inner");
        this.ringOuter = root.getChild("ring_outer");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition core = partdefinition.addOrReplaceChild("core", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        core.addOrReplaceChild("core_center_r1", CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.7854F, -0.7854F, 0.0F));

        partdefinition.addOrReplaceChild("shell", CubeListBuilder.create()
                        .texOffs(38, 0).addBox(-3.0F, -2.0F, -2.0F, 6.0F, 4.0F, 4.0F, new CubeDeformation(0.1F))
                        .texOffs(0, 0).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.05F))
                        .texOffs(17, 0).addBox(-2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(14, 46).addBox(-1.0F, -1.0F, -3.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(21, 46).addBox(-1.0F, -1.0F, 2.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(28, 46).addBox(-1.0F, -3.5F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(37, 46).addBox(-1.0F, 2.5F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(33, 40).addBox(-3.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(40, 40).addBox(2.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition ringInner = partdefinition.addOrReplaceChild("ring_inner", CubeListBuilder.create()
                        .texOffs(13, 19).addBox(-5.5F, -0.5F, -2.301F, 1.0F, 1.0F, 4.602F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4538F, 0.0F, -0.3491F));

        ringInner.addOrReplaceChild("inner_ring_8_r1", CubeListBuilder.create().texOffs(39, 11).addBox(-5.5F, -0.52F, -2.301F, 1.0F, 1.04F, 4.602F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));
        ringInner.addOrReplaceChild("inner_ring_7_r1", CubeListBuilder.create().texOffs(0, 26).addBox(-5.5F, -0.5F, -2.301F, 1.0F, 1.0F, 4.602F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        ringInner.addOrReplaceChild("inner_ring_6_r1", CubeListBuilder.create().texOffs(26, 11).addBox(-5.5F, -0.52F, -2.301F, 1.0F, 1.04F, 4.602F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -2.3562F, 0.0F));
        ringInner.addOrReplaceChild("inner_ring_5_r1", CubeListBuilder.create().texOffs(39, 19).addBox(-5.5F, -0.5F, -2.301F, 1.0F, 1.0F, 4.602F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
        ringInner.addOrReplaceChild("inner_ring_4_r1", CubeListBuilder.create().texOffs(13, 11).addBox(-5.5F, -0.52F, -2.301F, 1.0F, 1.04F, 4.602F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.3562F, 0.0F));
        ringInner.addOrReplaceChild("inner_ring_3_r1", CubeListBuilder.create().texOffs(26, 19).addBox(-5.5F, -0.5F, -2.301F, 1.0F, 1.0F, 4.602F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        ringInner.addOrReplaceChild("inner_ring_2_r1", CubeListBuilder.create().texOffs(0, 11).addBox(-5.5F, -0.52F, -2.301F, 1.0F, 1.04F, 4.602F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

        PartDefinition ringOuter = partdefinition.addOrReplaceChild("ring_outer", CubeListBuilder.create()
                        .texOffs(22, 33).addBox(-7.2F, -0.5F, -1.949F, 1.0F, 1.0F, 3.898F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.4189F, 0.0F, 0.2793F));

        ringOuter.addOrReplaceChild("wave_crest_4_r1", CubeListBuilder.create().texOffs(7, 46).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, -7.2F, 0.0F, 0.0F, -0.384F));
        ringOuter.addOrReplaceChild("wave_crest_3_r1", CubeListBuilder.create().texOffs(0, 46).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.2F, 0.0F, 0.0F, 0.0F, -1.5708F, -0.384F));
        ringOuter.addOrReplaceChild("wave_crest_2_r1", CubeListBuilder.create().texOffs(54, 40).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 7.2F, 0.0F, 3.1416F, -0.384F));
        ringOuter.addOrReplaceChild("wave_crest_1_r1", CubeListBuilder.create().texOffs(47, 40).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-7.2F, 0.0F, 0.0F, 0.0F, 1.5708F, -0.384F));

        ringOuter.addOrReplaceChild("outer_ring_12_r1", CubeListBuilder.create().texOffs(11, 33).addBox(-7.2F, -0.52F, -1.949F, 1.0F, 1.04F, 3.898F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.5236F, 0.0F));
        ringOuter.addOrReplaceChild("outer_ring_11_r1", CubeListBuilder.create().texOffs(22, 40).addBox(-7.2F, -0.5F, -1.949F, 1.0F, 1.0F, 3.898F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0472F, 0.0F));
        ringOuter.addOrReplaceChild("outer_ring_10_r1", CubeListBuilder.create().texOffs(0, 33).addBox(-7.2F, -0.52F, -1.949F, 1.0F, 1.04F, 3.898F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        ringOuter.addOrReplaceChild("outer_ring_9_r1", CubeListBuilder.create().texOffs(11, 40).addBox(-7.2F, -0.5F, -1.949F, 1.0F, 1.0F, 3.898F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -2.0944F, 0.0F));
        ringOuter.addOrReplaceChild("outer_ring_8_r1", CubeListBuilder.create().texOffs(46, 26).addBox(-7.2F, -0.52F, -1.949F, 1.0F, 1.04F, 3.898F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -2.618F, 0.0F));
        ringOuter.addOrReplaceChild("outer_ring_7_r1", CubeListBuilder.create().texOffs(0, 40).addBox(-7.2F, -0.5F, -1.949F, 1.0F, 1.0F, 3.898F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
        ringOuter.addOrReplaceChild("outer_ring_6_r1", CubeListBuilder.create().texOffs(35, 26).addBox(-7.2F, -0.52F, -1.949F, 1.0F, 1.04F, 3.898F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.618F, 0.0F));
        ringOuter.addOrReplaceChild("outer_ring_5_r1", CubeListBuilder.create().texOffs(44, 33).addBox(-7.2F, -0.5F, -1.949F, 1.0F, 1.0F, 3.898F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.0944F, 0.0F));
        ringOuter.addOrReplaceChild("outer_ring_4_r1", CubeListBuilder.create().texOffs(24, 26).addBox(-7.2F, -0.52F, -1.949F, 1.0F, 1.04F, 3.898F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        ringOuter.addOrReplaceChild("outer_ring_3_r1", CubeListBuilder.create().texOffs(33, 33).addBox(-7.2F, -0.5F, -1.949F, 1.0F, 1.0F, 3.898F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, 0.0F));
        ringOuter.addOrReplaceChild("outer_ring_2_r1", CubeListBuilder.create().texOffs(13, 26).addBox(-7.2F, -0.52F, -1.949F, 1.0F, 1.04F, 3.898F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.5236F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(WaterballEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.core.yRot = ageInTicks * 0.14F;
        this.core.xRot = ageInTicks * 0.09F;
        this.shell.yRot = -ageInTicks * 0.06F;
        this.ringInner.yRot = ageInTicks * 0.22F;
        this.ringOuter.yRot = -ageInTicks * 0.15F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        int rgb = color & 0x00FFFFFF;
        int alpha = (color >>> 24) & 0xFF;

        core.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        int shellColor = rgb | ((int) (alpha * 0.55F) << 24);
        shell.render(poseStack, vertexConsumer, packedLight, packedOverlay, shellColor);
        int ringColor = rgb | ((int) (alpha * 0.85F) << 24);
        ringInner.render(poseStack, vertexConsumer, packedLight, packedOverlay, ringColor);
        ringOuter.render(poseStack, vertexConsumer, packedLight, packedOverlay, ringColor);
    }
}
