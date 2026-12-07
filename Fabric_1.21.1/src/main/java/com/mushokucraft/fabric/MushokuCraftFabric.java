package com.mushokucraft.fabric;

import com.mushokucraft.MushokuCraftCommon;
import com.mushokucraft.init.ModEntities;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biomes;

public class MushokuCraftFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        MushokuCraftCommon.init();
        
        FabricLootModifiers.register();
        com.mushokucraft.fabric.trinkets.TrinketsIntegration.init();

        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_FOREST),
                MobCategory.MONSTER,
                ModEntities.SABERTOOTH_WOLF.get(),
                10,
                1,
                3
        );

        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP, Biomes.LUSH_CAVES),
                MobCategory.MONSTER,
                ModEntities.ARCANE_TOAD.get(),
                28,
                1,
                2
        );

        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_RIVER),
                MobCategory.MONSTER,
                ModEntities.ARCANE_TOAD.get(),
                25,
                1,
                2
        );

        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_JUNGLE),
                MobCategory.MONSTER,
                ModEntities.ARCANE_TOAD.get(),
                18,
                1,
                2
        );

        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_FOREST),
                MobCategory.MONSTER,
                ModEntities.ENT.get(),
                30,
                1,
                2
        );

        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_TAIGA),
                MobCategory.MONSTER,
                ModEntities.ENT.get(),
                26,
                1,
                2
        );

        BiomeModifications.addSpawn(
                BiomeSelectors.foundInOverworld(),
                MobCategory.MONSTER,
                ModEntities.RED_DRAGON.get(),
                2,
                1,
                1
        );
    }
}
