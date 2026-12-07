package com.mushokucraft.init;

import com.mushokucraft.block.dungeon.DungeonBarrierGateBlockEntity;
import com.mushokucraft.block.dungeon.DungeonFloorPortalBlockEntity;
import com.mushokucraft.block.dungeon.DungeonSealPedestalBlockEntity;
import com.mushokucraft.block.dungeon.DungeonSpawnMarkerBlockEntity;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create("mushokucraft", Registries.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<BlockEntityType<com.mushokucraft.block.entity.AirCushionBlockEntity>> AIR_CUSHION_BE = BLOCK_ENTITIES.register("air_cushion_be", () ->
            BlockEntityType.Builder.of(com.mushokucraft.block.entity.AirCushionBlockEntity::new, ModBlocks.AIR_CUSHION.get()).build(null));

    public static final RegistrySupplier<BlockEntityType<com.mushokucraft.block.entity.MagicCircleBlockEntity>> MAGIC_CIRCLE_BE = BLOCK_ENTITIES.register("magic_circle_be", () ->
            BlockEntityType.Builder.of(com.mushokucraft.block.entity.MagicCircleBlockEntity::new, ModBlocks.MAGIC_CIRCLE.get()).build(null));

    public static final RegistrySupplier<BlockEntityType<com.mushokucraft.block.entity.BarrierWallBlockEntity>> BARRIER_WALL_BE = BLOCK_ENTITIES.register("barrier_wall_be", () ->
            BlockEntityType.Builder.of(com.mushokucraft.block.entity.BarrierWallBlockEntity::new, ModBlocks.BARRIER_WALL.get()).build(null));

    public static final RegistrySupplier<BlockEntityType<DungeonSpawnMarkerBlockEntity>> DUNGEON_SPAWN_MARKER_BE = BLOCK_ENTITIES.register("dungeon_spawn_marker_be", () ->
            BlockEntityType.Builder.of(DungeonSpawnMarkerBlockEntity::new, ModBlocks.DUNGEON_SPAWN_MARKER.get()).build(null));

    public static final RegistrySupplier<BlockEntityType<DungeonBarrierGateBlockEntity>> DUNGEON_BARRIER_GATE_BE = BLOCK_ENTITIES.register("dungeon_barrier_gate_be", () ->
            BlockEntityType.Builder.of(DungeonBarrierGateBlockEntity::new, ModBlocks.DUNGEON_BARRIER_GATE.get()).build(null));

    public static final RegistrySupplier<BlockEntityType<DungeonSealPedestalBlockEntity>> DUNGEON_SEAL_PEDESTAL_BE = BLOCK_ENTITIES.register("dungeon_seal_pedestal_be", () ->
            BlockEntityType.Builder.of(DungeonSealPedestalBlockEntity::new, ModBlocks.DUNGEON_SEAL_PEDESTAL.get()).build(null));

    public static final RegistrySupplier<BlockEntityType<DungeonFloorPortalBlockEntity>> DUNGEON_FLOOR_PORTAL_BE = BLOCK_ENTITIES.register("dungeon_floor_portal_be", () ->
            BlockEntityType.Builder.of(DungeonFloorPortalBlockEntity::new, ModBlocks.DUNGEON_FLOOR_PORTAL.get()).build(null));

    public static void register() {
        BLOCK_ENTITIES.register();
    }
}
