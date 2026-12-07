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

public class IcicleModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "icicle"), "main");

    private final ModelPart coreSpear;
    private final ModelPart crystalSheath;

    public IcicleModel(ModelPart root) {
        this.coreSpear = root.getChild("core_spear");
        this.crystalSheath = root.getChild("crystal_sheath");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("core_spear", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.05F))
                        .texOffs(0, 15).addBox(-1.0F, 3.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.1F))
                        .texOffs(37, 15).addBox(-0.5F, 7.5F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition crystalSheath = partdefinition.addOrReplaceChild("crystal_sheath", CubeListBuilder.create()
                        .texOffs(9, 0).addBox(-2.0F, -8.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(43, 0).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        crystalSheath.addOrReplaceChild("frost_spur_4_r1", CubeListBuilder.create().texOffs(30, 15).addBox(-0.5F, -2.5F, -1.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.5F, -2.5F, 0.0F, 0.0F, 0.4887F));
        crystalSheath.addOrReplaceChild("frost_spur_3_r1", CubeListBuilder.create().texOffs(23, 15).addBox(-0.5F, -2.5F, -1.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.5F, -5.5F, 0.0F, 0.0F, -1.5708F, 0.4887F));
        crystalSheath.addOrReplaceChild("frost_spur_2_r1", CubeListBuilder.create().texOffs(16, 15).addBox(-0.5F, -2.5F, -1.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.5F, 2.5F, 0.0F, 3.1416F, 0.4887F));
        crystalSheath.addOrReplaceChild("frost_spur_1_r1", CubeListBuilder.create().texOffs(9, 15).addBox(-0.5F, -2.5F, -1.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.5F, -5.5F, 0.0F, 0.0F, 1.5708F, 0.4887F));
        crystalSheath.addOrReplaceChild("sheath_cap_r1", CubeListBuilder.create()
                        .texOffs(42, 15).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(26, 0).addBox(-2.0F, 1.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -8.5F, 0.0F, 0.0F, -0.7854F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.coreSpear.yRot = ageInTicks * 0.16F;
        this.crystalSheath.yRot = -ageInTicks * 0.10F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        int rgb = color & 0x00FFFFFF;
        int alpha = (color >>> 24) & 0xFF;

        coreSpear.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        int sheathColor = rgb | ((int) (alpha * 0.80F) << 24);
        crystalSheath.render(poseStack, vertexConsumer, packedLight, packedOverlay, sheathColor);
    }
}
