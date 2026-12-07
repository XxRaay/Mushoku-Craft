package com.mushokucraft.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mushokucraft.magic.LocalizedRainStorm;
import com.mushokucraft.magic.LocalizedRainTracker;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders localized rain columns, splash particles, and rain sound effects
 * under active localized storm entities (Cumulonimbus and Typhoon).
 */
public final class CumulonimbusRainRenderer {

    private CumulonimbusRainRenderer() {}

    public static void renderRain(
            Minecraft minecraft,
            int ticks,
            float[] rainSizeX,
            float[] rainSizeZ,
            ResourceLocation rainLocation,
            LightTexture lightTexture,
            float partialTick,
            double camX,
            double camY,
            double camZ) {
        ClientLevel level = minecraft.level;
        if (level == null) {
            return;
        }
        List<LocalizedRainStorm> activeStorms = LocalizedRainTracker.getActiveStorms(level);
        if (activeStorms.isEmpty()) {
            return;
        }

        boolean fancy = Minecraft.useFancyGraphics();
        int viewRange = fancy ? 28 : 16;
        int vanillaRange = fancy ? 10 : 5;
        float globalRain = level.getRainLevel(partialTick);

        int camXFloor = Mth.floor(camX);
        int camYFloor = Mth.floor(camY);
        int camZFloor = Mth.floor(camZ);

        List<StormSnapshot> nearbyStorms = collectNearbyStorms(
                activeStorms, partialTick, camX, camZ, viewRange);
        if (nearbyStorms.isEmpty()) {
            return;
        }

        int minX = camXFloor + viewRange;
        int maxX = camXFloor - viewRange;
        int minZ = camZFloor + viewRange;
        int maxZ = camZFloor - viewRange;
        for (StormSnapshot storm : nearbyStorms) {
            int rCeil = Mth.ceil(storm.radius);
            minX = Math.min(minX, Mth.floor(storm.x) - rCeil);
            maxX = Math.max(maxX, Mth.floor(storm.x) + rCeil);
            minZ = Math.min(minZ, Mth.floor(storm.z) - rCeil);
            maxZ = Math.max(maxZ, Mth.floor(storm.z) + rCeil);
        }
        minX = Math.max(minX, camXFloor - viewRange);
        maxX = Math.min(maxX, camXFloor + viewRange);
        minZ = Math.max(minZ, camZFloor - viewRange);
        maxZ = Math.min(maxZ, camZFloor + viewRange);

        if (minX > maxX || minZ > maxZ) {
            return;
        }

        BufferBuilder bufferBuilder = null;
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        int rainTicks = ticks & 131071;

        for (int z = minZ; z <= maxZ; z++) {
            for (int x = minX; x <= maxX; x++) {
                double colX = x + 0.5;
                double colZ = z + 0.5;

                float bestAlpha = 0.0F;
                double bestTopY = Double.NEGATIVE_INFINITY;

                for (StormSnapshot storm : nearbyStorms) {
                    double sdx = colX - storm.x;
                    double sdz = colZ - storm.z;
                    double distSq = sdx * sdx + sdz * sdz;
                    double rSq = storm.radius * storm.radius;
                    if (distSq > rSq) {
                        continue;
                    }
                    float norm = (float) (Math.sqrt(distSq) / storm.radius);
                    float edgeFade = 1.0F;
                    if (norm > 0.72F) {
                        float t = (norm - 0.72F) / 0.28F;
                        edgeFade = Math.max(0.0F, 1.0F - t * t);
                    }
                    float stormAlpha = edgeFade * storm.intensity;
                    if (stormAlpha > bestAlpha) {
                        bestAlpha = stormAlpha;
                    }
                    if (storm.cloudTopY > bestTopY) {
                        bestTopY = storm.cloudTopY;
                    }
                }

                if (bestAlpha <= 0.01F) {
                    continue;
                }

                double cdx = colX - camX;
                double cdz = colZ - camZ;
                double camDist = Math.sqrt(cdx * cdx + cdz * cdz);
                float camNorm = (float) (camDist / (double) viewRange);
                float camFade = camNorm <= 0.75F ? 1.0F : Math.max(0.0F, 1.0F - (camNorm - 0.75F) / 0.25F);
                if (camNorm <= 1.0F) {
                    camFade *= (1.0F - camNorm * camNorm * 0.35F);
                }

                float alpha = bestAlpha * camFade;
                if (alpha <= 0.01F) {
                    continue;
                }

                int groundY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                int yMin = Math.max(groundY, camYFloor - viewRange);
                int yMax = Math.min(Mth.floor(bestTopY), Math.max(groundY, camYFloor + 32));
                if (yMin >= yMax) {
                    continue;
                }

                // Avoid double-brightening columns already rendered by global vanilla rain
                if (globalRain > 0.01F
                        && Math.abs(x - camXFloor) <= vanillaRange
                        && Math.abs(z - camZFloor) <= vanillaRange) {
                    mutablePos.set(x, yMin, z);
                    Biome biome = level.getBiome(mutablePos).value();
                    if (biome.hasPrecipitation() && biome.getPrecipitationAt(mutablePos) == Biome.Precipitation.RAIN) {
                        float vanillaNorm = (float) (camDist / (double) vanillaRange);
                        float vanillaAlpha = ((1.0F - vanillaNorm * vanillaNorm) * 0.5F + 0.5F) * globalRain;
                        alpha = Math.max(0.0F, alpha - vanillaAlpha);
                        if (alpha <= 0.01F) {
                            continue;
                        }
                    }
                }

                if (bufferBuilder == null) {
                    lightTexture.turnOnLightLayer();
                    RenderSystem.disableCull();
                    RenderSystem.enableBlend();
                    RenderSystem.enableDepthTest();
                    RenderSystem.depthMask(Minecraft.useShaderTransparency());
                    RenderSystem.setShader(GameRenderer::getParticleShader);
                    RenderSystem.setShaderTexture(0, rainLocation);
                    bufferBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
                }

                double offsetX;
                double offsetZ;
                int relX = x - camXFloor;
                int relZ = z - camZFloor;
                if (Math.abs(relX) <= 15 && Math.abs(relZ) <= 15) {
                    int idx = (relZ + 16) * 32 + relX + 16;
                    offsetX = (double) rainSizeX[idx] * 0.5;
                    offsetZ = (double) rainSizeZ[idx] * 0.5;
                } else if (camDist > 0.001) {
                    offsetX = -cdz / camDist * 0.5;
                    offsetZ = cdx / camDist * 0.5;
                } else {
                    offsetX = 0.5;
                    offsetZ = 0.0;
                }

                int colHash = x * x * 3121 + x * 45238971 ^ z * z * 418711 + z * 13761;
                RandomSource colRandom = RandomSource.create(colHash);
                int uvPhase = (x * x * 3121 + x * 45238971 + z * z * 418711 + z * 13761) & 0xFF;
                float speed = 3.0F + colRandom.nextFloat();
                float vScroll = (-((float) (rainTicks + uvPhase) + partialTick) / 32.0F * speed) % 32.0F;

                int lightY = Math.max(groundY, camYFloor);
                mutablePos.set(x, lightY, z);
                int lightColor = LevelRenderer.getLightColor(level, mutablePos);

                float x0 = (float) (x - camX - offsetX + 0.5);
                float x1 = (float) (x - camX + offsetX + 0.5);
                float z0 = (float) (z - camZ - offsetZ + 0.5);
                float z1 = (float) (z - camZ + offsetZ + 0.5);
                float fyMin = (float) (yMin - camY);
                float fyMax = (float) (yMax - camY);
                float vTop = yMin * 0.25F + vScroll;
                float vBottom = yMax * 0.25F + vScroll;

                bufferBuilder.addVertex(x0, fyMax, z0).setUv(0.0F, vTop).setColor(1.0F, 1.0F, 1.0F, alpha).setLight(lightColor);
                bufferBuilder.addVertex(x1, fyMax, z1).setUv(1.0F, vTop).setColor(1.0F, 1.0F, 1.0F, alpha).setLight(lightColor);
                bufferBuilder.addVertex(x1, fyMin, z1).setUv(1.0F, vBottom).setColor(1.0F, 1.0F, 1.0F, alpha).setLight(lightColor);
                bufferBuilder.addVertex(x0, fyMin, z0).setUv(0.0F, vBottom).setColor(1.0F, 1.0F, 1.0F, alpha).setLight(lightColor);
            }
        }

        if (bufferBuilder != null) {
            MeshData mesh = bufferBuilder.build();
            if (mesh != null) {
                BufferUploader.drawWithShader(mesh);
            }
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            lightTexture.turnOffLightLayer();
        }
    }

    public static int tickRain(Minecraft minecraft, int ticks, int rainSoundTime, Camera camera) {
        ClientLevel level = minecraft.level;
        if (level == null) {
            return rainSoundTime;
        }
        List<LocalizedRainStorm> activeStorms = LocalizedRainTracker.getActiveStorms(level);
        if (activeStorms.isEmpty()) {
            return rainSoundTime;
        }

        Vec3 camPos = camera.getPosition();
        List<StormSnapshot> nearbyStorms = collectNearbyStorms(
                activeStorms, 1.0F, camPos.x, camPos.z, 12);
        if (nearbyStorms.isEmpty()) {
            return rainSoundTime;
        }

        float maxIntensity = 0.0F;
        for (StormSnapshot storm : nearbyStorms) {
            if (storm.intensity > maxIntensity) {
                maxIntensity = storm.intensity;
            }
        }

        float density = maxIntensity / (Minecraft.useFancyGraphics() ? 1.0F : 2.0F);
        if (density <= 0.0F) {
            return rainSoundTime;
        }

        float globalRain = level.getRainLevel(1.0F);
        RandomSource random = RandomSource.create((long) ticks * 312987231L + 17L);
        BlockPos camBlockPos = BlockPos.containing(camPos);
        BlockPos soundPos = null;

        ParticleStatus particleStatus = minecraft.options.particles().get();
        int count = (int) (100.0F * density * density) / (particleStatus == ParticleStatus.DECREASED ? 2 : 1);

        for (int i = 0; i < count; i++) {
            int rx = random.nextInt(21) - 10;
            int rz = random.nextInt(21) - 10;
            BlockPos hitPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, camBlockPos.offset(rx, 0, rz));
            if (hitPos.getY() <= level.getMinBuildHeight()
                    || hitPos.getY() > camBlockPos.getY() + 10
                    || hitPos.getY() < camBlockPos.getY() - 10) {
                continue;
            }

            if (!isInsideAnySnapshot(nearbyStorms, hitPos.getX() + 0.5, hitPos.getY(), hitPos.getZ() + 0.5)) {
                continue;
            }

            // Skip columns already handled by vanilla tickRain
            if (globalRain > 0.01F) {
                Biome biome = level.getBiome(hitPos).value();
                if (biome.getPrecipitationAt(hitPos) == Biome.Precipitation.RAIN) {
                    continue;
                }
            }

            BlockPos below = hitPos.below();
            soundPos = below;
            if (particleStatus == ParticleStatus.MINIMAL) {
                break;
            }

            double dx = random.nextDouble();
            double dz = random.nextDouble();
            BlockState blockState = level.getBlockState(below);
            FluidState fluidState = level.getFluidState(below);
            VoxelShape shape = blockState.getCollisionShape(level, below);
            double blockTop = shape.max(Direction.Axis.Y, dx, dz);
            double fluidTop = fluidState.getHeight(level, below);
            double surfaceY = Math.max(blockTop, fluidTop);

            ParticleOptions particle = (!fluidState.is(FluidTags.LAVA)
                    && !blockState.is(Blocks.MAGMA_BLOCK)
                    && !CampfireBlock.isLitCampfire(blockState))
                    ? ParticleTypes.RAIN
                    : ParticleTypes.SMOKE;

            level.addParticle(particle, below.getX() + dx, below.getY() + surfaceY, below.getZ() + dz, 0.0, 0.0, 0.0);
        }

        if (soundPos != null && random.nextInt(3) < rainSoundTime++) {
            rainSoundTime = 0;
            if (soundPos.getY() > camBlockPos.getY() + 1
                    && level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, camBlockPos).getY() > Mth.floor((float) camBlockPos.getY())) {
                level.playLocalSound(soundPos, SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.WEATHER, 0.1F, 0.5F, false);
            } else {
                level.playLocalSound(soundPos, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 0.2F, 1.0F, false);
            }
        }
        return rainSoundTime;
    }

    private static List<StormSnapshot> collectNearbyStorms(
            List<LocalizedRainStorm> storms, float partialTick, double camX, double camZ, int extraRange) {
        List<StormSnapshot> nearby = new ArrayList<>(storms.size());
        for (LocalizedRainStorm storm : storms) {
            double sx = Mth.lerp(partialTick, storm.getStormPrevX(), storm.getStormX());
            double sy = Mth.lerp(partialTick, storm.getStormPrevY(), storm.getStormY());
            double sz = Mth.lerp(partialTick, storm.getStormPrevZ(), storm.getStormZ());
            double radius = storm.getRainRadius();
            double maxDist = radius + extraRange;
            double dx = sx - camX;
            double dz = sz - camZ;
            if (dx * dx + dz * dz <= maxDist * maxDist) {
                float intensity = Math.min(1.0F, (storm.getStormTickCount() + partialTick) / 15.0F);
                nearby.add(new StormSnapshot(sx, sz, radius, storm.getCloudRainTopY(sy), intensity));
            }
        }
        return nearby;
    }

    private static boolean isInsideAnySnapshot(List<StormSnapshot> storms, double x, int y, double z) {
        for (StormSnapshot storm : storms) {
            double dx = x - storm.x;
            double dz = z - storm.z;
            if (dx * dx + dz * dz <= storm.radius * storm.radius && y <= storm.cloudTopY) {
                return true;
            }
        }
        return false;
    }

    private record StormSnapshot(double x, double z, double radius, double cloudTopY, float intensity) {}
}
