package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.RunicBulwarkEntity;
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

/**
 * 3D EntityModel for Runic Bulwark built in Blockbench.
 */
public class RunicBulwarkModel extends EntityModel<RunicBulwarkEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "runic_bulwark"), "main");

    private final ModelPart bulwark_frame;
    private final ModelPart shield_field;

    public RunicBulwarkModel(ModelPart root) {
        this.bulwark_frame = root.getChild("bulwark_frame");
        this.shield_field = root.getChild("shield_field");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("bulwark_frame", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-24.0F, -34.0F, -2.5F, 4.0F, 34.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 59).addBox(-25.0F, -37.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(25, 59).addBox(-25.0F, -3.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.05F))
                        .texOffs(11, 40).addBox(-24.5F, -21.0F, -3.0F, 5.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(19, 0).addBox(20.0F, -34.0F, -2.5F, 4.0F, 34.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(50, 59).addBox(19.0F, -37.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(75, 59).addBox(19.0F, -3.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.05F))
                        .texOffs(34, 40).addBox(19.5F, -21.0F, -3.0F, 5.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 69).addBox(-20.0F, -35.5F, -1.8F, 40.0F, 3.5F, 3.6F, new CubeDeformation(0.0F))
                        .texOffs(82, 40).addBox(-4.0F, -39.0F, -2.2F, 8.0F, 6.0F, 4.4F, new CubeDeformation(0.0F))
                        .texOffs(100, 59).addBox(-2.0F, -38.0F, -2.5F, 4.0F, 3.5F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 78).addBox(-20.0F, -3.0F, -1.8F, 40.0F, 3.0F, 3.6F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition shieldField = partdefinition.addOrReplaceChild("shield_field", CubeListBuilder.create()
                        .texOffs(38, 0).addBox(-20.0F, -14.0F, -0.6F, 40.0F, 29.0F, 1.2F, new CubeDeformation(0.0F))
                        .texOffs(89, 78).addBox(-8.0F, -0.5F, -0.9F, 16.0F, 3.0F, 1.8F, new CubeDeformation(0.05F))
                        .texOffs(0, 40).addBox(-1.5F, -7.0F, -0.9F, 3.0F, 16.0F, 1.8F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 6.0F, 0.0F));

        shieldField.addOrReplaceChild("barrier_diamond_glow_r1", CubeListBuilder.create()
                        .texOffs(57, 40).addBox(-5.0F, -5.0F, -1.0F, 10.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.7854F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(RunicBulwarkEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        bulwark_frame.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        shield_field.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    public void renderFrame(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        bulwark_frame.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    public void renderShield(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        shield_field.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
