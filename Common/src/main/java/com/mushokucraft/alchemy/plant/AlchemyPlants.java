package com.mushokucraft.alchemy.plant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class AlchemyPlants {
    private static final List<AlchemyPlant> ALL_PLANTS = new ArrayList<>();
    private static final Map<ResourceLocation, AlchemyPlant> BY_ID = new HashMap<>();

    public static final AlchemyPlant CORNFLOWER = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "cornflower"),
            () -> Items.CORNFLOWER,
            () -> Blocks.CORNFLOWER,
            "alchemy.plant.cornflower.botanical",
            "alchemy.plant.cornflower.desc",
            0x3366CC
    ));

    public static final AlchemyPlant POPPY = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "poppy"),
            () -> Items.POPPY,
            () -> Blocks.POPPY,
            "alchemy.plant.poppy.botanical",
            "alchemy.plant.poppy.desc",
            0xCC2222
    ));

    public static final AlchemyPlant DANDELION = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "dandelion"),
            () -> Items.DANDELION,
            () -> Blocks.DANDELION,
            "alchemy.plant.dandelion.botanical",
            "alchemy.plant.dandelion.desc",
            0xFFDD33
    ));

    public static final AlchemyPlant BLUE_ORCHID = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "blue_orchid"),
            () -> Items.BLUE_ORCHID,
            () -> Blocks.BLUE_ORCHID,
            "alchemy.plant.blue_orchid.botanical",
            "alchemy.plant.blue_orchid.desc",
            0x2299FF
    ));

    public static final AlchemyPlant ALLIUM = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "allium"),
            () -> Items.ALLIUM,
            () -> Blocks.ALLIUM,
            "alchemy.plant.allium.botanical",
            "alchemy.plant.allium.desc",
            0xBB44DD
    ));

    public static final AlchemyPlant AZURE_BLUET = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "azure_bluet"),
            () -> Items.AZURE_BLUET,
            () -> Blocks.AZURE_BLUET,
            "alchemy.plant.azure_bluet.botanical",
            "alchemy.plant.azure_bluet.desc",
            0xEEEEFF
    ));

    public static final AlchemyPlant RED_TULIP = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "red_tulip"),
            () -> Items.RED_TULIP,
            () -> Blocks.RED_TULIP,
            "alchemy.plant.red_tulip.botanical",
            "alchemy.plant.red_tulip.desc",
            0xDD3322
    ));

    public static final AlchemyPlant ORANGE_TULIP = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "orange_tulip"),
            () -> Items.ORANGE_TULIP,
            () -> Blocks.ORANGE_TULIP,
            "alchemy.plant.orange_tulip.botanical",
            "alchemy.plant.orange_tulip.desc",
            0xEE7711
    ));

    public static final AlchemyPlant WHITE_TULIP = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "white_tulip"),
            () -> Items.WHITE_TULIP,
            () -> Blocks.WHITE_TULIP,
            "alchemy.plant.white_tulip.botanical",
            "alchemy.plant.white_tulip.desc",
            0xF0F0F0
    ));

    public static final AlchemyPlant PINK_TULIP = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "pink_tulip"),
            () -> Items.PINK_TULIP,
            () -> Blocks.PINK_TULIP,
            "alchemy.plant.pink_tulip.botanical",
            "alchemy.plant.pink_tulip.desc",
            0xFF88AA
    ));

    public static final AlchemyPlant OXEYE_DAISY = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "oxeye_daisy"),
            () -> Items.OXEYE_DAISY,
            () -> Blocks.OXEYE_DAISY,
            "alchemy.plant.oxeye_daisy.botanical",
            "alchemy.plant.oxeye_daisy.desc",
            0xEEFFEE
    ));

    public static final AlchemyPlant LILY_OF_THE_VALLEY = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "lily_of_the_valley"),
            () -> Items.LILY_OF_THE_VALLEY,
            () -> Blocks.LILY_OF_THE_VALLEY,
            "alchemy.plant.lily_of_the_valley.botanical",
            "alchemy.plant.lily_of_the_valley.desc",
            0xFFFFFF
    ));

    public static final AlchemyPlant WITHER_ROSE = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "wither_rose"),
            () -> Items.WITHER_ROSE,
            () -> Blocks.WITHER_ROSE,
            "alchemy.plant.wither_rose.botanical",
            "alchemy.plant.wither_rose.desc",
            0x221122
    ));

    public static final AlchemyPlant TORCHFLOWER = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "torchflower"),
            () -> Items.TORCHFLOWER,
            () -> Blocks.TORCHFLOWER,
            "alchemy.plant.torchflower.botanical",
            "alchemy.plant.torchflower.desc",
            0xFF8800
    ));

    public static final AlchemyPlant PITCHER_PLANT = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "pitcher_plant"),
            () -> Items.PITCHER_PLANT,
            () -> Blocks.PITCHER_PLANT,
            "alchemy.plant.pitcher_plant.botanical",
            "alchemy.plant.pitcher_plant.desc",
            0x66AA88
    ));

    public static final AlchemyPlant SUNFLOWER = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "sunflower"),
            () -> Items.SUNFLOWER,
            () -> Blocks.SUNFLOWER,
            "alchemy.plant.sunflower.botanical",
            "alchemy.plant.sunflower.desc",
            0xFFCC00
    ));

    public static final AlchemyPlant ROSE_BUSH = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "rose_bush"),
            () -> Items.ROSE_BUSH,
            () -> Blocks.ROSE_BUSH,
            "alchemy.plant.rose_bush.botanical",
            "alchemy.plant.rose_bush.desc",
            0xCC1133
    ));

    public static final AlchemyPlant PEONY = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "peony"),
            () -> Items.PEONY,
            () -> Blocks.PEONY,
            "alchemy.plant.peony.botanical",
            "alchemy.plant.peony.desc",
            0xEE6699
    ));

    public static final AlchemyPlant LILAC = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "lilac"),
            () -> Items.LILAC,
            () -> Blocks.LILAC,
            "alchemy.plant.lilac.botanical",
            "alchemy.plant.lilac.desc",
            0xCC88EE
    ));

    public static final AlchemyPlant RED_MUSHROOM = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "red_mushroom"),
            () -> Items.RED_MUSHROOM,
            () -> Blocks.RED_MUSHROOM,
            "alchemy.plant.red_mushroom.botanical",
            "alchemy.plant.red_mushroom.desc",
            0xDD2222
    ));

    public static final AlchemyPlant BROWN_MUSHROOM = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "brown_mushroom"),
            () -> Items.BROWN_MUSHROOM,
            () -> Blocks.BROWN_MUSHROOM,
            "alchemy.plant.brown_mushroom.botanical",
            "alchemy.plant.brown_mushroom.desc",
            0x885533
    ));

    public static final AlchemyPlant CRIMSON_FUNGUS = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "crimson_fungus"),
            () -> Items.CRIMSON_FUNGUS,
            () -> Blocks.CRIMSON_FUNGUS,
            "alchemy.plant.crimson_fungus.botanical",
            "alchemy.plant.crimson_fungus.desc",
            0x991122
    ));

    public static final AlchemyPlant WARPED_FUNGUS = register(new AlchemyPlant(
            ResourceLocation.fromNamespaceAndPath("minecraft", "warped_fungus"),
            () -> Items.WARPED_FUNGUS,
            () -> Blocks.WARPED_FUNGUS,
            "alchemy.plant.warped_fungus.botanical",
            "alchemy.plant.warped_fungus.desc",
            0x118888
    ));

    private static AlchemyPlant register(AlchemyPlant plant) {
        ALL_PLANTS.add(plant);
        BY_ID.put(plant.getId(), plant);
        return plant;
    }

    public static List<AlchemyPlant> getAll() {
        return Collections.unmodifiableList(ALL_PLANTS);
    }

    public static AlchemyPlant getById(ResourceLocation id) {
        return BY_ID.get(id);
    }

    public static AlchemyPlant findByBlockState(BlockState state) {
        for (AlchemyPlant plant : ALL_PLANTS) {
            if (plant.matches(state)) {
                return plant;
            }
        }
        return null;
    }

    public static AlchemyPlant findByItem(Item item) {
        if (item == null) return null;
        for (AlchemyPlant plant : ALL_PLANTS) {
            if (plant.getItem() == item) {
                return plant;
            }
        }
        return null;
    }

    public static AlchemyPlant findByItemStack(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (AlchemyPlant plant : ALL_PLANTS) {
            if (plant.matches(stack)) {
                return plant;
            }
        }
        return null;
    }
}
