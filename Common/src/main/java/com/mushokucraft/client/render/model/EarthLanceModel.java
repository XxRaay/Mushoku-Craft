package com.mushokucraft.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mushokucraft.magic.entity.EarthLanceEntity;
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

public class EarthLanceModel extends EntityModel<EarthLanceEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("mushokucraft", "earth_lance"), "main");

    private final ModelPart mainSpike;
    private final ModelPart flankNorth;
    private final ModelPart flankSouth;
    private final ModelPart flankEast;
    private final ModelPart flankWest;
    private final ModelPart collarShards;

    public EarthLanceModel(ModelPart root) {
        this.mainSpike = root.getChild("main_spike");
        this.flankNorth = root.getChild("flank_north");
        this.flankSouth = root.getChild("flank_south");
        this.flankEast = root.getChild("flank_east");
        this.flankWest = root.getChild("flank_west");
        this.collarShards = root.getChild("collar_shards");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition mainSpike = partdefinition.addOrReplaceChild("main_spike", CubeListBuilder.create()
                        .texOffs(0, 30).addBox(-5.0F, -12.0F, -5.0F, 10.0F, 12.0F, 10.0F, new CubeDeformation(0.0F))
                        .texOffs(52, 73).addBox(-5.5F, -12.5F, -5.5F, 11.0F, 3.0F, 11.0F, new CubeDeformation(0.05F))
                        .texOffs(0, 0).addBox(-3.5F, -34.0F, -3.5F, 7.0F, 22.0F, 7.0F, new CubeDeformation(0.0F))
                        .texOffs(54, 0).addBox(-1.0F, -35.0F, -4.8F, 2.0F, 24.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(63, 0).addBox(-1.0F, -35.0F, 2.8F, 2.0F, 24.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(72, 0).addBox(-4.8F, -35.0F, -1.0F, 2.0F, 24.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(81, 0).addBox(2.8F, -35.0F, -1.0F, 2.0F, 24.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(41, 30).addBox(-2.0F, -52.0F, -2.0F, 4.0F, 18.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(5, 53).addBox(-0.5F, -50.0F, -3.0F, 1.0F, 16.0F, 2.0F, new CubeDeformation(-0.1F))
                        .texOffs(12, 53).addBox(-0.5F, -50.0F, 1.0F, 1.0F, 16.0F, 2.0F, new CubeDeformation(-0.1F))
                        .texOffs(19, 53).addBox(-3.0F, -50.0F, -0.5F, 2.0F, 16.0F, 1.0F, new CubeDeformation(-0.1F))
                        .texOffs(26, 53).addBox(1.0F, -50.0F, -0.5F, 2.0F, 16.0F, 1.0F, new CubeDeformation(-0.1F))
                        .texOffs(46, 89).addBox(-1.0F, -59.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.15F))
                        .texOffs(100, 89).addBox(-0.5F, -64.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        mainSpike.addOrReplaceChild("tip_diag_r1", CubeListBuilder.create()
                        .texOffs(55, 89).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(95, 30).addBox(-2.0F, 4.0F, -2.0F, 4.0F, 16.0F, 4.0F, new CubeDeformation(-0.2F))
                        .texOffs(29, 0).addBox(-3.0F, 20.5F, -3.0F, 6.0F, 21.0F, 6.0F, new CubeDeformation(0.25F))
                        .texOffs(58, 30).addBox(-4.5F, 43.0F, -4.5F, 9.0F, 11.0F, 9.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0.0F, -54.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        mainSpike.addOrReplaceChild("vein_sw_glow_r1", CubeListBuilder.create().texOffs(0, 53).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 18.0F, 1.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(2.7F, -22.0F, 2.7F, 0.0F, -0.7854F, 0.0F));
        mainSpike.addOrReplaceChild("vein_se_glow_r1", CubeListBuilder.create().texOffs(122, 30).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 18.0F, 1.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(-2.7F, -22.0F, 2.7F, 0.0F, -0.7854F, 0.0F));
        mainSpike.addOrReplaceChild("vein_nw_glow_r1", CubeListBuilder.create().texOffs(117, 30).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 18.0F, 1.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(2.7F, -22.0F, -2.7F, 0.0F, -0.7854F, 0.0F));
        mainSpike.addOrReplaceChild("vein_ne_glow_r1", CubeListBuilder.create().texOffs(112, 30).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 18.0F, 1.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(-2.7F, -22.0F, -2.7F, 0.0F, -0.7854F, 0.0F));

        partdefinition.addOrReplaceChild("flank_north", CubeListBuilder.create()
                        .texOffs(33, 53).addBox(-2.5F, -10.0F, -2.5F, 5.0F, 10.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(97, 73).addBox(-1.5F, -18.5F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.2F))
                        .texOffs(64, 89).addBox(-1.0F, -24.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(26, 89).addBox(-0.5F, -16.0F, 1.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0.0F, 24.0F, -5.0F, 0.4189F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("flank_south", CubeListBuilder.create()
                        .texOffs(54, 53).addBox(-2.5F, -10.0F, -2.5F, 5.0F, 10.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(110, 73).addBox(-1.5F, -18.5F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.2F))
                        .texOffs(73, 89).addBox(-1.0F, -24.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(31, 89).addBox(-0.5F, -16.0F, -2.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0.0F, 24.0F, 5.0F, -0.4189F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("flank_east", CubeListBuilder.create()
                        .texOffs(75, 53).addBox(-2.5F, -10.0F, -2.5F, 5.0F, 10.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 89).addBox(-1.5F, -18.5F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.2F))
                        .texOffs(82, 89).addBox(-1.0F, -24.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(36, 89).addBox(1.0F, -16.0F, -0.5F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(-5.0F, 24.0F, 0.0F, 0.0F, 0.0F, -0.4189F));

        partdefinition.addOrReplaceChild("flank_west", CubeListBuilder.create()
                        .texOffs(96, 53).addBox(-2.5F, -10.0F, -2.5F, 5.0F, 10.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(13, 89).addBox(-1.5F, -18.5F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.2F))
                        .texOffs(91, 89).addBox(-1.0F, -24.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(41, 89).addBox(-2.0F, -16.0F, -0.5F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(5.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.4189F));

        PartDefinition collarShards = partdefinition.addOrReplaceChild("collar_shards", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        collarShards.addOrReplaceChild("shard_sw_r1", CubeListBuilder.create().texOffs(39, 73).addBox(-1.5F, -11.0F, -1.5F, 3.0F, 12.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.5F, 0.0F, 5.5F, -0.4887F, 0.0F, 0.4887F));
        collarShards.addOrReplaceChild("shard_se_r1", CubeListBuilder.create().texOffs(26, 73).addBox(-1.5F, -11.0F, -1.5F, 3.0F, 12.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.5F, 0.0F, 5.5F, -0.4887F, 0.0F, -0.4887F));
        collarShards.addOrReplaceChild("shard_nw_r1", CubeListBuilder.create().texOffs(13, 73).addBox(-1.5F, -11.0F, -1.5F, 3.0F, 12.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.5F, 0.0F, -5.5F, 0.4887F, 0.0F, 0.4887F));
        collarShards.addOrReplaceChild("shard_ne_r1", CubeListBuilder.create().texOffs(0, 73).addBox(-1.5F, -11.0F, -1.5F, 3.0F, 12.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.5F, 0.0F, -5.5F, 0.4887F, 0.0F, -0.4887F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(EarthLanceEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float eruptionProgress = 1.0F;
        if (entity.isErupting()) {
            int ticks = entity.getEruptionTicks();
            if (ticks < 4) {
                eruptionProgress = (float) Math.sin((ticks / 4.0F) * (Math.PI / 2.0));
            } else if (ticks > 20) {
                eruptionProgress = Math.max(0.0F, 1.0F - ((ticks - 20) / 6.0F));
            }
        } else if (entity.isCharging()) {
            eruptionProgress = 0.08F;
        }

        float yOffset = (1.0F - eruptionProgress) * 58.0F;
        this.mainSpike.y = 24.0F + yOffset;
        this.flankNorth.y = 24.0F + yOffset * 0.7F;
        this.flankSouth.y = 24.0F + yOffset * 0.7F;
        this.flankEast.y = 24.0F + yOffset * 0.7F;
        this.flankWest.y = 24.0F + yOffset * 0.7F;
        this.collarShards.y = 24.0F + yOffset * 0.55F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        mainSpike.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        flankNorth.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        flankSouth.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        flankEast.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        flankWest.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        collarShards.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
