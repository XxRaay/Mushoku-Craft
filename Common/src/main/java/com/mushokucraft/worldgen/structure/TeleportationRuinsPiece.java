package com.mushokucraft.worldgen.structure;

import com.mushokucraft.dungeon.DungeonManager;
import com.mushokucraft.dungeon.DungeonSavedData;
import com.mushokucraft.init.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class TeleportationRuinsPiece extends StructurePiece {
    private final BlockPos centerSurface;

    public TeleportationRuinsPiece(BlockPos centerSurface) {
        super(ModStructures.TELEPORTATION_RUINS_PIECE.get(), 0, makeBounds(centerSurface));
        this.centerSurface = centerSurface.immutable();
    }

    public TeleportationRuinsPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ModStructures.TELEPORTATION_RUINS_PIECE.get(), tag);
        this.centerSurface = new BlockPos(tag.getInt("CX"), tag.getInt("CY"), tag.getInt("CZ"));
    }

    private static BoundingBox makeBounds(BlockPos center) {
        return new BoundingBox(
                center.getX() - 8, center.getY() - 12, center.getZ() - 8,
                center.getX() + 8, center.getY() + 10, center.getZ() + 8
        );
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CX", centerSurface.getX());
        tag.putInt("CY", centerSurface.getY());
        tag.putInt("CZ", centerSurface.getZ());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        DungeonManager.buildTeleportationRuins(level, chunkBox, this.centerSurface, random, Block.UPDATE_CLIENTS);

        if (chunkBox.isInside(this.centerSurface)) {
            DungeonSavedData.queueWorldgenRegistration(
                    level.getLevel().dimension(),
                    "teleport_ruins",
                    this.boundingBox,
                    this.centerSurface,
                    level.getSeed() ^ this.centerSurface.asLong()
            );
        }
    }
}
