package com.mushokucraft.worldgen.structure;

import com.mojang.serialization.MapCodec;
import com.mushokucraft.init.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

public class BarrierLabyrinthStructure extends Structure {
    public static final MapCodec<BarrierLabyrinthStructure> CODEC = simpleCodec(BarrierLabyrinthStructure::new);

    public BarrierLabyrinthStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        int cx = chunkPos.getMiddleBlockX();
        int cz = chunkPos.getMiddleBlockZ();

        int hCenter = context.chunkGenerator().getFirstOccupiedHeight(cx, cz, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int hNW = context.chunkGenerator().getFirstOccupiedHeight(cx - 6, cz - 6, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int hNE = context.chunkGenerator().getFirstOccupiedHeight(cx + 6, cz - 6, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int hSW = context.chunkGenerator().getFirstOccupiedHeight(cx - 6, cz + 9, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int hSE = context.chunkGenerator().getFirstOccupiedHeight(cx + 6, cz + 9, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());

        int minH = Math.min(hCenter, Math.min(Math.min(hNW, hNE), Math.min(hSW, hSE)));
        int maxH = Math.max(hCenter, Math.max(Math.max(hNW, hNE), Math.max(hSW, hSE)));
        int surfaceY = minH;
        int minY = context.heightAccessor().getMinBuildHeight();

        if (minH < context.chunkGenerator().getSeaLevel() + 2 || surfaceY < minY + 72 || (maxH - minH) > 5) {
            return Optional.empty();
        }

        int originX = cx - 5;
        int originZ = cz - 5;
        long seed = context.seed() ^ ((long) cx * 341873128712L) ^ ((long) cz * 132897987541L);

        BlockPos anchor = new BlockPos(cx, surfaceY, cz);
        return Optional.of(new GenerationStub(anchor, builder ->
                builder.addPiece(new BarrierLabyrinthPiece(originX, originZ, surfaceY, minY, seed))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.BARRIER_LABYRINTH.get();
    }
}
