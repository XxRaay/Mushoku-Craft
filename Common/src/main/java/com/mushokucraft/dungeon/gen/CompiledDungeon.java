package com.mushokucraft.dungeon.gen;

import com.mushokucraft.block.MagicCircleBlock;
import com.mushokucraft.block.dungeon.DungeonFloorPortalBlockEntity;
import com.mushokucraft.block.dungeon.DungeonSealPedestalBlockEntity;
import com.mushokucraft.block.dungeon.DungeonSpawnMarkerBlockEntity;
import com.mushokucraft.block.entity.MagicCircleBlockEntity;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModBlocks;
import com.mushokucraft.magic.circle.MagicCirclePattern;
import com.mushokucraft.magic.circle.MagicCirclePatterns;
import com.mushokucraft.magic.circle.TeleportCircleType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CompiledDungeon {
    public record MarkerSpec(BlockPos pos, String variant, String encounterId, List<String> entityIds, int spawnCount, boolean isBoss, @Nullable BlockPos bossSpawnPos) {}
    public record SealSpec(BlockPos pos, String mode, int floorNumber, @Nullable BlockPos bossMarkerPos, List<BlockPos> gates, List<BlockPos> portals) {}
    public record PortalSpec(BlockPos pos, String role, @Nullable BlockPos targetPos, @Nullable ResourceLocation targetDim, int channelColor) {}
    public record ChestSpec(BlockPos pos, Direction facing, ResourceLocation lootTable) {}
    public record ReturnCircleSpec(BlockPos centerPos, @Nullable BlockPos linkedPos, @Nullable ResourceLocation linkedDim) {}

    private final Map<BlockPos, BlockState> baseBlocks = new LinkedHashMap<>(16384);
    private final Map<BlockPos, BlockState> detailBlocks = new LinkedHashMap<>(2048);
    private final List<MarkerSpec> markers = new ArrayList<>();
    private final List<SealSpec> seals = new ArrayList<>();
    private final List<PortalSpec> portals = new ArrayList<>();
    private final List<ChestSpec> chests = new ArrayList<>();
    private final List<ReturnCircleSpec> returnCircles = new ArrayList<>();
    private final List<BlockPos> columnFills = new ArrayList<>();
    private final List<BoundingBox> protectionBoxes = new ArrayList<>();

    private BoundingBox totalBounds = new BoundingBox(0, 0, 0, 0, 0, 0);
    private BlockPos entrySpawnPos = BlockPos.ZERO;
    private BlockPos bossMarkerPos = BlockPos.ZERO;
    private BlockPos returnCirclePos = BlockPos.ZERO;

    public void setBase(BlockPos pos, BlockState state) {
        BlockPos imm = pos.immutable();
        baseBlocks.put(imm, state);
        detailBlocks.remove(imm);
    }

    public void setBaseIfAirOrEmpty(BlockPos pos, BlockState state) {
        BlockPos imm = pos.immutable();
        if (!baseBlocks.containsKey(imm)) {
            baseBlocks.put(imm, state);
        }
    }

    public boolean isBaseSolid(BlockPos pos) {
        BlockState s = baseBlocks.get(pos);
        return s != null && !s.isAir() && !s.is(Blocks.WATER);
    }

    public void setDetail(BlockPos pos, BlockState state) {
        detailBlocks.put(pos.immutable(), state);
    }

    public void addMarker(MarkerSpec spec) {
        markers.add(spec);
    }

    public void addSeal(SealSpec spec) {
        seals.add(spec);
    }

    public void addPortal(PortalSpec spec) {
        portals.add(spec);
    }

    public void addChest(ChestSpec spec) {
        chests.add(spec);
    }

    public void addReturnCircle(ReturnCircleSpec spec) {
        returnCircles.add(spec);
    }

    public void addColumnFill(BlockPos pos) {
        columnFills.add(pos.immutable());
    }

    public BoundingBox getTotalBounds() {
        return totalBounds;
    }

    public void setTotalBounds(BoundingBox totalBounds) {
        this.totalBounds = totalBounds;
    }

    public void addProtectionBox(BoundingBox box) {
        if (box != null) {
            this.protectionBoxes.add(box);
        }
    }

    public List<BoundingBox> getProtectionBoxes() {
        if (this.protectionBoxes.isEmpty()) {
            return List.of(this.totalBounds);
        }
        return Collections.unmodifiableList(this.protectionBoxes);
    }

    public BlockPos getEntrySpawnPos() {
        return entrySpawnPos;
    }

    public void setEntrySpawnPos(BlockPos entrySpawnPos) {
        this.entrySpawnPos = entrySpawnPos.immutable();
    }

    public BlockPos getBossMarkerPos() {
        return bossMarkerPos;
    }

    public void setBossMarkerPos(BlockPos bossMarkerPos) {
        this.bossMarkerPos = bossMarkerPos.immutable();
    }

    public BlockPos getReturnCirclePos() {
        return returnCirclePos;
    }

    public void setReturnCirclePos(BlockPos returnCirclePos) {
        this.returnCirclePos = returnCirclePos.immutable();
    }

    public void placeAll(ServerLevel level, RandomSource random) {
        int minChunkX = totalBounds.minX() >> 4;
        int maxChunkX = totalBounds.maxX() >> 4;
        int minChunkZ = totalBounds.minZ() >> 4;
        int maxChunkZ = totalBounds.maxZ() >> 4;
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    level.getChunk(cx, cz);
                }
            }
        }
        placeClipped(level, totalBounds, random, Block.UPDATE_CLIENTS);
    }

    public void placeClipped(WorldGenLevel level, BoundingBox clipBox, RandomSource random) {
        placeClipped(level, clipBox, random, Block.UPDATE_CLIENTS);
    }

    public void placeClipped(WorldGenLevel level, BoundingBox clipBox, RandomSource random, int flags) {
        // Pass 1: base architecture
        for (Map.Entry<BlockPos, BlockState> entry : baseBlocks.entrySet()) {
            BlockPos pos = entry.getKey();
            if (clipBox.isInside(pos)) {
                level.setBlock(pos, entry.getValue(), flags);
            }
        }

        // Optional foundation column fills down into terrain
        for (BlockPos fillStart : columnFills) {
            if (!clipBox.isInside(fillStart)) continue;
            BlockPos.MutableBlockPos cursor = fillStart.mutable();
            int minY = level.getMinBuildHeight() + 1;
            int safety = 0;
            while (cursor.getY() > minY && safety++ < 24) {
                BlockState cur = level.getBlockState(cursor);
                if (!cur.isAir() && !cur.canBeReplaced() && cur.getFluidState().isEmpty()) {
                    break;
                }
                level.setBlock(cursor, ModBlocks.BARRIER_LABYRINTH_STONE.get().defaultBlockState(), flags);
                cursor.move(Direction.DOWN);
            }
        }

        // Pass 2: details & mechanisms
        for (Map.Entry<BlockPos, BlockState> entry : detailBlocks.entrySet()) {
            BlockPos pos = entry.getKey();
            if (clipBox.isInside(pos)) {
                level.setBlock(pos, entry.getValue(), flags);
            }
        }

        // Pass 3: configure chests
        for (ChestSpec chest : chests) {
            BlockPos pos = chest.pos();
            if (!clipBox.isInside(pos)) continue;
            BlockState chestState = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, chest.facing());
            level.setBlock(pos, chestState, flags);
            if (level.getBlockEntity(pos) instanceof RandomizableContainer container) {
                ResourceKey<LootTable> lootKey = ResourceKey.create(Registries.LOOT_TABLE, chest.lootTable());
                container.setLootTable(lootKey, random.nextLong());
            }
        }

        // Pass 4: configure spawn markers
        for (MarkerSpec marker : markers) {
            BlockPos pos = marker.pos();
            if (!clipBox.isInside(pos)) continue;
            if (level.getBlockEntity(pos) instanceof DungeonSpawnMarkerBlockEntity be) {
                be.configure(marker.variant(), marker.encounterId(), marker.entityIds(), marker.spawnCount(), 0.0, marker.isBoss(), marker.bossSpawnPos());
            }
        }

        // Pass 5: configure seals
        for (SealSpec seal : seals) {
            BlockPos pos = seal.pos();
            if (!clipBox.isInside(pos)) continue;
            if (level.getBlockEntity(pos) instanceof DungeonSealPedestalBlockEntity be) {
                if ("boss_watch".equals(seal.mode())) {
                    be.configureBossWatch(seal.floorNumber(), seal.bossMarkerPos(), seal.gates(), seal.portals());
                } else {
                    be.configureFloorSeal(seal.floorNumber(), seal.gates(), seal.portals());
                }
            }
        }

        // Pass 6: configure portals
        for (PortalSpec portal : portals) {
            BlockPos pos = portal.pos();
            if (!clipBox.isInside(pos)) continue;
            if (level.getBlockEntity(pos) instanceof DungeonFloorPortalBlockEntity be) {
                be.configure(portal.role(), portal.targetPos(), portal.targetDim(), portal.channelColor());
            }
        }

        // Pass 7: configure 3x3 Return Magic Circles inside Teleportation Labyrinth
        for (ReturnCircleSpec rc : returnCircles) {
            BlockPos center = rc.centerPos();
            for (MagicCircleBlock.CirclePart part : MagicCircleBlock.CirclePart.values()) {
                BlockPos pPos = center.offset(part.getDx(), 0, part.getDz());
                if (!clipBox.isInside(pPos)) continue;
                BlockState pState = ModBlocks.MAGIC_CIRCLE.get().defaultBlockState()
                        .setValue(MagicCircleBlock.SIZE, 3)
                        .setValue(MagicCircleBlock.PART, part)
                        .setValue(MagicCircleBlock.SHEARED, true);
                level.setBlock(pPos, pState, flags);
            }
            if (clipBox.isInside(center) && level.getBlockEntity(center) instanceof MagicCircleBlockEntity be) {
                long seed = level.getSeed();
                MagicCirclePattern pat = MagicCirclePatterns.getPatternForSeed(seed, TeleportCircleType.ID);
                be.setSize(3);
                be.setSheared(true);
                be.setCircleTypeId(TeleportCircleType.ID);
                if (pat != null) {
                    be.setPattern(pat);
                }
                be.setDungeonProtected(true);
                be.setDungeonReturnMode(true);
                if (rc.linkedPos() != null) {
                    be.setLinked(rc.linkedPos(), rc.linkedDim());
                }
                be.setRequiredMana(MushokuConfig.TELEPORT_DUNGEON_ENTRY_MANA.get().floatValue() * 0.5f);
                be.setChanged();
                if (level instanceof ServerLevel sl) {
                    BlockState curState = level.getBlockState(center);
                    sl.sendBlockUpdated(center, curState, curState, Block.UPDATE_ALL);
                }
            }
        }
    }
}
