package com.mushokucraft.armor;

import com.mushokucraft.init.ModArmorMaterials;
import com.mushokucraft.magic.MagicSchool;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Rarity;

import java.util.function.Supplier;

public enum ArmorSetType {
    RED_DRAGON_SCALE(
            "red_dragon_scale",
            Archetype.SWORDSMAN,
            Rarity.EPIC,
            ChatFormatting.DARK_RED,
            ModArmorMaterials.RED_DRAGON_SCALE,
            40,
            true,
            null,
            0f, 0f, 0f, 0f, 0f, 0f,
            0.06f, 1.0f, 0.0f, 0.0f
    ),
    SWORD_MASTER(
            "sword_master",
            Archetype.SWORDSMAN,
            Rarity.RARE,
            ChatFormatting.GOLD,
            ModArmorMaterials.SWORD_MASTER,
            30,
            false,
            null,
            0f, 0f, 0f, 0f, 0f, 0f,
            0.05f, 0.75f, 0.03f, 0.0f
    ),
    SABERTOOTH_DUELIST(
            "sabertooth_duelist",
            Archetype.SWORDSMAN,
            Rarity.RARE,
            ChatFormatting.YELLOW,
            ModArmorMaterials.SABERTOOTH_DUELIST,
            26,
            false,
            null,
            0f, 0f, 0f, 0f, 0f, 0f,
            0.04f, 0.5f, 0.04f, 0.02f
    ),
    MAGE_KNIGHT(
            "mage_knight",
            Archetype.SPELLBLADE,
            Rarity.RARE,
            ChatFormatting.AQUA,
            ModArmorMaterials.MAGE_KNIGHT,
            32,
            false,
            null,
            35f, 0.6f, 0.0f, 0.04f, 0.02f, 0.025f,
            0.04f, 0.5f, 0.02f, 0.0f
    ),
    WATER_ARCHMAGE(
            "water_archmage",
            Archetype.MAGE,
            Rarity.RARE,
            ChatFormatting.BLUE,
            ModArmorMaterials.WATER_ARCHMAGE,
            26,
            false,
            MagicSchool.WATER,
            60f, 1.2f, 0.08f, 0.0f, 0.05f, 0.04f,
            0.0f, 0.0f, 0.0f, 0.0f
    ),
    FIRE_ARCHMAGE(
            "fire_archmage",
            Archetype.MAGE,
            Rarity.RARE,
            ChatFormatting.RED,
            ModArmorMaterials.FIRE_ARCHMAGE,
            26,
            false,
            MagicSchool.FIRE,
            55f, 1.0f, 0.10f, 0.0f, 0.04f, 0.04f,
            0.0f, 0.0f, 0.0f, 0.0f
    ),
    EARTH_ARCHMAGE(
            "earth_archmage",
            Archetype.MAGE,
            Rarity.RARE,
            ChatFormatting.GREEN,
            ModArmorMaterials.EARTH_ARCHMAGE,
            28,
            false,
            MagicSchool.EARTH,
            65f, 1.1f, 0.08f, 0.0f, 0.04f, 0.03f,
            0.0f, 0.0f, 0.0f, 0.0f
    ),
    WIND_ARCHMAGE(
            "wind_archmage",
            Archetype.MAGE,
            Rarity.RARE,
            ChatFormatting.DARK_AQUA,
            ModArmorMaterials.WIND_ARCHMAGE,
            26,
            false,
            MagicSchool.WIND,
            55f, 1.1f, 0.08f, 0.0f, 0.04f, 0.05f,
            0.0f, 0.0f, 0.0f, 0.025f
    );

    public enum Archetype {
        SWORDSMAN("swordsman"),
        SPELLBLADE("spellblade"),
        MAGE("mage");

        private final String id;

        Archetype(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }
    }

    private final String id;
    private final Archetype archetype;
    private final Rarity rarity;
    private final ChatFormatting badgeColor;
    private final Supplier<Holder<ArmorMaterial>> materialSupplier;
    private final int durabilityMultiplier;
    private final boolean fireResistant;
    private final MagicSchool primarySchool;
    private final float maxManaPerPiece;
    private final float manaRegenPerPiece;
    private final float schoolDamagePerPiece;
    private final float allSchoolDamagePerPiece;
    private final float manaDiscountPerPiece;
    private final float castReductionPerPiece;
    private final float toukiDiscountPerPiece;
    private final float attackDamagePerPiece;
    private final float attackSpeedPerPiece;
    private final float moveSpeedPerPiece;

    ArmorSetType(
            String id,
            Archetype archetype,
            Rarity rarity,
            ChatFormatting badgeColor,
            Holder<ArmorMaterial> materialHolder,
            int durabilityMultiplier,
            boolean fireResistant,
            MagicSchool primarySchool,
            float maxManaPerPiece,
            float manaRegenPerPiece,
            float schoolDamagePerPiece,
            float allSchoolDamagePerPiece,
            float manaDiscountPerPiece,
            float castReductionPerPiece,
            float toukiDiscountPerPiece,
            float attackDamagePerPiece,
            float attackSpeedPerPiece,
            float moveSpeedPerPiece) {
        this.id = id;
        this.archetype = archetype;
        this.rarity = rarity;
        this.badgeColor = badgeColor;
        this.materialSupplier = () -> materialHolder;
        this.durabilityMultiplier = durabilityMultiplier;
        this.fireResistant = fireResistant;
        this.primarySchool = primarySchool;
        this.maxManaPerPiece = maxManaPerPiece;
        this.manaRegenPerPiece = manaRegenPerPiece;
        this.schoolDamagePerPiece = schoolDamagePerPiece;
        this.allSchoolDamagePerPiece = allSchoolDamagePerPiece;
        this.manaDiscountPerPiece = manaDiscountPerPiece;
        this.castReductionPerPiece = castReductionPerPiece;
        this.toukiDiscountPerPiece = toukiDiscountPerPiece;
        this.attackDamagePerPiece = attackDamagePerPiece;
        this.attackSpeedPerPiece = attackSpeedPerPiece;
        this.moveSpeedPerPiece = moveSpeedPerPiece;
    }

    public String getId() {
        return id;
    }

    public Archetype getArchetype() {
        return archetype;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public ChatFormatting getBadgeColor() {
        return badgeColor;
    }

    public Holder<ArmorMaterial> getMaterialHolder() {
        return materialSupplier.get();
    }

    public int getDurabilityMultiplier() {
        return durabilityMultiplier;
    }

    public boolean isFireResistant() {
        return fireResistant;
    }

    public MagicSchool getPrimarySchool() {
        return primarySchool;
    }

    public float getMaxManaPerPiece() {
        return maxManaPerPiece;
    }

    public float getManaRegenPerPiece() {
        return manaRegenPerPiece;
    }

    public float getSchoolDamagePerPiece() {
        return schoolDamagePerPiece;
    }

    public float getAllSchoolDamagePerPiece() {
        return allSchoolDamagePerPiece;
    }

    public float getManaDiscountPerPiece() {
        return manaDiscountPerPiece;
    }

    public float getCastReductionPerPiece() {
        return castReductionPerPiece;
    }

    public float getToukiDiscountPerPiece() {
        return toukiDiscountPerPiece;
    }

    public float getAttackDamagePerPiece() {
        return attackDamagePerPiece;
    }

    public float getAttackSpeedPerPiece() {
        return attackSpeedPerPiece;
    }

    public float getMoveSpeedPerPiece() {
        return moveSpeedPerPiece;
    }
}
