package com.mushokucraft.client.creative;

import com.mushokucraft.init.ModBlocks;
import com.mushokucraft.init.ModItems;
import com.mushokucraft.item.AncientManuscriptItem;
import com.mushokucraft.item.InscribedManuscriptItem;
import com.mushokucraft.magic.circle.ClientMagicCircleState;
import com.mushokucraft.magic.circle.MagicCirclePattern;
import com.mushokucraft.magic.circle.MagicCirclePatterns;
import com.mushokucraft.magic.circle.MagicCircleRegistry;
import com.mushokucraft.magic.circle.MagicCircleType;
import com.mushokucraft.magic.circle.MagicCreationCircleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registry of adaptive CreativeModeTab layouts for MushokuCraft.
 * Applied client-side inside CreativeModeInventoryScreen without affecting search or JEI/EMI.
 */
public final class CreativeTabLayouts {
    private static final Map<ResourceLocation, CreativeTabLayout> LAYOUTS = new HashMap<>();

    static {
        registerDefaults();
    }

    private CreativeTabLayouts() {}

    public static CreativeTabLayout.BuiltLayout buildForTab(CreativeModeTab tab) {
        if (tab == null) {
            return null;
        }
        ResourceLocation id = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
        if (id == null) {
            return null;
        }
        CreativeTabLayout layout = LAYOUTS.get(id);
        return layout != null ? layout.build() : null;
    }

    private static void register(String tabPath, CreativeTabLayout layout) {
        LAYOUTS.put(ResourceLocation.fromNamespaceAndPath("mushokucraft", tabPath), layout);
    }

    private static void registerDefaults() {
        // 1. Main MushokuCraft Tab
        register("mushoku_tab", new CreativeTabLayout()
                .banner("gui.mushokucraft.creative.section.books_scrolls", 0x38BDF8, () -> ModItems.WATER_MAGIC_BOOK.get().getDefaultInstance())
                .items(
                        ModItems.WATER_MAGIC_BOOK,
                        ModItems.FIRE_MAGIC_BOOK,
                        ModItems.EARTH_MAGIC_BOOK,
                        ModItems.WIND_MAGIC_BOOK,
                        ModItems.HEALING_MAGIC_BOOK,
                        ModItems.ANCIENT_BARRIER_GRIMOIRE,
                        ModItems.SWORD_GOD_SCROLL,
                        ModItems.NORTH_GOD_SCROLL,
                        ModItems.WATER_GOD_SCROLL,
                        ModItems.WATER_KING_SCROLL,
                        ModItems.FIRE_KING_SCROLL,
                        ModItems.EARTH_KING_SCROLL,
                        ModItems.WIND_KING_SCROLL,
                        ModItems.HEALING_KING_SCROLL,
                        ModItems.HERBALIST_BOOK
                )
                .banner("gui.mushokucraft.creative.section.crystals_craft", 0xA855F7, () -> ModItems.LARGE_MANA_CRYSTAL.get().getDefaultInstance())
                .items(
                        ModItems.SMALL_MANA_CRYSTAL,
                        ModItems.MEDIUM_MANA_CRYSTAL,
                        ModItems.LARGE_MANA_CRYSTAL,
                        ModItems.MODULAR_ANVIL,
                        ModItems.MAGE_WORKBENCH,
                        ModItems.BLANK_CANVAS,
                        ModItems.MAGIC_CIRCLE,
                        ModItems.CUSTOM_ELIXIR,
                        ModItems.HUNTING_KNIFE
                )
                .banner("gui.mushokucraft.creative.section.materials_cores", 0xF97316, () -> ModItems.RED_DRAGON_CORE.get().getDefaultInstance())
                .items(
                        ModItems.SABERTOOTH_CORE,
                        ModItems.ARCANE_TOAD_CORE,
                        ModItems.ENT_CORE,
                        ModItems.RED_DRAGON_CORE,
                        ModItems.RIFT_STALKER_CORE,
                        ModItems.MANATITE_HYDRA_CORE,
                        ModItems.LIVING_AEGIS_CORE,
                        ModItems.BASTION_ARCHON_CORE,
                        ModItems.RED_DRAGON_SCALE,
                        ModItems.MANATITE_SCALE,
                        ModItems.KEKKAI_CRYSTAL_SHARD,
                        ModItems.SABERTOOTH_LEATHER,
                        ModItems.MAGE_MEAT
                )
                .banner("gui.mushokucraft.creative.section.spawn_eggs", 0x34D399, () -> ModItems.RED_DRAGON_SPAWN_EGG.get().getDefaultInstance())
                .items(
                        ModItems.SABERTOOTH_WOLF_SPAWN_EGG,
                        ModItems.ARCANE_TOAD_SPAWN_EGG,
                        ModItems.ENT_SPAWN_EGG,
                        ModItems.RED_DRAGON_SPAWN_EGG,
                        ModItems.RIFT_STALKER_SPAWN_EGG,
                        ModItems.WARP_SENTINEL_SPAWN_EGG,
                        ModItems.MANATITE_HYDRA_SPAWN_EGG,
                        ModItems.LIVING_AEGIS_SPAWN_EGG,
                        ModItems.SEAL_WEAVER_SPAWN_EGG,
                        ModItems.BASTION_ARCHON_SPAWN_EGG
                )
                .banner("gui.mushokucraft.creative.section.dungeons", 0x8B5CF6, () -> ModBlocks.DUNGEON_SPAWN_MARKER.get().asItem().getDefaultInstance())
                .items(
                        ModBlocks.TELEPORT_LABYRINTH_STONE,
                        ModBlocks.TELEPORT_LABYRINTH_BRICKS,
                        ModBlocks.TELEPORT_LABYRINTH_PILLAR,
                        ModBlocks.TELEPORT_LABYRINTH_RUNIC_LAMP,
                        ModBlocks.TELEPORT_LABYRINTH_FLOOR_TILE,
                        ModBlocks.BARRIER_LABYRINTH_STONE,
                        ModBlocks.BARRIER_LABYRINTH_BRICKS,
                        ModBlocks.BARRIER_LABYRINTH_MOSSY_BRICKS,
                        ModBlocks.BARRIER_LABYRINTH_PILLAR,
                        ModBlocks.BARRIER_LABYRINTH_RUNIC_LAMP,
                        ModBlocks.DUNGEON_SPAWN_MARKER,
                        ModBlocks.DUNGEON_BARRIER_GATE,
                        ModBlocks.DUNGEON_SEAL_PEDESTAL,
                        ModBlocks.DUNGEON_FLOOR_PORTAL
                )
        );

        // 2. Magic Circles Tab
        register("magic_circles_tab", new CreativeTabLayout()
                .banner("gui.mushokucraft.creative.section.circle_supplies", 0xA855F7, () -> ModItems.BLANK_CANVAS.get().getDefaultInstance())
                .items(
                        ModItems.BLANK_CANVAS,
                        ModItems.INSCRIBED_MANUSCRIPT,
                        ModItems.MAGIC_CIRCLE,
                        ModItems.SMALL_MANA_CRYSTAL,
                        ModItems.MEDIUM_MANA_CRYSTAL,
                        ModItems.LARGE_MANA_CRYSTAL
                )
                .banner("gui.mushokucraft.creative.section.ancient_manuscripts", 0xFBBF24, () -> ModItems.INSCRIBED_MANUSCRIPT.get().getDefaultInstance())
                .dynamicItems(list -> {
                    for (MagicCircleType circleType : MagicCircleRegistry.getAll()) {
                        list.add(AncientManuscriptItem.createForType(circleType.getId()));
                    }
                })
                .banner("gui.mushokucraft.creative.section.scrolls_1x1", 0x38BDF8, () -> ModItems.MAGIC_CIRCLE.get().getDefaultInstance())
                .dynamicItems(list -> {
                    for (MagicCircleType circleType : MagicCircleRegistry.getAll()) {
                        MagicCirclePattern pattern = ClientMagicCircleState.getPatternForType(circleType.getId());
                        if (pattern == null) {
                            pattern = MagicCirclePatterns.getPatternForSeed(0L, circleType.getId());
                        }
                        list.add(InscribedManuscriptItem.create(pattern, circleType.getId(), 1));
                    }
                })
                .banner("gui.mushokucraft.creative.section.scrolls_3x3", 0xEF4444, () -> ModItems.LARGE_MANA_CRYSTAL.get().getDefaultInstance())
                .dynamicItems(list -> {
                    for (MagicCircleType circleType : MagicCircleRegistry.getAll()) {
                        MagicCirclePattern pattern = ClientMagicCircleState.getPatternForType(circleType.getId());
                        if (pattern == null) {
                            pattern = MagicCirclePatterns.getPatternForSeed(0L, circleType.getId());
                        }
                        list.add(InscribedManuscriptItem.create(pattern, circleType.getId(), 3));
                    }
                })
        );

        // 3. Accessories Tab
        register("accessories_tab", new CreativeTabLayout()
                .banner("gui.mushokucraft.creative.section.accessories_t1", 0x34D399, () -> ModItems.APPRENTICE_RING.get().getDefaultInstance())
                .items(
                        ModItems.APPRENTICE_RING,
                        ModItems.MANA_COPPER_RING,
                        ModItems.MANA_SILVER_RING,
                        ModItems.PYROMANCER_SPARK_CHARM,
                        ModItems.AQUAMANCER_DROP_PENDANT,
                        ModItems.ZEPHYR_FEATHER_CHARM,
                        ModItems.GEOMANCER_STONE_RING,
                        ModItems.SWORDSMAN_LEATHER_BELT
                )
                .banner("gui.mushokucraft.creative.section.accessories_t2", 0x38BDF8, () -> ModItems.SORCERER_BAND.get().getDefaultInstance())
                .items(
                        ModItems.MAGE_KNIGHT_AMULET,
                        ModItems.SORCERER_BAND,
                        ModItems.INFERNO_RING,
                        ModItems.FROST_NECKLACE,
                        ModItems.TEMPEST_SASH,
                        ModItems.TERRA_BUCKLER_CHARM,
                        ModItems.DUELIST_RING,
                        ModItems.VITALITY_MANA_RING
                )
                .banner("gui.mushokucraft.creative.section.accessories_t3", 0xFBBF24, () -> ModItems.EYE_OF_LAPLACE.get().getDefaultInstance())
                .items(
                        ModItems.EYE_OF_LAPLACE,
                        ModItems.ARCHMAGE_HEART,
                        ModItems.SWORD_GOD_BELT,
                        ModItems.RING_OF_ETERNAL_TEMPEST,
                        ModItems.VOLCANIC_SOVEREIGN_AMULET,
                        ModItems.TITAN_GEOMANCER_BRACELET,
                        ModItems.CHRONOS_POCKET_WATCH,
                        ModItems.CELESTIAL_MANA_CORE
                )
                .banner("gui.mushokucraft.creative.section.creation_rituals", 0xA855F7, () -> ModItems.CELESTIAL_MANA_CORE.get().getDefaultInstance())
                .dynamicItems(list -> {
                    list.add(ModItems.SMALL_MANA_CRYSTAL.get().getDefaultInstance());
                    list.add(ModItems.MEDIUM_MANA_CRYSTAL.get().getDefaultInstance());
                    list.add(ModItems.LARGE_MANA_CRYSTAL.get().getDefaultInstance());
                    list.add(AncientManuscriptItem.createForType(MagicCreationCircleType.ID));
                    MagicCirclePattern creationPattern = ClientMagicCircleState.getPatternForType(MagicCreationCircleType.ID);
                    if (creationPattern == null) {
                        creationPattern = MagicCirclePatterns.getPatternForSeed(0L, MagicCreationCircleType.ID);
                    }
                    list.add(InscribedManuscriptItem.create(creationPattern, MagicCreationCircleType.ID, 1));
                    list.add(InscribedManuscriptItem.create(creationPattern, MagicCreationCircleType.ID, 3));
                })
        );

        // 4. Staffs Tab
        register("staffs_tab", new CreativeTabLayout()
                .banner("gui.mushokucraft.creative.section.staffs_adept", 0x38BDF8, () -> ModItems.APPRENTICE_STAFF.get().getDefaultInstance())
                .items(
                        ModItems.APPRENTICE_STAFF,
                        ModItems.WATER_ADEPT_STAFF,
                        ModItems.FIRE_ADEPT_STAFF,
                        ModItems.EARTH_ADEPT_STAFF,
                        ModItems.WIND_ADEPT_STAFF
                )
                .banner("gui.mushokucraft.creative.section.staffs_archmage", 0xA855F7, () -> ModItems.WATER_ARCHMAGE_STAFF.get().getDefaultInstance())
                .items(
                        ModItems.WATER_ARCHMAGE_STAFF,
                        ModItems.FIRE_ARCHMAGE_STAFF,
                        ModItems.EARTH_ARCHMAGE_STAFF,
                        ModItems.WIND_ARCHMAGE_STAFF
                )
                .banner("gui.mushokucraft.creative.section.staffs_mythic", 0xFBBF24, () -> ModItems.AQUA_HEARTIA.get().getDefaultInstance())
                .items(
                        ModItems.AQUA_HEARTIA,
                        ModItems.ROXY_STAFF,
                        ModItems.SYLPHIE_WAND,
                        ModItems.LAPLACE_STAFF,
                        ModItems.CELESTIAL_ARCHMAGE_STAFF
                )
        );

        // 5. Armor Tab (Vertical Sets: Helmet -> Chestplate -> Leggings -> Boots)
        register("armor_tab", new CreativeTabLayout()
                .banner("gui.mushokucraft.creative.section.armor_combat", 0xEF4444, () -> ModItems.RED_DRAGON_SCALE_HELMET.get().getDefaultInstance())
                .verticalArmorSets(
                        List.of(ModItems.RED_DRAGON_SCALE_HELMET, ModItems.RED_DRAGON_SCALE_CHESTPLATE, ModItems.RED_DRAGON_SCALE_LEGGINGS, ModItems.RED_DRAGON_SCALE_BOOTS),
                        List.of(ModItems.SWORD_MASTER_HELMET, ModItems.SWORD_MASTER_CHESTPLATE, ModItems.SWORD_MASTER_LEGGINGS, ModItems.SWORD_MASTER_BOOTS),
                        List.of(ModItems.SABERTOOTH_DUELIST_HELMET, ModItems.SABERTOOTH_DUELIST_CHESTPLATE, ModItems.SABERTOOTH_DUELIST_LEGGINGS, ModItems.SABERTOOTH_DUELIST_BOOTS),
                        List.of(ModItems.MAGE_KNIGHT_HELMET, ModItems.MAGE_KNIGHT_CHESTPLATE, ModItems.MAGE_KNIGHT_LEGGINGS, ModItems.MAGE_KNIGHT_BOOTS)
                )
                .banner("gui.mushokucraft.creative.section.armor_archmage", 0x38BDF8, () -> ModItems.WATER_ARCHMAGE_HELMET.get().getDefaultInstance())
                .verticalArmorSets(
                        List.of(ModItems.WATER_ARCHMAGE_HELMET, ModItems.WATER_ARCHMAGE_CHESTPLATE, ModItems.WATER_ARCHMAGE_LEGGINGS, ModItems.WATER_ARCHMAGE_BOOTS),
                        List.of(ModItems.FIRE_ARCHMAGE_HELMET, ModItems.FIRE_ARCHMAGE_CHESTPLATE, ModItems.FIRE_ARCHMAGE_LEGGINGS, ModItems.FIRE_ARCHMAGE_BOOTS),
                        List.of(ModItems.EARTH_ARCHMAGE_HELMET, ModItems.EARTH_ARCHMAGE_CHESTPLATE, ModItems.EARTH_ARCHMAGE_LEGGINGS, ModItems.EARTH_ARCHMAGE_BOOTS),
                        List.of(ModItems.WIND_ARCHMAGE_HELMET, ModItems.WIND_ARCHMAGE_CHESTPLATE, ModItems.WIND_ARCHMAGE_LEGGINGS, ModItems.WIND_ARCHMAGE_BOOTS)
                )
        );
    }
}
