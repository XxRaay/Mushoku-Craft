package com.mushokucraft.dungeon;

import com.mushokucraft.block.MagicCircleBlock;
import com.mushokucraft.block.dungeon.DungeonSpawnMarkerBlockEntity;
import com.mushokucraft.block.entity.MagicCircleBlockEntity;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.dungeon.gen.CompiledDungeon;
import com.mushokucraft.dungeon.gen.DungeonRoomBuilder;
import com.mushokucraft.init.ModBlocks;
import com.mushokucraft.magic.circle.MagicCirclePattern;
import com.mushokucraft.magic.circle.MagicCirclePatterns;
import com.mushokucraft.magic.circle.TeleportCircleType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DungeonManager {
    public static final ResourceLocation TELEPORT_DIM_ID = ResourceLocation.fromNamespaceAndPath("mushokucraft", "teleportation_labyrinth");
    public static final ResourceKey<Level> TELEPORT_DIM_KEY = ResourceKey.create(Registries.DIMENSION, TELEPORT_DIM_ID);

    private static final int TELEPORT_INSTANCE_SPACING = 512;
    private static final int MAX_COMPILED_CACHE = 8;

    private record CacheKey(int originX, int originZ, int surfaceY, long seed) {}

    private static final Map<CacheKey, CompiledDungeon> BARRIER_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<CacheKey, CompiledDungeon> eldest) {
                    return size() > MAX_COMPILED_CACHE;
                }
            }
    );

    public static CompiledDungeon getOrCompileBarrierLabyrinth(int originX, int originZ, int surfaceY, int minWorldY, long seed) {
        CacheKey key = new CacheKey(originX, originZ, surfaceY, seed);
        synchronized (BARRIER_CACHE) {
            CompiledDungeon cached = BARRIER_CACHE.get(key);
            if (cached != null) return cached;
        }
        BlockPos surfaceReturnPos = new BlockPos(originX + 5, surfaceY, originZ + 11);
        CompiledDungeon built = DungeonRoomBuilder.build(DungeonType.BARRIER, originX, originZ, surfaceY, minWorldY, seed, surfaceReturnPos, Level.OVERWORLD.location());
        synchronized (BARRIER_CACHE) {
            BARRIER_CACHE.put(key, built);
        }
        return built;
    }

    public static boolean activateEntranceCircle(ServerLevel originLevel, BlockPos originPos, MagicCircleBlockEntity circleBE, @Nullable Player triggerPlayer) {
        ServerLevel destLevel = originLevel.getServer().getLevel(TELEPORT_DIM_KEY);
        if (destLevel == null) {
            if (triggerPlayer != null) {
                triggerPlayer.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_dimension_missing"), true);
            }
            return false;
        }

        BlockPos destCirclePos = circleBE.getLinkedPos();
        if (destCirclePos == null || !TELEPORT_DIM_ID.equals(circleBE.getLinkedDim())) {
            BlockPos cached = DungeonSavedData.get(originLevel).getEntranceLink(originPos);
            if (cached != null) {
                destCirclePos = cached;
                circleBE.setLinked(destCirclePos, TELEPORT_DIM_ID);
            } else {
                destCirclePos = generateTeleportLabyrinthInstance(destLevel, originLevel, originPos, circleBE.getDungeonSeedOffset());
                circleBE.setLinked(destCirclePos, TELEPORT_DIM_ID);
                DungeonSavedData.get(originLevel).setEntranceLink(originPos, destCirclePos);
            }
        }

        // Ensure destination chunk & return circle exist
        if (!destLevel.hasChunk(destCirclePos.getX() >> 4, destCirclePos.getZ() >> 4)) {
            destLevel.getChunk(destCirclePos.getX() >> 4, destCirclePos.getZ() >> 4);
        }

        double halfSize = 1.5;
        double origX = originPos.getX() + 0.5;
        double origY = originPos.getY() + 0.05;
        double origZ = originPos.getZ() + 0.5;

        double destX = destCirclePos.getX() + 0.5;
        double destY = destCirclePos.getY() + 0.1;
        double destZ = destCirclePos.getZ() + 0.5;

        originLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, origX, origY + 0.5, origZ, 80, halfSize, 0.5, halfSize, 0.3);
        originLevel.sendParticles(ParticleTypes.END_ROD, origX, origY + 0.8, origZ, 30, halfSize, 0.4, halfSize, 0.1);
        originLevel.playSound(null, originPos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0f, 1.2f);

        AABB box = new AABB(origX - halfSize, originPos.getY(), origZ - halfSize,
                origX + halfSize, originPos.getY() + 2.0, origZ + halfSize);
        List<Entity> standing = originLevel.getEntities((Entity) null, box, e -> e.isAlive() && !(e instanceof ItemEntity));
        Set<Entity> toTeleport = new LinkedHashSet<>();
        for (Entity e : standing) {
            toTeleport.add(e.getRootVehicle());
        }
        if (triggerPlayer != null) {
            toTeleport.add(triggerPlayer.getRootVehicle());
        }

        for (Entity entity : toTeleport) {
            double relX = Math.max(-halfSize, Math.min(halfSize, entity.getX() - origX));
            double relZ = Math.max(-halfSize, Math.min(halfSize, entity.getZ() - origZ));
            double tx = destX + relX;
            double ty = destY;
            double tz = destZ + relZ;

            if (entity instanceof ServerPlayer sp) {
                sp.teleportTo(destLevel, tx, ty, tz, sp.getYRot(), sp.getXRot());
                sp.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_entered_teleport"), true);
            } else {
                entity.changeDimension(new DimensionTransition(
                        destLevel,
                        new Vec3(tx, ty, tz),
                        entity.getDeltaMovement(),
                        entity.getYRot(),
                        entity.getXRot(),
                        DimensionTransition.DO_NOTHING
                ));
            }
            entity.fallDistance = 0.0f;
            entity.resetFallDistance();
        }

        destLevel.sendParticles(ParticleTypes.PORTAL, destX, destY + 0.5, destZ, 80, halfSize, 0.5, halfSize, 0.25);
        destLevel.playSound(null, destCirclePos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.2f, 1.0f);
        return true;
    }

    public static boolean activateReturnCircle(ServerLevel originLevel, BlockPos originPos, MagicCircleBlockEntity circleBE, @Nullable Player triggerPlayer) {
        ServerLevel destLevel = originLevel.getServer().overworld();
        if (circleBE.getLinkedDim() != null) {
            ServerLevel linkedLevel = originLevel.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, circleBE.getLinkedDim()));
            if (linkedLevel != null) {
                destLevel = linkedLevel;
            }
        }
        if (destLevel == null) return false;

        BlockPos targetPos = circleBE.getLinkedPos();
        if (targetPos == null) {
            targetPos = destLevel.getSharedSpawnPos();
        }
        if (!destLevel.hasChunk(targetPos.getX() >> 4, targetPos.getZ() >> 4)) {
            destLevel.getChunk(targetPos.getX() >> 4, targetPos.getZ() >> 4);
        }
        targetPos = findSafeLandingPos(destLevel, targetPos);

        double halfSize = 1.5;
        double origX = originPos.getX() + 0.5;
        double origY = originPos.getY() + 0.05;
        double origZ = originPos.getZ() + 0.5;

        double destX = targetPos.getX() + 0.5;
        double destY = targetPos.getY() + 0.1;
        double destZ = targetPos.getZ() + 0.5;

        originLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, origX, origY + 0.5, origZ, 80, halfSize, 0.5, halfSize, 0.3);
        originLevel.sendParticles(ParticleTypes.END_ROD, origX, origY + 0.8, origZ, 30, halfSize, 0.4, halfSize, 0.1);
        originLevel.playSound(null, originPos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0f, 1.2f);

        AABB box = new AABB(origX - halfSize, originPos.getY(), origZ - halfSize,
                origX + halfSize, originPos.getY() + 2.0, origZ + halfSize);
        List<Entity> standing = originLevel.getEntities((Entity) null, box, e -> e.isAlive() && !(e instanceof ItemEntity));
        Set<Entity> toTeleport = new LinkedHashSet<>();
        for (Entity e : standing) {
            toTeleport.add(e.getRootVehicle());
        }
        if (triggerPlayer != null) {
            toTeleport.add(triggerPlayer.getRootVehicle());
        }

        for (Entity entity : toTeleport) {
            double relX = Math.max(-halfSize, Math.min(halfSize, entity.getX() - origX));
            double relZ = Math.max(-halfSize, Math.min(halfSize, entity.getZ() - origZ));
            double tx = destX + relX;
            double ty = destY;
            double tz = destZ + relZ;

            if (destLevel == originLevel) {
                entity.teleportTo(tx, ty, tz);
            } else if (entity instanceof ServerPlayer sp) {
                sp.teleportTo(destLevel, tx, ty, tz, sp.getYRot(), sp.getXRot());
                sp.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_portal_returned_surface"), true);
            } else {
                entity.changeDimension(new DimensionTransition(
                        destLevel,
                        new Vec3(tx, ty, tz),
                        entity.getDeltaMovement(),
                        entity.getYRot(),
                        entity.getXRot(),
                        DimensionTransition.DO_NOTHING
                ));
            }
            entity.fallDistance = 0.0f;
            entity.resetFallDistance();
        }

        destLevel.sendParticles(ParticleTypes.PORTAL, destX, destY + 0.5, destZ, 80, halfSize, 0.5, halfSize, 0.25);
        destLevel.playSound(null, targetPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.2f, 1.0f);
        return true;
    }

    public static BlockPos findSafeLandingPos(ServerLevel level, BlockPos candidate) {
        if (level.getBlockEntity(candidate) instanceof MagicCircleBlockEntity) {
            return candidate;
        }
        int minY = level.getMinBuildHeight() + 1;
        int maxY = level.getMaxBuildHeight() - 3;
        int baseY = Math.max(minY, Math.min(maxY, candidate.getY()));
        for (int dy = 0; dy <= 16; dy++) {
            BlockPos p = new BlockPos(candidate.getX(), Math.min(maxY, baseY + dy), candidate.getZ());
            if (level.getBlockState(p).getCollisionShape(level, p).isEmpty()
                    && level.getBlockState(p).getFluidState().isEmpty()
                    && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()
                    && level.getBlockState(p.above()).getFluidState().isEmpty()
                    && !level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) {
                return p;
            }
        }
        int hmY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, candidate.getX(), candidate.getZ());
        return new BlockPos(candidate.getX(), Math.max(minY, Math.min(maxY, hmY)), candidate.getZ());
    }

    public static BlockPos generateTeleportLabyrinthInstance(ServerLevel teleportDim, ServerLevel overworld, BlockPos returnTargetPos, long seedOffset) {
        DungeonSavedData dimData = DungeonSavedData.get(teleportDim);
        int slot = dimData.allocateNextTeleportSlot();
        int gridX = (slot % 16) * TELEPORT_INSTANCE_SPACING;
        int gridZ = (slot / 16) * TELEPORT_INSTANCE_SPACING;
        long seed = overworld.getSeed() ^ seedOffset ^ ((long) slot * 0x9E3779B97F4A7C15L);

        CompiledDungeon compiled = DungeonRoomBuilder.build(
                DungeonType.TELEPORTATION,
                gridX,
                gridZ,
                130,
                teleportDim.getMinBuildHeight(),
                seed,
                returnTargetPos,
                overworld.dimension().location()
        );
        compiled.placeAll(teleportDim, teleportDim.getRandom());
        dimData.registerDungeonBounds("teleportation", compiled.getTotalBounds(), compiled.getProtectionBoxes(), compiled.getEntrySpawnPos(), seed);
        return compiled.getReturnCirclePos();
    }

    public static boolean enterNewTeleportLabyrinth(ServerPlayer player) {
        ServerLevel originLevel = player.serverLevel();
        ServerLevel destLevel = originLevel.getServer().getLevel(TELEPORT_DIM_KEY);
        if (destLevel == null) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_dimension_missing"), false);
            return false;
        }
        BlockPos returnPos = originLevel.getSharedSpawnPos();
        BlockPos entry = generateTeleportLabyrinthInstance(destLevel, originLevel, returnPos, System.nanoTime());
        player.teleportTo(destLevel, entry.getX() + 0.5, entry.getY() + 0.15, entry.getZ() + 0.5, player.getYRot(), player.getXRot());
        player.fallDistance = 0.0f;
        player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_entered_teleport"), true);
        return true;
    }

    public static BlockPos spawnBarrierLabyrinthAt(ServerLevel level, BlockPos centerPos) {
        if (centerPos.getY() < level.getMinBuildHeight() + 48) {
            return null;
        }
        int originX = centerPos.getX() - 5;
        int originZ = centerPos.getZ() - 5;
        int surfaceY = centerPos.getY();
        long seed = level.getSeed() ^ centerPos.asLong();
        BlockPos surfaceReturnPos = new BlockPos(originX + 5, surfaceY, originZ + 11);

        CompiledDungeon compiled = DungeonRoomBuilder.build(
                DungeonType.BARRIER,
                originX,
                originZ,
                surfaceY,
                level.getMinBuildHeight(),
                seed,
                surfaceReturnPos,
                level.dimension().location()
        );
        compiled.placeAll(level, level.getRandom());
        DungeonSavedData.get(level).registerDungeonBounds("barrier", compiled.getTotalBounds(), compiled.getProtectionBoxes(), compiled.getEntrySpawnPos(), seed);
        return compiled.getEntrySpawnPos();
    }

    public static void buildTeleportationRuins(WorldGenLevel level, BoundingBox clipBox, BlockPos centerSurface, RandomSource random, int flags) {
        BlockState stone = ModBlocks.TELEPORT_LABYRINTH_STONE.get().defaultBlockState();
        BlockState bricks = ModBlocks.TELEPORT_LABYRINTH_BRICKS.get().defaultBlockState();
        BlockState tile = ModBlocks.TELEPORT_LABYRINTH_FLOOR_TILE.get().defaultBlockState();
        BlockState pillar = ModBlocks.TELEPORT_LABYRINTH_PILLAR.get().defaultBlockState().setValue(com.mushokucraft.block.dungeon.DungeonPillarBlock.AXIS, Direction.Axis.Y);
        BlockState lamp = ModBlocks.TELEPORT_LABYRINTH_RUNIC_LAMP.get().defaultBlockState();

        int cx = centerSurface.getX();
        int cy = centerSurface.getY();
        int cz = centerSurface.getZ();

        // Stepped circular ancient stone plinth (radius 7) with deep foundation columns
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > 7.4) continue;

                int wx = cx + dx;
                int wz = cz + dz;

                // Clear air above ruins plinth
                for (int dy = 1; dy <= 9; dy++) {
                    BlockPos airPos = new BlockPos(wx, cy + dy, wz);
                    if (clipBox.isInside(airPos)) {
                        level.setBlock(airPos, Blocks.AIR.defaultBlockState(), flags);
                    }
                }

                // Foundation plinth
                for (int dy = -2; dy <= 0; dy++) {
                    BlockPos basePos = new BlockPos(wx, cy + dy, wz);
                    if (clipBox.isInside(basePos)) {
                        BlockState s = (dy == 0) ? (dist <= 3.2 ? tile : (dist >= 6.0 ? stone : bricks)) : stone;
                        level.setBlock(basePos, s, flags);
                    }
                }
                if (clipBox.isInside(new BlockPos(wx, cy - 3, wz))) {
                    BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(wx, cy - 3, wz);
                    int minY = level.getMinBuildHeight() + 1;
                    int safety = 0;
                    while (cursor.getY() > minY && safety++ < 20) {
                        BlockState existing = level.getBlockState(cursor);
                        if (!existing.isAir() && !existing.canBeReplaced() && existing.getFluidState().isEmpty()) break;
                        level.setBlock(cursor, stone, flags);
                        cursor.move(Direction.DOWN);
                    }
                }
            }
        }

        // Raised inner altar dais (5x5 at y = cy + 1)
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos p = new BlockPos(cx + dx, cy + 1, cz + dz);
                if (clipBox.isInside(p)) {
                    boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                    level.setBlock(p, edge ? bricks : tile, flags);
                }
            }
        }

        // 8 Ruined Astral Pillars around the perimeter (varying heights for ancient ruined silhouette)
        int[][] pillarCoords = {{-5, -3}, {-5, 3}, {5, -3}, {5, 3}, {-3, -5}, {3, -5}, {-3, 5}, {3, 5}};
        int[] heights = {5, 4, 6, 3, 5, 4, 3, 6};
        for (int i = 0; i < pillarCoords.length; i++) {
            int px = cx + pillarCoords[i][0];
            int pz = cz + pillarCoords[i][1];
            int h = heights[i];
            for (int dy = 1; dy <= h; dy++) {
                BlockPos pp = new BlockPos(px, cy + dy, pz);
                if (clipBox.isInside(pp)) {
                    level.setBlock(pp, (dy == 3) ? lamp : (dy == h && random.nextFloat() < 0.5f ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : pillar), flags);
                }
            }
            // Occasional amethyst cluster topping a broken pillar
            if (h <= 4 && clipBox.isInside(new BlockPos(px, cy + h + 1, pz))) {
                level.setBlock(new BlockPos(px, cy + h + 1, pz), Blocks.AMETHYST_CLUSTER.defaultBlockState(), flags);
            }
        }

        // Small weathered ruins supply cache chest on North edge
        BlockPos chestPos = new BlockPos(cx, cy + 1, cz - 5);
        if (clipBox.isInside(chestPos)) {
            level.setBlock(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), flags);
            if (level.getBlockEntity(chestPos) instanceof RandomizableContainer rc) {
                ResourceKey<LootTable> loot = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("mushokucraft", "chests/teleport_ruins_cache"));
                rc.setLootTable(loot, random.nextLong());
            }
        }

        // Pre-linked 3x3 Entrance Magic Circle on the raised altar dais (cy + 2)
        BlockPos circleCenter = new BlockPos(cx, cy + 2, cz);
        for (MagicCircleBlock.CirclePart part : MagicCircleBlock.CirclePart.values()) {
            BlockPos pPos = circleCenter.offset(part.getDx(), 0, part.getDz());
            if (!clipBox.isInside(pPos)) continue;
            BlockState cState = ModBlocks.MAGIC_CIRCLE.get().defaultBlockState()
                    .setValue(MagicCircleBlock.SIZE, 3)
                    .setValue(MagicCircleBlock.PART, part)
                    .setValue(MagicCircleBlock.SHEARED, true);
            level.setBlock(pPos, cState, flags);
        }
        if (clipBox.isInside(circleCenter) && level.getBlockEntity(circleCenter) instanceof MagicCircleBlockEntity be) {
            long seed = level.getSeed();
            MagicCirclePattern pat = MagicCirclePatterns.getPatternForSeed(seed, TeleportCircleType.ID);
            be.setSize(3);
            be.setSheared(true);
            be.setCircleTypeId(TeleportCircleType.ID);
            if (pat != null) {
                be.setPattern(pat);
            }
            be.setDungeonEntranceMode(true);
            be.setDungeonProtected(true);
            be.setDungeonSeedOffset(circleCenter.asLong() ^ seed);
            be.setRequiredMana(MushokuConfig.TELEPORT_DUNGEON_ENTRY_MANA.get().floatValue());
            be.setChanged();
            if (level instanceof ServerLevel sl) {
                BlockState curState = level.getBlockState(circleCenter);
                sl.sendBlockUpdated(circleCenter, curState, curState, Block.UPDATE_ALL);
            }
        }
    }

    public static BlockPos spawnTeleportRuinsAt(ServerLevel level, BlockPos centerSurface) {
        BoundingBox box = new BoundingBox(
                centerSurface.getX() - 8, centerSurface.getY() - 5, centerSurface.getZ() - 8,
                centerSurface.getX() + 8, centerSurface.getY() + 9, centerSurface.getZ() + 8
        );
        buildTeleportationRuins(level, box, centerSurface, level.getRandom(), Block.UPDATE_CLIENTS);
        DungeonSavedData.get(level).registerDungeonBounds("teleport_ruins", box, centerSurface, level.getSeed() ^ centerSurface.asLong());
        return centerSurface.above(2);
    }

    public static int resetMarkersNearby(ServerLevel level, BlockPos center, double radius) {
        int resetCount = 0;
        int minChunkX = (int) Math.floor((center.getX() - radius) / 16.0);
        int maxChunkX = (int) Math.floor((center.getX() + radius) / 16.0);
        int minChunkZ = (int) Math.floor((center.getZ() - radius) / 16.0);
        int maxChunkZ = (int) Math.floor((center.getZ() + radius) / 16.0);
        double rSq = radius * radius;

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                var chunk = level.getChunk(cx, cz);
                for (var entry : chunk.getBlockEntities().entrySet()) {
                    if (entry.getValue() instanceof DungeonSpawnMarkerBlockEntity marker) {
                        if (entry.getKey().distSqr(center) <= rSq) {
                            marker.resetTriggeredPlayers();
                            resetCount++;
                        }
                    }
                }
            }
        }
        return resetCount;
    }
}
