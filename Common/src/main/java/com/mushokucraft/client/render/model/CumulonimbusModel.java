package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.CumulonimbusStormEntity;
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

public class CumulonimbusModel extends EntityModel<CumulonimbusStormEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "cumulonimbus"), "main");

    private final ModelPart cloudCrown;
    private final ModelPart cloudMid;
    private final ModelPart stormEye;

    public CumulonimbusModel(ModelPart root) {
        this.cloudCrown = root.getChild("cloud_crown");
        this.cloudMid = root.getChild("cloud_mid");
        this.stormEye = root.getChild("storm_eye");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition cloudCrown = partdefinition.addOrReplaceChild("cloud_crown", CubeListBuilder.create()
                        .texOffs(74, 70).addBox(-20.0F, -2.0F, -5.413F, 6.0F, 4.0F, 10.826F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 4.0F, 0.0F));

        cloudCrown.addOrReplaceChild("crown_lobe_6_r1", CubeListBuilder.create().texOffs(35, 132).addBox(-5.0F, -2.5F, -3.5F, 10.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.346F, -1.6854F, -15.613F, -0.0647F, 0.5992F, -0.014F));
        cloudCrown.addOrReplaceChild("crown_lobe_5_r1", CubeListBuilder.create().texOffs(0, 132).addBox(-5.0F, -2.5F, -3.5F, 10.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(9.4661F, -0.1236F, -16.2171F, -0.0594F, -0.5363F, -0.1321F));
        cloudCrown.addOrReplaceChild("crown_lobe_4_r1", CubeListBuilder.create().texOffs(70, 119).addBox(-5.0F, -2.5F, -3.5F, 10.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(18.9923F, -0.9416F, 0.6747F, 0.094F, -1.6095F, -0.1308F));
        cloudCrown.addOrReplaceChild("crown_lobe_3_r1", CubeListBuilder.create().texOffs(35, 119).addBox(-5.0F, -2.5F, -3.5F, 10.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.5085F, -0.614F, 14.983F, -0.0002F, -2.6962F, 0.0309F));
        cloudCrown.addOrReplaceChild("crown_lobe_2_r1", CubeListBuilder.create().texOffs(0, 119).addBox(-5.0F, -2.5F, -3.5F, 10.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.5465F, -1.2495F, 16.3194F, 0.0058F, 2.7227F, 0.1067F));
        cloudCrown.addOrReplaceChild("crown_lobe_1_r1", CubeListBuilder.create().texOffs(70, 103).addBox(-5.0F, -2.5F, -3.5F, 10.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-18.2022F, -0.8966F, 0.7049F, -0.0355F, 1.707F, 0.0074F));

        cloudCrown.addOrReplaceChild("crown_ring_12_r1", CubeListBuilder.create().texOffs(0, 53).addBox(-20.0F, -2.02F, -5.413F, 6.0F, 4.04F, 10.826F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.5236F, 0.0F));
        cloudCrown.addOrReplaceChild("crown_ring_11_r1", CubeListBuilder.create().texOffs(35, 103).addBox(-20.0F, -2.0F, -5.413F, 6.0F, 4.0F, 10.826F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0472F, 0.0F));
        cloudCrown.addOrReplaceChild("crown_ring_10_r1", CubeListBuilder.create().texOffs(70, 36).addBox(-20.0F, -2.02F, -5.413F, 6.0F, 4.04F, 10.826F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        cloudCrown.addOrReplaceChild("crown_ring_9_r1", CubeListBuilder.create().texOffs(0, 103).addBox(-20.0F, -2.0F, -5.413F, 6.0F, 4.0F, 10.826F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -2.0944F, 0.0F));
        cloudCrown.addOrReplaceChild("crown_ring_8_r1", CubeListBuilder.create().texOffs(35, 36).addBox(-20.0F, -2.02F, -5.413F, 6.0F, 4.04F, 10.826F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -2.618F, 0.0F));
        cloudCrown.addOrReplaceChild("crown_ring_7_r1", CubeListBuilder.create().texOffs(70, 87).addBox(-20.0F, -2.0F, -5.413F, 6.0F, 4.0F, 10.826F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
        cloudCrown.addOrReplaceChild("crown_ring_6_r1", CubeListBuilder.create().texOffs(0, 36).addBox(-20.0F, -2.02F, -5.413F, 6.0F, 4.04F, 10.826F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.618F, 0.0F));
        cloudCrown.addOrReplaceChild("crown_ring_5_r1", CubeListBuilder.create().texOffs(35, 87).addBox(-20.0F, -2.0F, -5.413F, 6.0F, 4.0F, 10.826F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.0944F, 0.0F));
        cloudCrown.addOrReplaceChild("crown_ring_4_r1", CubeListBuilder.create().texOffs(72, 18).addBox(-20.0F, -2.02F, -5.413F, 6.0F, 4.04F, 10.826F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        cloudCrown.addOrReplaceChild("crown_ring_3_r1", CubeListBuilder.create().texOffs(0, 87).addBox(-20.0F, -2.0F, -5.413F, 6.0F, 4.0F, 10.826F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, 0.0F));
        cloudCrown.addOrReplaceChild("crown_ring_2_r1", CubeListBuilder.create().texOffs(37, 18).addBox(-20.0F, -2.02F, -5.413F, 6.0F, 4.04F, 10.826F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.5236F, 0.0F));

        PartDefinition cloudMid = partdefinition.addOrReplaceChild("cloud_mid", CubeListBuilder.create()
                        .texOffs(35, 53).addBox(-14.0F, -2.0F, -5.857F, 6.0F, 4.0F, 11.714F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        cloudMid.addOrReplaceChild("mid_shelf_4_r1", CubeListBuilder.create().texOffs(99, 132).addBox(-4.0F, -2.0F, -3.0F, 8.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.6065F, 0.9052F, -8.9588F, 0.0F, 0.7854F, 0.0F));
        cloudMid.addOrReplaceChild("mid_shelf_3_r1", CubeListBuilder.create().texOffs(70, 132).addBox(-4.0F, -2.0F, -3.0F, 8.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.5173F, 0.3595F, -8.7007F, 0.0F, -0.7854F, 0.0F));
        cloudMid.addOrReplaceChild("mid_shelf_2_r1", CubeListBuilder.create().texOffs(29, 145).addBox(-4.0F, -2.0F, -3.0F, 8.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.0194F, 0.4414F, 8.4983F, 0.0F, -2.3562F, 0.0F));
        cloudMid.addOrReplaceChild("mid_shelf_1_r1", CubeListBuilder.create().texOffs(0, 145).addBox(-4.0F, -2.0F, -3.0F, 8.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.1008F, 0.1271F, 8.4618F, 0.0F, 2.3562F, 0.0F));

        cloudMid.addOrReplaceChild("mid_ring_8_r1", CubeListBuilder.create().texOffs(0, 18).addBox(-14.0F, -2.02F, -5.857F, 6.0F, 4.04F, 11.714F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));
        cloudMid.addOrReplaceChild("mid_ring_7_r1", CubeListBuilder.create().texOffs(37, 70).addBox(-14.0F, -2.0F, -5.857F, 6.0F, 4.0F, 11.714F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        cloudMid.addOrReplaceChild("mid_ring_6_r1", CubeListBuilder.create().texOffs(74, 0).addBox(-14.0F, -2.02F, -5.857F, 6.0F, 4.04F, 11.714F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -2.3562F, 0.0F));
        cloudMid.addOrReplaceChild("mid_ring_5_r1", CubeListBuilder.create().texOffs(0, 70).addBox(-14.0F, -2.0F, -5.857F, 6.0F, 4.0F, 11.714F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
        cloudMid.addOrReplaceChild("mid_ring_4_r1", CubeListBuilder.create().texOffs(37, 0).addBox(-14.0F, -2.02F, -5.857F, 6.0F, 4.04F, 11.714F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.3562F, 0.0F));
        cloudMid.addOrReplaceChild("mid_ring_3_r1", CubeListBuilder.create().texOffs(72, 53).addBox(-14.0F, -2.0F, -5.857F, 6.0F, 4.0F, 11.714F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        cloudMid.addOrReplaceChild("mid_ring_2_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-14.0F, -2.02F, -5.857F, 6.0F, 4.04F, 11.714F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

        PartDefinition stormEye = partdefinition.addOrReplaceChild("storm_eye", CubeListBuilder.create()
                        .texOffs(19, 156).addBox(-7.0F, -1.5F, -2.928F, 3.0F, 3.0F, 5.856F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 11.0F, 0.0F));

        stormEye.addOrReplaceChild("bolt_fin_4_r1", CubeListBuilder.create().texOffs(116, 156).addBox(-0.5F, -3.0F, -1.0F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, -5.5F, 0.0F, 0.0F, -0.384F));
        stormEye.addOrReplaceChild("bolt_fin_3_r1", CubeListBuilder.create().texOffs(109, 156).addBox(-0.5F, -3.0F, -1.0F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.5F, 4.0F, 0.0F, 0.0F, -1.5708F, -0.384F));
        stormEye.addOrReplaceChild("bolt_fin_2_r1", CubeListBuilder.create().texOffs(102, 156).addBox(-0.5F, -3.0F, -1.0F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, 5.5F, 0.0F, 3.1416F, -0.384F));
        stormEye.addOrReplaceChild("bolt_fin_1_r1", CubeListBuilder.create().texOffs(95, 156).addBox(-0.5F, -3.0F, -1.0F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.5F, 4.0F, 0.0F, 0.0F, 1.5708F, -0.384F));

        stormEye.addOrReplaceChild("eye_core_r1", CubeListBuilder.create()
                        .texOffs(0, 167).addBox(-2.0F, -1.5F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 156).addBox(-7.0F, -1.52F, -2.928F, 3.0F, 3.04F, 5.856F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        stormEye.addOrReplaceChild("eye_vortex_7_r1", CubeListBuilder.create().texOffs(76, 156).addBox(-7.0F, -1.5F, -2.928F, 3.0F, 3.0F, 5.856F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        stormEye.addOrReplaceChild("eye_vortex_6_r1", CubeListBuilder.create().texOffs(96, 145).addBox(-7.0F, -1.52F, -2.928F, 3.0F, 3.04F, 5.856F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -2.3562F, 0.0F));
        stormEye.addOrReplaceChild("eye_vortex_5_r1", CubeListBuilder.create().texOffs(57, 156).addBox(-7.0F, -1.5F, -2.928F, 3.0F, 3.0F, 5.856F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
        stormEye.addOrReplaceChild("eye_vortex_4_r1", CubeListBuilder.create().texOffs(77, 145).addBox(-7.0F, -1.52F, -2.928F, 3.0F, 3.04F, 5.856F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.3562F, 0.0F));
        stormEye.addOrReplaceChild("eye_vortex_3_r1", CubeListBuilder.create().texOffs(38, 156).addBox(-7.0F, -1.5F, -2.928F, 3.0F, 3.0F, 5.856F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        stormEye.addOrReplaceChild("eye_vortex_2_r1", CubeListBuilder.create().texOffs(58, 145).addBox(-7.0F, -1.52F, -2.928F, 3.0F, 3.04F, 5.856F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 256);
    }

    @Override
    public void setupAnim(CumulonimbusStormEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.cloudCrown.yRot = ageInTicks * 0.025F;
        this.cloudMid.yRot = -ageInTicks * 0.045F;
        this.stormEye.yRot = ageInTicks * 0.09F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        int rgb = color & 0x00FFFFFF;
        int alpha = (color >>> 24) & 0xFF;

        int cloudColor = rgb | ((int) (alpha * 0.85F) << 24);
        cloudCrown.render(poseStack, vertexConsumer, packedLight, packedOverlay, cloudColor);
        cloudMid.render(poseStack, vertexConsumer, packedLight, packedOverlay, cloudColor);
        stormEye.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
