package com.mushokucraft.worldgen.structure;

import com.mushokucraft.dungeon.DungeonManager;
import com.mushokucraft.dungeon.DungeonSavedData;
import com.mushokucraft.dungeon.gen.CompiledDungeon;
import com.mushokucraft.init.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class BarrierLabyrinthPiece extends StructurePiece {
    private final int originX;
    private final int originZ;
    private final int surfaceY;
    private final int minWorldY;
    private final long dungeonSeed;

    public BarrierLabyrinthPiece(int originX, int originZ, int surfaceY, int minWorldY, long dungeonSeed) {
        super(ModStructures.BARRIER_LABYRINTH_PIECE.get(), 0,
                DungeonManager.getOrCompileBarrierLabyrinth(originX, originZ, surfaceY, minWorldY, dungeonSeed).getTotalBounds());
        this.originX = originX;
        this.originZ = originZ;
        this.surfaceY = surfaceY;
        this.minWorldY = minWorldY;
        this.dungeonSeed = dungeonSeed;
    }

    public BarrierLabyrinthPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ModStructures.BARRIER_LABYRINTH_PIECE.get(), tag);
        this.originX = tag.getInt("OX");
        this.originZ = tag.getInt("OZ");
        this.surfaceY = tag.getInt("SY");
        this.minWorldY = tag.getInt("MY");
        this.dungeonSeed = tag.getLong("DSeed");
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OX", originX);
        tag.putInt("OZ", originZ);
        tag.putInt("SY", surfaceY);
        tag.putInt("MY", minWorldY);
        tag.putLong("DSeed", dungeonSeed);
    }

    public boolean isProtectedAt(BlockPos pos) {
        if (!this.boundingBox.isInside(pos)) {
            return false;
        }
        CompiledDungeon compiled = DungeonManager.getOrCompileBarrierLabyrinth(originX, originZ, surfaceY, minWorldY, dungeonSeed);
        for (BoundingBox box : compiled.getProtectionBoxes()) {
            if (box.isInside(pos)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        CompiledDungeon compiled = DungeonManager.getOrCompileBarrierLabyrinth(originX, originZ, surfaceY, minWorldY, dungeonSeed);
        compiled.placeClipped(level, chunkBox, random);

        BlockPos anchor = new BlockPos(originX + 5, surfaceY, originZ + 5);
        if (chunkBox.isInside(anchor)) {
            DungeonSavedData.queueWorldgenRegistration(
                    level.getLevel().dimension(),
                    "barrier",
                    compiled.getTotalBounds(),
                    compiled.getProtectionBoxes(),
                    compiled.getEntrySpawnPos(),
                    dungeonSeed
            );
        }
    }
}
