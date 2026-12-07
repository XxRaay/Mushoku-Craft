package com.mushokucraft.worldgen.structure;

import com.mojang.serialization.MapCodec;
import com.mushokucraft.init.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

public class TeleportationRuinsStructure extends Structure {
    public static final MapCodec<TeleportationRuinsStructure> CODEC = simpleCodec(TeleportationRuinsStructure::new);

    public TeleportationRuinsStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        int cx = chunkPos.getMiddleBlockX();
        int cz = chunkPos.getMiddleBlockZ();

        int hCenter = context.chunkGenerator().getFirstOccupiedHeight(cx, cz, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int hNW = context.chunkGenerator().getFirstOccupiedHeight(cx - 5, cz - 5, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int hNE = context.chunkGenerator().getFirstOccupiedHeight(cx + 5, cz - 5, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int hSW = context.chunkGenerator().getFirstOccupiedHeight(cx - 5, cz + 5, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int hSE = context.chunkGenerator().getFirstOccupiedHeight(cx + 5, cz + 5, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());

        int minH = Math.min(hCenter, Math.min(Math.min(hNW, hNE), Math.min(hSW, hSE)));
        int maxH = Math.max(hCenter, Math.max(Math.max(hNW, hNE), Math.max(hSW, hSE)));

        if (minH < context.chunkGenerator().getSeaLevel() || (maxH - minH) > 6) {
            return Optional.empty();
        }

        BlockPos surfaceCenter = new BlockPos(cx, hCenter, cz);
        return Optional.of(new GenerationStub(surfaceCenter, builder ->
                builder.addPiece(new TeleportationRuinsPiece(surfaceCenter))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.TELEPORTATION_RUINS.get();
    }
}
