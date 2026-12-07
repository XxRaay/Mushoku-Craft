package com.mushokucraft.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mushokucraft.block.dungeon.DungeonSpawnMarkerBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class DungeonSpawnMarkerBlockEntityRenderer extends GeoBlockRenderer<DungeonSpawnMarkerBlockEntity> {
    private static final ResourceLocation FALLBACK_TEXTURE = ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/block/teleport_labyrinth_runic_lamp.png");

    public static class MarkerGeoModel extends GeoModel<DungeonSpawnMarkerBlockEntity> {
        private static final ResourceLocation GEO_PRIMARY = ResourceLocation.fromNamespaceAndPath("mushokucraft", "geo/dungeon_spawn_marker.geo.json");
        private static final ResourceLocation GEO_ALT = ResourceLocation.fromNamespaceAndPath("mushokucraft", "geo/block/dungeon_spawn_marker.geo.json");
        private static final ResourceLocation TEX_PRIMARY = ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/block/dungeon_spawn_marker.png");
        private static final ResourceLocation TEX_ALT = ResourceLocation.fromNamespaceAndPath("mushokucraft", "textures/entity/dungeon_spawn_marker.png");
        private static final ResourceLocation ANIM_PRIMARY = ResourceLocation.fromNamespaceAndPath("mushokucraft", "animations/dungeon_spawn_marker.animation.json");
        private static final ResourceLocation ANIM_ALT = ResourceLocation.fromNamespaceAndPath("mushokucraft", "animations/block/dungeon_spawn_marker.animation.json");

        @Override
        public ResourceLocation getModelResource(DungeonSpawnMarkerBlockEntity animatable) {
            if (Minecraft.getInstance().getResourceManager().getResource(GEO_PRIMARY).isPresent()) {
                return GEO_PRIMARY;
            }
            if (Minecraft.getInstance().getResourceManager().getResource(GEO_ALT).isPresent()) {
                return GEO_ALT;
            }
            return GEO_PRIMARY;
        }

        @Override
        public ResourceLocation getTextureResource(DungeonSpawnMarkerBlockEntity animatable) {
            if (Minecraft.getInstance().getResourceManager().getResource(TEX_PRIMARY).isPresent()) {
                return TEX_PRIMARY;
            }
            if (Minecraft.getInstance().getResourceManager().getResource(TEX_ALT).isPresent()) {
                return TEX_ALT;
            }
            return FALLBACK_TEXTURE;
        }

        @Override
        public ResourceLocation getAnimationResource(DungeonSpawnMarkerBlockEntity animatable) {
            if (Minecraft.getInstance().getResourceManager().getResource(ANIM_PRIMARY).isPresent()) {
                return ANIM_PRIMARY;
            }
            if (Minecraft.getInstance().getResourceManager().getResource(ANIM_ALT).isPresent()) {
                return ANIM_ALT;
            }
            return ANIM_PRIMARY;
        }
    }

    public DungeonSpawnMarkerBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new MarkerGeoModel());
    }

    @Override
    public RenderType getRenderType(DungeonSpawnMarkerBlockEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }

    @Override
    public void render(DungeonSpawnMarkerBlockEntity animatable, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Player localPlayer = Minecraft.getInstance().player;
        if (localPlayer != null && animatable.hasTriggered(localPlayer.getUUID())) {
            // Per-player disappearance: hidden only for players who already triggered this marker
            return;
        }

        ResourceLocation modelLoc = getGeoModel().getModelResource(animatable);
        boolean hasGeo = Minecraft.getInstance().getResourceManager().getResource(modelLoc).isPresent();
        if (hasGeo) {
            float scale = animatable.isBoss() ? 1.35f : 1.0f;
            this.scaleWidth = scale;
            this.scaleHeight = scale;
            super.render(animatable, partialTick, poseStack, bufferSource, LightTexture.FULL_BRIGHT, packedOverlay);
        } else {
            renderFallbackCrystal(animatable, poseStack, bufferSource);
        }
    }

    private void renderFallbackCrystal(DungeonSpawnMarkerBlockEntity animatable, PoseStack poseStack, MultiBufferSource bufferSource) {
        long time = System.currentTimeMillis();
        float bob = (float) Math.sin(time / 420.0) * 0.08f;
        float rot = (float) ((time / 20.0) % 360.0);
        boolean isBarrier = animatable.getMarkerVariant().contains("barrier");
        float s = animatable.isBoss() ? 0.42f : 0.28f;

        int r = isBarrier ? 80 : 205;
        int g = isBarrier ? 240 : 120;
        int b = isBarrier ? 225 : 255;
        if (animatable.isBoss()) {
            r = Math.min(255, r + 45);
            g = Math.max(160, g);
        }

        poseStack.pushPose();
        poseStack.translate(0.5, 0.75 + bob, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(rot));
        VertexConsumer vc = bufferSource.getBuffer(RenderType.entityTranslucent(FALLBACK_TEXTURE));
        PoseStack.Pose pose = poseStack.last();

        float h = s * 1.6f;
        addTriQuad(vc, pose, 0, h, 0, -s, 0, -s, s, 0, -s, r, g, b, 220);
        addTriQuad(vc, pose, 0, h, 0, s, 0, -s, s, 0, s, r, g, b, 220);
        addTriQuad(vc, pose, 0, h, 0, s, 0, s, -s, 0, s, r, g, b, 220);
        addTriQuad(vc, pose, 0, h, 0, -s, 0, s, -s, 0, -s, r, g, b, 220);

        addTriQuad(vc, pose, 0, -h, 0, s, 0, -s, -s, 0, -s, r, g, b, 220);
        addTriQuad(vc, pose, 0, -h, 0, s, 0, s, s, 0, -s, r, g, b, 220);
        addTriQuad(vc, pose, 0, -h, 0, -s, 0, s, s, 0, s, r, g, b, 220);
        addTriQuad(vc, pose, 0, -h, 0, -s, 0, -s, -s, 0, s, r, g, b, 220);
        poseStack.popPose();
    }

    private static void addTriQuad(VertexConsumer vc, PoseStack.Pose pose,
                                   float x0, float y0, float z0,
                                   float x1, float y1, float z1,
                                   float x2, float y2, float z2,
                                   int r, int g, int b, int a) {
        vc.addVertex(pose, x0, y0, z0).setColor(r, g, b, a).setUv(0.5f, 0.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0f, 1.0f, 0.0f);
        vc.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setUv(0.0f, 1.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0f, 1.0f, 0.0f);
        vc.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setUv(1.0f, 1.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0f, 1.0f, 0.0f);
        vc.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setUv(1.0f, 1.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0f, 1.0f, 0.0f);
    }
}
