package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.SandstormEntity;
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

public class SandstormModel extends EntityModel<SandstormEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "sandstorm"), "main");

    private final ModelPart sandCrown;
    private final ModelPart sandMid;
    private final ModelPart sandBase;

    public SandstormModel(ModelPart root) {
        this.sandCrown = root.getChild("sand_crown");
        this.sandMid = root.getChild("sand_mid");
        this.sandBase = root.getChild("sand_base");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition sandCrown = partdefinition.addOrReplaceChild("sand_crown", CubeListBuilder.create()
                        .texOffs(37, 57).addBox(-22.0F, -2.5F, -5.954F, 6.0F, 5.0F, 11.908F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 2.0F, 0.0F));

        sandCrown.addOrReplaceChild("crown_spire_glow_6_r1", CubeListBuilder.create().texOffs(11, 186).addBox(-1.0F, -3.0F, -1.5F, 2.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-12.9904F, 2.0F, -7.5F, -0.2618F, 0.6109F, 0.0F));
        sandCrown.addOrReplaceChild("crown_spire_glow_5_r1", CubeListBuilder.create().texOffs(0, 186).addBox(-1.0F, -3.0F, -1.5F, 2.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, -15.0F, -0.2618F, -0.4363F, 0.0F));
        sandCrown.addOrReplaceChild("crown_spire_glow_4_r1", CubeListBuilder.create().texOffs(113, 175).addBox(-1.0F, -3.0F, -1.5F, 2.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(12.9904F, 2.0F, -7.5F, -0.2618F, -1.4835F, 0.0F));
        sandCrown.addOrReplaceChild("crown_spire_glow_3_r1", CubeListBuilder.create().texOffs(13, 175).addBox(-1.0F, -3.0F, -1.5F, 2.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(12.9904F, 2.0F, 7.5F, -0.2618F, -2.5307F, 0.0F));
        sandCrown.addOrReplaceChild("crown_spire_glow_2_r1", CubeListBuilder.create().texOffs(102, 175).addBox(-1.0F, -3.0F, -1.5F, 2.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 15.0F, -0.2618F, 2.7053F, 0.0F));
        sandCrown.addOrReplaceChild("crown_spire_glow_1_r1", CubeListBuilder.create().texOffs(0, 175).addBox(-1.0F, -3.0F, -1.5F, 2.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-12.9904F, 2.0F, 7.5F, -0.2618F, 1.6581F, 0.0F));

        sandCrown.addOrReplaceChild("crown_lobe_6_r1", CubeListBuilder.create().texOffs(0, 146).addBox(-2.5F, -2.5F, -5.0F, 5.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.6525F, -1.0502F, -17.8885F, 0.0F, 0.1745F, -0.1745F));
        sandCrown.addOrReplaceChild("crown_lobe_5_r1", CubeListBuilder.create().texOffs(93, 130).addBox(-2.5F, -2.5F, -5.0F, 5.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(10.6736F, -1.0245F, -17.9368F, 0.0F, -0.8727F, -0.1745F));
        sandCrown.addOrReplaceChild("crown_lobe_4_r1", CubeListBuilder.create().texOffs(62, 130).addBox(-2.5F, -2.5F, -5.0F, 5.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(20.7635F, -0.2487F, 0.4281F, 0.0F, -1.9199F, -0.1745F));
        sandCrown.addOrReplaceChild("crown_lobe_3_r1", CubeListBuilder.create().texOffs(31, 130).addBox(-2.5F, -2.5F, -5.0F, 5.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(10.304F, -1.2242F, 18.2413F, 0.0F, -2.9671F, -0.1745F));
        sandCrown.addOrReplaceChild("crown_lobe_2_r1", CubeListBuilder.create().texOffs(0, 130).addBox(-2.5F, -2.5F, -5.0F, 5.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.9414F, -0.4444F, 17.7002F, 0.0F, 2.2689F, -0.1745F));
        sandCrown.addOrReplaceChild("crown_lobe_1_r1", CubeListBuilder.create().texOffs(74, 112).addBox(-2.5F, -2.5F, -5.0F, 5.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-20.7882F, -0.3211F, 0.0802F, 0.0F, 1.2217F, -0.1745F));

        sandCrown.addOrReplaceChild("crown_ring_12_r1", CubeListBuilder.create().texOffs(74, 19).addBox(-22.0F, -2.52F, -5.954F, 6.0F, 5.04F, 11.908F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.5236F, 0.0F));
        sandCrown.addOrReplaceChild("crown_ring_11_r1", CubeListBuilder.create().texOffs(0, 94).addBox(-22.0F, -2.5F, -5.954F, 6.0F, 5.0F, 11.908F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0472F, 0.0F));
        sandCrown.addOrReplaceChild("crown_ring_10_r1", CubeListBuilder.create().texOffs(37, 19).addBox(-22.0F, -2.52F, -5.954F, 6.0F, 5.04F, 11.908F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        sandCrown.addOrReplaceChild("crown_ring_9_r1", CubeListBuilder.create().texOffs(74, 76).addBox(-22.0F, -2.5F, -5.954F, 6.0F, 5.0F, 11.908F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -2.0944F, 0.0F));
        sandCrown.addOrReplaceChild("crown_ring_8_r1", CubeListBuilder.create().texOffs(0, 19).addBox(-22.0F, -2.52F, -5.954F, 6.0F, 5.04F, 11.908F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -2.618F, 0.0F));
        sandCrown.addOrReplaceChild("crown_ring_7_r1", CubeListBuilder.create().texOffs(37, 76).addBox(-22.0F, -2.5F, -5.954F, 6.0F, 5.0F, 11.908F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
        sandCrown.addOrReplaceChild("crown_ring_6_r1", CubeListBuilder.create().texOffs(74, 0).addBox(-22.0F, -2.52F, -5.954F, 6.0F, 5.04F, 11.908F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.618F, 0.0F));
        sandCrown.addOrReplaceChild("crown_ring_5_r1", CubeListBuilder.create().texOffs(0, 76).addBox(-22.0F, -2.5F, -5.954F, 6.0F, 5.0F, 11.908F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.0944F, 0.0F));
        sandCrown.addOrReplaceChild("crown_ring_4_r1", CubeListBuilder.create().texOffs(37, 0).addBox(-22.0F, -2.52F, -5.954F, 6.0F, 5.04F, 11.908F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        sandCrown.addOrReplaceChild("crown_ring_3_r1", CubeListBuilder.create().texOffs(74, 57).addBox(-22.0F, -2.5F, -5.954F, 6.0F, 5.0F, 11.908F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, 0.0F));
        sandCrown.addOrReplaceChild("crown_ring_2_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-22.0F, -2.52F, -5.954F, 6.0F, 5.04F, 11.908F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.5236F, 0.0F));

        PartDefinition sandMid = partdefinition.addOrReplaceChild("sand_mid", CubeListBuilder.create()
                        .texOffs(37, 94).addBox(-15.0F, -2.0F, -6.275F, 5.0F, 4.0F, 12.55F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 11.0F, 0.0F));

        sandMid.addOrReplaceChild("mid_boulder_8_r1", CubeListBuilder.create().texOffs(17, 196).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-15.1733F, -1.379F, -5.6896F, 0.0175F, 1.3631F, 0.225F));
        sandMid.addOrReplaceChild("mid_boulder_7_r1", CubeListBuilder.create().texOffs(0, 196).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.583F, -0.1052F, -14.8929F, -0.0778F, 0.4943F, 0.4332F));
        sandMid.addOrReplaceChild("mid_boulder_6_r1", CubeListBuilder.create().texOffs(109, 186).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.9487F, -1.4318F, -15.3828F, 0.4094F, -0.2501F, 0.3825F));
        sandMid.addOrReplaceChild("mid_boulder_5_r1", CubeListBuilder.create().texOffs(92, 186).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(15.3741F, -1.5577F, -6.7359F, 0.3393F, -0.9066F, -0.4152F));
        sandMid.addOrReplaceChild("mid_boulder_4_r1", CubeListBuilder.create().texOffs(75, 186).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(15.7811F, 0.0864F, 6.0482F, -0.3066F, -1.6018F, 0.2944F));
        sandMid.addOrReplaceChild("mid_boulder_3_r1", CubeListBuilder.create().texOffs(58, 186).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.5679F, 0.3616F, 15.4748F, 0.0498F, -2.5717F, -0.3674F));
        sandMid.addOrReplaceChild("mid_boulder_2_r1", CubeListBuilder.create().texOffs(22, 186).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.3194F, -0.4996F, 15.2594F, 0.3643F, 2.668F, -0.1011F));
        sandMid.addOrReplaceChild("mid_boulder_1_r1", CubeListBuilder.create().texOffs(41, 186).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-15.158F, -2.1208F, 6.646F, -0.2173F, 2.3455F, -0.2434F));

        sandMid.addOrReplaceChild("mid_ring_8_r1", CubeListBuilder.create().texOffs(0, 57).addBox(-15.0F, -2.02F, -6.275F, 5.0F, 4.04F, 12.55F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));
        sandMid.addOrReplaceChild("mid_ring_7_r1", CubeListBuilder.create().texOffs(37, 112).addBox(-15.0F, -2.0F, -6.275F, 5.0F, 4.0F, 12.55F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        sandMid.addOrReplaceChild("mid_ring_6_r1", CubeListBuilder.create().texOffs(74, 38).addBox(-15.0F, -2.02F, -6.275F, 5.0F, 4.04F, 12.55F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -2.3562F, 0.0F));
        sandMid.addOrReplaceChild("mid_ring_5_r1", CubeListBuilder.create().texOffs(0, 112).addBox(-15.0F, -2.0F, -6.275F, 5.0F, 4.0F, 12.55F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
        sandMid.addOrReplaceChild("mid_ring_4_r1", CubeListBuilder.create().texOffs(37, 38).addBox(-15.0F, -2.02F, -6.275F, 5.0F, 4.04F, 12.55F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.3562F, 0.0F));
        sandMid.addOrReplaceChild("mid_ring_3_r1", CubeListBuilder.create().texOffs(74, 94).addBox(-15.0F, -2.0F, -6.275F, 5.0F, 4.0F, 12.55F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        sandMid.addOrReplaceChild("mid_ring_2_r1", CubeListBuilder.create().texOffs(0, 38).addBox(-15.0F, -2.02F, -6.275F, 5.0F, 4.04F, 12.55F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

        PartDefinition sandBase = partdefinition.addOrReplaceChild("sand_base", CubeListBuilder.create()
                        .texOffs(25, 162).addBox(-9.0F, -1.5F, -3.765F, 4.0F, 3.0F, 7.53F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 20.0F, 0.0F));

        sandBase.addOrReplaceChild("base_shard_glow_4_r1", CubeListBuilder.create().texOffs(63, 196).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.2426F, 2.0F, -4.2426F, 0.0F, 0.7854F, -0.3491F));
        sandBase.addOrReplaceChild("base_shard_glow_3_r1", CubeListBuilder.create().texOffs(54, 196).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.2426F, 2.0F, -4.2426F, 0.0F, -0.7854F, -0.3491F));
        sandBase.addOrReplaceChild("base_shard_glow_2_r1", CubeListBuilder.create().texOffs(45, 196).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.2426F, 2.0F, 4.2426F, 0.0F, -2.3562F, -0.3491F));
        sandBase.addOrReplaceChild("base_shard_glow_1_r1", CubeListBuilder.create().texOffs(36, 196).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.2426F, 2.0F, 4.2426F, 0.0F, 2.3562F, -0.3491F));

        sandBase.addOrReplaceChild("base_fin_4_r1", CubeListBuilder.create().texOffs(83, 175).addBox(-1.5F, -2.0F, -3.0F, 3.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -9.5F, 0.0F, -0.4363F, 0.3142F));
        sandBase.addOrReplaceChild("base_fin_3_r1", CubeListBuilder.create().texOffs(64, 175).addBox(-1.5F, -2.0F, -3.0F, 3.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(9.5F, 0.0F, 0.0F, 0.0F, -2.0071F, 0.3142F));
        sandBase.addOrReplaceChild("base_fin_2_r1", CubeListBuilder.create().texOffs(45, 175).addBox(-1.5F, -2.0F, -3.0F, 3.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 9.5F, 0.0F, 2.7053F, 0.3142F));
        sandBase.addOrReplaceChild("base_fin_1_r1", CubeListBuilder.create().texOffs(26, 175).addBox(-1.5F, -2.0F, -3.0F, 3.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.5F, 0.0F, 0.0F, 0.0F, 1.1345F, 0.3142F));

        sandBase.addOrReplaceChild("base_ring_8_r1", CubeListBuilder.create().texOffs(0, 162).addBox(-9.0F, -1.52F, -3.765F, 4.0F, 3.04F, 7.53F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));
        sandBase.addOrReplaceChild("base_ring_7_r1", CubeListBuilder.create().texOffs(100, 162).addBox(-9.0F, -1.5F, -3.765F, 4.0F, 3.0F, 7.53F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        sandBase.addOrReplaceChild("base_ring_6_r1", CubeListBuilder.create().texOffs(81, 146).addBox(-9.0F, -1.52F, -3.765F, 4.0F, 3.04F, 7.53F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -2.3562F, 0.0F));
        sandBase.addOrReplaceChild("base_ring_5_r1", CubeListBuilder.create().texOffs(75, 162).addBox(-9.0F, -1.5F, -3.765F, 4.0F, 3.0F, 7.53F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
        sandBase.addOrReplaceChild("base_ring_4_r1", CubeListBuilder.create().texOffs(56, 146).addBox(-9.0F, -1.52F, -3.765F, 4.0F, 3.04F, 7.53F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.3562F, 0.0F));
        sandBase.addOrReplaceChild("base_ring_3_r1", CubeListBuilder.create().texOffs(50, 162).addBox(-9.0F, -1.5F, -3.765F, 4.0F, 3.0F, 7.53F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        sandBase.addOrReplaceChild("base_ring_2_r1", CubeListBuilder.create().texOffs(31, 146).addBox(-9.0F, -1.52F, -3.765F, 4.0F, 3.04F, 7.53F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 256);
    }

    @Override
    public void setupAnim(SandstormEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.sandCrown.yRot = ageInTicks * 0.04F;
        this.sandMid.yRot = -ageInTicks * 0.065F;
        this.sandBase.yRot = ageInTicks * 0.095F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        int rgb = color & 0x00FFFFFF;
        int alpha = (color >>> 24) & 0xFF;

        int baseColor = rgb | ((int) (alpha * 0.85F) << 24);
        sandBase.render(poseStack, vertexConsumer, packedLight, packedOverlay, baseColor);

        int midColor = rgb | ((int) (alpha * 0.80F) << 24);
        sandMid.render(poseStack, vertexConsumer, packedLight, packedOverlay, midColor);

        int crownColor = rgb | ((int) (alpha * 0.75F) << 24);
        sandCrown.render(poseStack, vertexConsumer, packedLight, packedOverlay, crownColor);
    }
}
