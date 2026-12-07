package com.mushokucraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mushokucraft.alchemy.cauldron.ClientCauldronState;
import com.mushokucraft.alchemy.plant.AlchemyPlant;
import com.mushokucraft.alchemy.plant.AlchemyPlants;
import com.mushokucraft.alchemy.plant.HeatLevel;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Renders added alchemy flowers floating and bobbing on the water surface of active cauldrons.
 */
public class CauldronWorldRenderer {

    public static void render(
            Minecraft mc,
            DeltaTracker deltaTracker,
            Camera camera,
            Matrix4f frustumMatrix,
            MultiBufferSource.BufferSource bufferSource
    ) {
        ClientLevel level = mc.level;
        if (level == null) return;

        Map<BlockPos, ClientCauldronState.CauldronInfo> cauldrons = ClientCauldronState.getAll();
        if (cauldrons.isEmpty()) return;

        Vec3 camPos = camera.getPosition();
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        float time = (level.getGameTime() + partialTick) * 0.05f;

        PoseStack poseStack = new PoseStack();

        boolean renderedAny = false;

        for (Map.Entry<BlockPos, ClientCauldronState.CauldronInfo> entry : cauldrons.entrySet()) {
            BlockPos pos = entry.getKey();
            ClientCauldronState.CauldronInfo info = entry.getValue();

            if (info.ingredients.isEmpty() || info.isRuined || info.isBrewed) {
                continue;
            }
            if (pos.distToCenterSqr(camPos.x, camPos.y, camPos.z) > 48.0 * 48.0) {
                continue;
            }

            BlockState state = level.getBlockState(pos);
            if (!state.is(Blocks.WATER_CAULDRON)) {
                continue;
            }

            int waterLevel = state.getValue(LayeredCauldronBlock.LEVEL);
            double waterY = pos.getY() + (6.0 + waterLevel * 3.0) / 16.0;
            int light = LevelRenderer.getLightColor(level, pos.above());
            HeatLevel heat = HeatLevel.fromBlockState(level.getBlockState(pos.below()));
            float spinSpeed = heat == HeatLevel.LAVA ? 1.1f : (heat == HeatLevel.SOUL_FIRE ? 0.8f : 0.45f);
            float bobAmp = heat == HeatLevel.LAVA ? 0.022f : 0.012f;

            int count = info.ingredients.size();
            double radius = count == 1 ? 0.0 : 0.145;

            for (int i = 0; i < count; i++) {
                ResourceLocation plantId = info.ingredients.get(i);
                AlchemyPlant plant = AlchemyPlants.getById(plantId);
                if (plant == null) continue;

                ItemStack stack = plant.createItemStack();
                double angle = time * spinSpeed + (i * (Math.PI * 2.0 / count));
                double fx = pos.getX() + 0.5 + Math.cos(angle) * radius;
                double fz = pos.getZ() + 0.5 + Math.sin(angle) * radius;
                double fy = waterY + Math.sin(time * 2.4 + i * 2.1) * bobAmp + 0.025;

                poseStack.pushPose();
                poseStack.translate(fx - camPos.x, fy - camPos.y, fz - camPos.z);
                poseStack.mulPose(Axis.YP.rotation((float) (-angle + i * 1.1f)));
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
                poseStack.scale(0.55f, 0.55f, 0.55f);

                mc.getItemRenderer().renderStatic(
                        stack,
                        ItemDisplayContext.FIXED,
                        light,
                        OverlayTexture.NO_OVERLAY,
                        poseStack,
                        bufferSource,
                        level,
                        0
                );
                poseStack.popPose();
                renderedAny = true;
            }
        }

        if (renderedAny) {
            bufferSource.endBatch();
        }
    }
}
