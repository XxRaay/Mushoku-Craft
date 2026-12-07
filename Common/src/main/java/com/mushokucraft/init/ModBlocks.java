package com.mushokucraft.init;

import com.mushokucraft.block.dungeon.DungeonBarrierGateBlock;
import com.mushokucraft.block.dungeon.DungeonFloorPortalBlock;
import com.mushokucraft.block.dungeon.DungeonPillarBlock;
import com.mushokucraft.block.dungeon.DungeonSealPedestalBlock;
import com.mushokucraft.block.dungeon.DungeonSpawnMarkerBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create("mushokucraft", Registries.BLOCK);
    public static final DeferredRegister<Item> BLOCK_ITEMS = DeferredRegister.create("mushokucraft", Registries.ITEM);

    public static final RegistrySupplier<Block> AIR_CUSHION = BLOCKS.register("air_cushion", () ->
            new com.mushokucraft.block.AirCushionBlock(BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .noLootTable()
                    .destroyTime(-1.0f) // unbreakable
            ));

    public static final RegistrySupplier<Block> MODULAR_ANVIL = BLOCKS.register("modular_anvil", () ->
            new com.mushokucraft.block.ModularAnvilBlock(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.ANVIL))
    );

    public static final RegistrySupplier<Block> MAGIC_CIRCLE = BLOCKS.register("magic_circle", () ->
            new com.mushokucraft.block.MagicCircleBlock(BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .noLootTable()
                    .destroyTime(0.2f)
            ));

    public static final RegistrySupplier<Block> BARRIER_WALL = BLOCKS.register("barrier_wall", () ->
            new com.mushokucraft.block.BarrierWallBlock(BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .noLootTable()
                    .destroyTime(-1.0f)
            ));

    public static final RegistrySupplier<Block> MAGE_WORKBENCH = BLOCKS.register("mage_workbench", () ->
            new com.mushokucraft.block.MageWorkbenchBlock(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.OAK_PLANKS)
                    .strength(2.5f)
                    .sound(SoundType.WOOD)
            ));

    // =========================================================================
    // Dungeon Architectural & Functional Blocks (Unbreakable & Blast-Proof)
    // =========================================================================
    private static RegistrySupplier<Block> registerWithItem(String name, Supplier<Block> supplier) {
        RegistrySupplier<Block> block = BLOCKS.register(name, supplier);
        BLOCK_ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    private static BlockBehaviour.Properties dungeonStoneProps(MapColor color, SoundType sound) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .sound(sound)
                .strength(-1.0F, 3600000.0F)
                .noLootTable()
                .pushReaction(PushReaction.BLOCK)
                .isValidSpawn((state, level, pos, type) -> false);
    }

    // Teleportation Labyrinth Palette
    public static final RegistrySupplier<Block> TELEPORT_LABYRINTH_STONE = registerWithItem("teleport_labyrinth_stone", () ->
            new Block(dungeonStoneProps(MapColor.COLOR_PURPLE, SoundType.DEEPSLATE_TILES)));

    public static final RegistrySupplier<Block> TELEPORT_LABYRINTH_BRICKS = registerWithItem("teleport_labyrinth_bricks", () ->
            new Block(dungeonStoneProps(MapColor.COLOR_PURPLE, SoundType.DEEPSLATE_BRICKS)));

    public static final RegistrySupplier<Block> TELEPORT_LABYRINTH_PILLAR = registerWithItem("teleport_labyrinth_pillar", () ->
            new DungeonPillarBlock(dungeonStoneProps(MapColor.COLOR_PURPLE, SoundType.DEEPSLATE_BRICKS)));

    public static final RegistrySupplier<Block> TELEPORT_LABYRINTH_RUNIC_LAMP = registerWithItem("teleport_labyrinth_runic_lamp", () ->
            new Block(dungeonStoneProps(MapColor.COLOR_MAGENTA, SoundType.AMETHYST).lightLevel(s -> 12)));

    public static final RegistrySupplier<Block> TELEPORT_LABYRINTH_FLOOR_TILE = registerWithItem("teleport_labyrinth_floor_tile", () ->
            new Block(dungeonStoneProps(MapColor.COLOR_BLACK, SoundType.POLISHED_DEEPSLATE)));

    // Barrier Labyrinth Palette
    public static final RegistrySupplier<Block> BARRIER_LABYRINTH_STONE = registerWithItem("barrier_labyrinth_stone", () ->
            new Block(dungeonStoneProps(MapColor.COLOR_CYAN, SoundType.DEEPSLATE_TILES)));

    public static final RegistrySupplier<Block> BARRIER_LABYRINTH_BRICKS = registerWithItem("barrier_labyrinth_bricks", () ->
            new Block(dungeonStoneProps(MapColor.COLOR_CYAN, SoundType.DEEPSLATE_BRICKS)));

    public static final RegistrySupplier<Block> BARRIER_LABYRINTH_MOSSY_BRICKS = registerWithItem("barrier_labyrinth_mossy_bricks", () ->
            new Block(dungeonStoneProps(MapColor.COLOR_CYAN, SoundType.STONE)));

    public static final RegistrySupplier<Block> BARRIER_LABYRINTH_PILLAR = registerWithItem("barrier_labyrinth_pillar", () ->
            new DungeonPillarBlock(dungeonStoneProps(MapColor.COLOR_CYAN, SoundType.DEEPSLATE_BRICKS)));

    public static final RegistrySupplier<Block> BARRIER_LABYRINTH_RUNIC_LAMP = registerWithItem("barrier_labyrinth_runic_lamp", () ->
            new Block(dungeonStoneProps(MapColor.DIAMOND, SoundType.COPPER).lightLevel(s -> 12)));

    // Functional Dungeon Blocks
    public static final RegistrySupplier<Block> DUNGEON_SPAWN_MARKER = registerWithItem("dungeon_spawn_marker", () ->
            new DungeonSpawnMarkerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NONE)
                    .noCollission()
                    .forceSolidOn()
                    .noOcclusion()
                    .noLootTable()
                    .strength(-1.0F, 3600000.0F)
                    .pushReaction(PushReaction.BLOCK)
                    .lightLevel(s -> 6)));

    public static final RegistrySupplier<Block> DUNGEON_BARRIER_GATE = registerWithItem("dungeon_barrier_gate", () ->
            new DungeonBarrierGateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .sound(SoundType.AMETHYST)
                    .noOcclusion()
                    .noLootTable()
                    .strength(-1.0F, 3600000.0F)
                    .pushReaction(PushReaction.BLOCK)
                    .isValidSpawn((state, level, pos, type) -> false)
                    .lightLevel(s -> s.getValue(DungeonBarrierGateBlock.OPEN) ? 0 : 8)));

    public static final RegistrySupplier<Block> DUNGEON_SEAL_PEDESTAL = registerWithItem("dungeon_seal_pedestal", () ->
            new DungeonSealPedestalBlock(dungeonStoneProps(MapColor.GOLD, SoundType.AMETHYST)
                    .lightLevel(s -> s.getValue(DungeonSealPedestalBlock.ACTIVATED) ? 12 : 6)));

    public static final RegistrySupplier<Block> DUNGEON_FLOOR_PORTAL = registerWithItem("dungeon_floor_portal", () ->
            new DungeonFloorPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .sound(SoundType.AMETHYST)
                    .noCollission()
                    .forceSolidOn()
                    .noOcclusion()
                    .noLootTable()
                    .strength(-1.0F, 3600000.0F)
                    .pushReaction(PushReaction.BLOCK)
                    .lightLevel(s -> s.getValue(DungeonFloorPortalBlock.ACTIVE) ? 11 : 4)));

    public static void register() {
        BLOCKS.register();
        BLOCK_ITEMS.register();
    }
}


