package com.mushokucraft.init;

import com.mushokucraft.MushokuCraftCommon;
import com.mushokucraft.worldgen.structure.BarrierLabyrinthPiece;
import com.mushokucraft.worldgen.structure.BarrierLabyrinthStructure;
import com.mushokucraft.worldgen.structure.TeleportationRuinsPiece;
import com.mushokucraft.worldgen.structure.TeleportationRuinsStructure;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public class ModStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(MushokuCraftCommon.MOD_ID, Registries.STRUCTURE_TYPE);
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(MushokuCraftCommon.MOD_ID, Registries.STRUCTURE_PIECE);

    public static final TagKey<Structure> PROTECTED_DUNGEONS_TAG = TagKey.create(
            Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath(MushokuCraftCommon.MOD_ID, "protected_dungeons")
    );

    public static final RegistrySupplier<StructureType<TeleportationRuinsStructure>> TELEPORTATION_RUINS =
            STRUCTURE_TYPES.register("teleportation_ruins", () -> () -> TeleportationRuinsStructure.CODEC);

    public static final RegistrySupplier<StructureType<BarrierLabyrinthStructure>> BARRIER_LABYRINTH =
            STRUCTURE_TYPES.register("barrier_labyrinth", () -> () -> BarrierLabyrinthStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> TELEPORTATION_RUINS_PIECE =
            STRUCTURE_PIECES.register("teleportation_ruins_piece", () -> TeleportationRuinsPiece::new);

    public static final RegistrySupplier<StructurePieceType> BARRIER_LABYRINTH_PIECE =
            STRUCTURE_PIECES.register("barrier_labyrinth_piece", () -> BarrierLabyrinthPiece::new);

    public static void register() {
        STRUCTURE_TYPES.register();
        STRUCTURE_PIECES.register();
    }
}
