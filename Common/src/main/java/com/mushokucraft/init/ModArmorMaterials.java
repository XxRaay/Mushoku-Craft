package com.mushokucraft.init;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

public class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create("mushokucraft", Registries.ARMOR_MATERIAL);

    public static final RegistrySupplier<ArmorMaterial> RED_DRAGON_SCALE = registerMaterial(
            "red_dragon_scale", 4, 7, 9, 4, 18,
            SoundEvents.ARMOR_EQUIP_NETHERITE, 3.5f, 0.15f,
            () -> Ingredient.of(ModItems.RED_DRAGON_SCALE.get()));

    public static final RegistrySupplier<ArmorMaterial> SWORD_MASTER = registerMaterial(
            "sword_master", 3, 6, 8, 3, 16,
            SoundEvents.ARMOR_EQUIP_IRON, 2.5f, 0.05f,
            () -> Ingredient.of(Items.DIAMOND));

    public static final RegistrySupplier<ArmorMaterial> SABERTOOTH_DUELIST = registerMaterial(
            "sabertooth_duelist", 3, 5, 7, 3, 18,
            SoundEvents.ARMOR_EQUIP_LEATHER, 1.5f, 0.0f,
            () -> Ingredient.of(ModItems.SABERTOOTH_LEATHER.get()));

    public static final RegistrySupplier<ArmorMaterial> MAGE_KNIGHT = registerMaterial(
            "mage_knight", 3, 6, 8, 3, 22,
            SoundEvents.ARMOR_EQUIP_DIAMOND, 2.0f, 0.05f,
            () -> Ingredient.of(ModItems.MEDIUM_MANA_CRYSTAL.get()));

    public static final RegistrySupplier<ArmorMaterial> WATER_ARCHMAGE = registerMaterial(
            "water_archmage", 2, 4, 6, 2, 28,
            SoundEvents.ARMOR_EQUIP_LEATHER, 1.0f, 0.0f,
            () -> Ingredient.of(ModItems.MEDIUM_MANA_CRYSTAL.get()));

    public static final RegistrySupplier<ArmorMaterial> FIRE_ARCHMAGE = registerMaterial(
            "fire_archmage", 2, 4, 6, 2, 28,
            SoundEvents.ARMOR_EQUIP_LEATHER, 1.0f, 0.0f,
            () -> Ingredient.of(ModItems.MEDIUM_MANA_CRYSTAL.get()));

    public static final RegistrySupplier<ArmorMaterial> EARTH_ARCHMAGE = registerMaterial(
            "earth_archmage", 3, 5, 6, 3, 25,
            SoundEvents.ARMOR_EQUIP_LEATHER, 1.5f, 0.10f,
            () -> Ingredient.of(ModItems.MEDIUM_MANA_CRYSTAL.get()));

    public static final RegistrySupplier<ArmorMaterial> WIND_ARCHMAGE = registerMaterial(
            "wind_archmage", 2, 4, 6, 2, 28,
            SoundEvents.ARMOR_EQUIP_LEATHER, 1.0f, 0.0f,
            () -> Ingredient.of(ModItems.MEDIUM_MANA_CRYSTAL.get()));

    private static RegistrySupplier<ArmorMaterial> registerMaterial(
            String id,
            int bootsDef,
            int legsDef,
            int chestDef,
            int helmetDef,
            int enchantValue,
            Holder<SoundEvent> equipSound,
            float toughness,
            float knockbackResistance,
            Supplier<Ingredient> repairIngredient) {
        return ARMOR_MATERIALS.register(id, () -> {
            EnumMap<ArmorItem.Type, Integer> map = Util.make(new EnumMap<>(ArmorItem.Type.class), m -> {
                m.put(ArmorItem.Type.BOOTS, bootsDef);
                m.put(ArmorItem.Type.LEGGINGS, legsDef);
                m.put(ArmorItem.Type.CHESTPLATE, chestDef);
                m.put(ArmorItem.Type.HELMET, helmetDef);
                m.put(ArmorItem.Type.BODY, chestDef);
            });
            List<ArmorMaterial.Layer> layers = List.of(
                    new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("mushokucraft", id))
            );
            return new ArmorMaterial(map, enchantValue, equipSound, repairIngredient, layers, toughness, knockbackResistance);
        });
    }

    public static void register() {
        ARMOR_MATERIALS.register();
    }
}
