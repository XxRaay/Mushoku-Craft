package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.RockBulletEntity;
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

public class RockBulletModel extends EntityModel<RockBulletEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "rock_bullet"), "main");

    private final ModelPart bulletCore;
    private final ModelPart bulletHead;
    private final ModelPart orbitShards;

    public RockBulletModel(ModelPart root) {
        this.bulletCore = root.getChild("bullet_core");
        this.bulletHead = root.getChild("bullet_head");
        this.orbitShards = root.getChild("orbit_shards");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition bulletCore = partdefinition.addOrReplaceChild("bullet_core", CubeListBuilder.create()
                        .texOffs(49, 22).addBox(-2.0F, -0.5F, -0.9F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.17F))
                        .texOffs(34, 9).addBox(-0.5F, -2.0F, -0.9F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.12F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        bulletCore.addOrReplaceChild("core_tail_glow_r1", CubeListBuilder.create()
                        .texOffs(9, 16).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.2F, 0.0F, -0.7854F, 0.0F));

        bulletCore.addOrReplaceChild("core_shaft_glow_r1", CubeListBuilder.create()
                        .texOffs(26, 0).addBox(-1.0F, -1.0F, -2.5F, 2.0F, 2.0F, 5.0F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 1.2F, 0.0F, 0.0F, 0.7854F));

        PartDefinition bulletHead = partdefinition.addOrReplaceChild("bullet_head", CubeListBuilder.create()
                        .texOffs(0, 22).addBox(-0.5F, -0.5F, -7.2F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F))
                        .texOffs(18, 16).addBox(-1.0F, -1.0F, -5.6F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.1F))
                        .texOffs(41, 0).addBox(-2.0F, -2.0F, -3.8F, 4.0F, 4.0F, 2.0F, new CubeDeformation(-0.2F))
                        .texOffs(0, 9).addBox(-1.5F, -2.1F, -1.8F, 3.0F, 1.0F, 5.0F, new CubeDeformation(0.1F))
                        .texOffs(17, 9).addBox(-1.5F, 1.1F, -1.8F, 3.0F, 1.0F, 5.0F, new CubeDeformation(0.1F))
                        .texOffs(0, 0).addBox(-2.1F, -1.5F, -1.8F, 1.0F, 3.0F, 5.0F, new CubeDeformation(0.05F))
                        .texOffs(13, 0).addBox(1.1F, -1.5F, -1.8F, 1.0F, 3.0F, 5.0F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        bulletHead.addOrReplaceChild("fin_left_r1", CubeListBuilder.create()
                        .texOffs(47, 16).addBox(-0.5F, -0.5F, -0.9F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.0F, 0.0F, 1.2F, 0.0F, 0.4887F, 0.0F));

        bulletHead.addOrReplaceChild("fin_right_r1", CubeListBuilder.create()
                        .texOffs(36, 16).addBox(-1.5F, -0.5F, -0.9F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.0F, 0.0F, 1.2F, 0.0F, -0.4887F, 0.0F));

        bulletHead.addOrReplaceChild("fin_bottom_r1", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-0.5F, -0.5F, -0.9F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 2.0F, 1.2F, -0.4887F, 0.0F, 0.0F));

        bulletHead.addOrReplaceChild("fin_top_r1", CubeListBuilder.create()
                        .texOffs(50, 9).addBox(-0.5F, -1.5F, -0.9F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -2.0F, 1.2F, 0.4887F, 0.0F, 0.0F));

        bulletHead.addOrReplaceChild("nose_shoulder_diag_r1", CubeListBuilder.create()
                        .texOffs(39, 9).addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.1F))
                        .texOffs(27, 16).addBox(-1.0F, -1.0F, -2.8F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -2.7F, 0.0F, 0.0F, 0.7854F));

        PartDefinition orbitShards = partdefinition.addOrReplaceChild("orbit_shards", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        orbitShards.addOrReplaceChild("shard_bot_tail_r1", CubeListBuilder.create()
                        .texOffs(42, 22).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(0.0F, 4.0F, 4.8F, -0.2618F, 0.0F, 0.0F));

        orbitShards.addOrReplaceChild("shard_top_tail_r1", CubeListBuilder.create()
                        .texOffs(35, 22).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(0.0F, -4.0F, 4.8F, 0.2618F, 0.0F, 0.0F));

        orbitShards.addOrReplaceChild("shard_bl_r1", CubeListBuilder.create()
                        .texOffs(28, 22).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(3.3F, 3.3F, 3.2F, -0.3142F, 0.3142F, 0.0F));

        orbitShards.addOrReplaceChild("shard_br_r1", CubeListBuilder.create()
                        .texOffs(21, 22).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(-3.3F, 3.3F, 3.8F, -0.3142F, -0.3142F, 0.0F));

        orbitShards.addOrReplaceChild("shard_tl_r1", CubeListBuilder.create()
                        .texOffs(14, 22).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(3.3F, -3.3F, 3.8F, 0.3142F, 0.3142F, 0.0F));

        orbitShards.addOrReplaceChild("shard_tr_r1", CubeListBuilder.create()
                        .texOffs(7, 22).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(-3.3F, -3.3F, 3.2F, 0.3142F, -0.3142F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(RockBulletEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isCharging()) {
            this.orbitShards.zRot = ageInTicks * 0.03F;
            this.bulletCore.zRot = -ageInTicks * 0.03F;
        } else {
            this.orbitShards.zRot = ageInTicks * 0.08F;
            this.bulletCore.zRot = -ageInTicks * 0.05F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        bulletCore.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        bulletHead.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        orbitShards.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
