package com.mushokucraft.init;

import com.mushokucraft.magic.MagicSchool;
import com.mushokucraft.magic.Spell;
import com.mushokucraft.magic.SpellRank;
import net.minecraft.resources.ResourceLocation;
import java.util.HashMap;
import java.util.Map;

public class ModSpells {
    public static final Map<ResourceLocation, Spell> SPELLS = new HashMap<>();

    public static final Spell WATERBALL = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "waterball"), MagicSchool.WATER, SpellRank.ELEMENTARY)
            .castTime(com.mushokucraft.config.MushokuConfig.WATERBALL_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.WATERBALL_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.WATERBALL_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.waterball.incantation")
            .projectile(com.mushokucraft.magic.entity.WaterballEntity::new, 1.5f, 1.0f)
            .build());

    public static final Spell FIREBALL = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "fireball"), MagicSchool.FIRE, SpellRank.ELEMENTARY)
            .castTime(com.mushokucraft.config.MushokuConfig.FIREBALL_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.FIREBALL_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.FIREBALL_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.fireball.incantation")
            .projectile(com.mushokucraft.magic.entity.FireballEntity::new, 1.5f, 1.0f)
            .build());

    public static final Spell FLAME_PILLAR = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "flame_pillar"), MagicSchool.FIRE, SpellRank.INTERMEDIATE)
            .castTime(com.mushokucraft.config.MushokuConfig.FLAME_PILLAR_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.FLAME_PILLAR_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.FLAME_PILLAR_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.flame_pillar.incantation")
            .channeled(false)
            .projectile(com.mushokucraft.magic.entity.FlamePillarEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell EXODUS_FLAME = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "exodus_flame"), MagicSchool.FIRE, SpellRank.ADVANCED)
            .castTime(com.mushokucraft.config.MushokuConfig.EXODUS_FLAME_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.EXODUS_FLAME_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.EXODUS_FLAME_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.exodus_flame.incantation")
            .channeled(false)
            .projectile(com.mushokucraft.magic.entity.ExodusFlameEntity::new, com.mushokucraft.config.MushokuConfig.EXODUS_FLAME_SPEED.get().floatValue(), 0.2f)
            .build());

    public static final Spell FLASHOVER = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "flashover"), MagicSchool.FIRE, SpellRank.SAINT)
            .castTime(com.mushokucraft.config.MushokuConfig.FLASHOVER_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.FLASHOVER_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.FLASHOVER_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.flashover.incantation")
            .channeled(true)
            .projectile(com.mushokucraft.magic.entity.FlashoverEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell WATER_SLICE = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "water_slice"), MagicSchool.WATER, SpellRank.INTERMEDIATE)
            .castTime(com.mushokucraft.config.MushokuConfig.WATER_SLICE_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.WATER_SLICE_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.WATER_SLICE_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.water_slice.incantation")
            .projectile(com.mushokucraft.magic.entity.WaterSliceEntity::new, 3.0f, 0.0f)
            .build());

    public static final Spell ROCK_BULLET = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "rockbullet"), MagicSchool.EARTH, SpellRank.ELEMENTARY)
            .castTime(com.mushokucraft.config.MushokuConfig.ROCK_BULLET_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.ROCK_BULLET_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.ROCK_BULLET_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.rockbullet.incantation")
            .projectile(com.mushokucraft.magic.entity.RockBulletEntity::new, 2.0f, 0.5f)
            .build());

    public static final Spell EARTH_LANCE = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "earth_lance"), MagicSchool.EARTH, SpellRank.INTERMEDIATE)
            .castTime(com.mushokucraft.config.MushokuConfig.EARTH_LANCE_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.EARTH_LANCE_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.EARTH_LANCE_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.earth_lance.incantation")
            .channeled(false)
            .projectile(com.mushokucraft.magic.entity.EarthLanceEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell STONE_PILLAR = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "stone_pillar"), MagicSchool.EARTH, SpellRank.ADVANCED)
            .castTime(com.mushokucraft.config.MushokuConfig.STONE_PILLAR_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.STONE_PILLAR_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.STONE_PILLAR_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.stone_pillar.incantation")
            .channeled(false)
            .projectile(com.mushokucraft.magic.entity.StonePillarEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell SANDSTORM = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "sandstorm"), MagicSchool.EARTH, SpellRank.SAINT)
            .castTime(com.mushokucraft.config.MushokuConfig.SANDSTORM_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.SANDSTORM_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.SANDSTORM_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.sandstorm.incantation")
            .channeled(true)
            .projectile(com.mushokucraft.magic.entity.SandstormEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell AIR_STRIKE = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "airstrike"), MagicSchool.WIND, SpellRank.ELEMENTARY)
            .castTime(com.mushokucraft.config.MushokuConfig.AIR_STRIKE_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.AIR_STRIKE_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.AIR_STRIKE_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.airstrike.incantation")
            .projectile(com.mushokucraft.magic.entity.AirStrikeEntity::new, 2.5f, 0.0f)
            .build());

    public static final Spell ICICLE_BREAK = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "icicle_break"), MagicSchool.WATER, SpellRank.ADVANCED)
            .castTime(com.mushokucraft.config.MushokuConfig.ICICLE_BREAK_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.ICICLE_BREAK_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.ICICLE_BREAK_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.icicle_break.incantation")
            .channeled(false)
            .projectile(com.mushokucraft.magic.entity.IcicleBreakTargetEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell CUMULONIMBUS = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "cumulonimbus"), MagicSchool.WATER, SpellRank.SAINT)
            .castTime(com.mushokucraft.config.MushokuConfig.CUMULONIMBUS_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.CUMULONIMBUS_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.CUMULONIMBUS_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.cumulonimbus.incantation")
            .channeled(true)
            .projectile(com.mushokucraft.magic.entity.CumulonimbusStormEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell LONGSWORD_LIGHT = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "longsword_light"), MagicSchool.SWORD_ARTS, SpellRank.ADVANCED)
            .castTime(0f).manaCost(0f).fizzleChance(0f)
            .incantation("spell.mushokucraft.longsword_light.incantation")
            .build());

    public static final Spell LONGSWORD_SILENCE = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "longsword_of_silence"), MagicSchool.SWORD_ARTS, SpellRank.ADVANCED)
            .castTime(0f).manaCost(0f).fizzleChance(0f)
            .incantation("spell.mushokucraft.longsword_of_silence.incantation")
            .build());

    public static final Spell NORTH_GOD_FEINT = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "north_god_feint"), MagicSchool.SWORD_ARTS, SpellRank.ADVANCED)
            .castTime(0f).manaCost(0f).fizzleChance(0f)
            .incantation("spell.mushokucraft.north_god_feint.incantation")
            .build());

    public static final Spell NORTH_GOD_SMOKE_CLONES = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "north_god_smoke_clones"), MagicSchool.SWORD_ARTS, SpellRank.ADVANCED)
            .castTime(0f).manaCost(0f).fizzleChance(0f)
            .incantation("spell.mushokucraft.north_god_smoke_clones.incantation")
            .build());

    public static final Spell WATER_GOD_TACHINAGI = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "water_god_tachinagi"), MagicSchool.SWORD_ARTS, SpellRank.ADVANCED)
            .castTime(0f).manaCost(0f).fizzleChance(0f)
            .incantation("spell.mushokucraft.water_god_tachinagi.incantation")
            .build());

    public static final Spell WATER_GOD_DOMAIN = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "water_god_domain"), MagicSchool.SWORD_ARTS, SpellRank.ADVANCED)
            .castTime(0f).manaCost(0f).fizzleChance(0f)
            .incantation("spell.mushokucraft.water_god_domain.incantation")
            .build());

    public static final Spell AIR_CUSHION = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "air_cushion"), MagicSchool.WIND, SpellRank.INTERMEDIATE)
            .castTime(com.mushokucraft.config.MushokuConfig.AIR_CUSHION_CAST_TIME_TICKS.get().floatValue())
            .manaCost(0f)
            .fizzleChance(com.mushokucraft.config.MushokuConfig.AIR_CUSHION_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.air_cushion.incantation")
            .action((level, player, spell) -> {
                if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
                    com.mushokucraft.magic.AirCushionManager.toggle(sp);
                }
            })
            .build());

    public static final Spell TORNADO = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "tornado"), MagicSchool.WIND, SpellRank.ADVANCED)
            .castTime(com.mushokucraft.config.MushokuConfig.TORNADO_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.TORNADO_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.TORNADO_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.tornado.incantation")
            .channeled(false)
            .projectile(com.mushokucraft.magic.entity.TornadoEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell TYPHOON = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "typhoon"), MagicSchool.WIND, SpellRank.SAINT)
            .castTime(com.mushokucraft.config.MushokuConfig.TYPHOON_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.TYPHOON_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.TYPHOON_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.typhoon.incantation")
            .channeled(true)
            .projectile(com.mushokucraft.magic.entity.TyphoonEntity::new, 0.0f, 0.0f)
            .build());

    // Barrier Magic School (Additional School: Elementary -> Saint + Disturb Magic)
    public static final Spell AEGIS_WARD = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "aegis_ward"), MagicSchool.BARRIER, SpellRank.ELEMENTARY)
            .castTime(com.mushokucraft.config.MushokuConfig.AEGIS_WARD_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.AEGIS_WARD_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.AEGIS_WARD_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.aegis_ward.incantation")
            .projectile(com.mushokucraft.magic.entity.AegisWardEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell RUNIC_BULWARK = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "runic_bulwark"), MagicSchool.BARRIER, SpellRank.INTERMEDIATE)
            .castTime(com.mushokucraft.config.MushokuConfig.RUNIC_BULWARK_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.RUNIC_BULWARK_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.RUNIC_BULWARK_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.runic_bulwark.incantation")
            .projectile(com.mushokucraft.magic.entity.RunicBulwarkEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell DISTURB_MAGIC = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "disturb_magic"), MagicSchool.BARRIER, SpellRank.INTERMEDIATE)
            .castTime(com.mushokucraft.config.MushokuConfig.DISTURB_MAGIC_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.DISTURB_MAGIC_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.DISTURB_MAGIC_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.disturb_magic.incantation")
            .projectile(com.mushokucraft.magic.entity.DisturbMagicEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell SANCTUARY_DOME = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "sanctuary_dome"), MagicSchool.BARRIER, SpellRank.ADVANCED)
            .castTime(com.mushokucraft.config.MushokuConfig.SANCTUARY_DOME_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.SANCTUARY_DOME_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.SANCTUARY_DOME_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.sanctuary_dome.incantation")
            .projectile(com.mushokucraft.magic.entity.SanctuaryDomeEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell ABSOLUTE_BASTION = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "absolute_bastion"), MagicSchool.BARRIER, SpellRank.SAINT)
            .castTime(com.mushokucraft.config.MushokuConfig.ABSOLUTE_BASTION_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.ABSOLUTE_BASTION_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.ABSOLUTE_BASTION_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.absolute_bastion.incantation")
            .channeled(true)
            .projectile(com.mushokucraft.magic.entity.AbsoluteBastionEntity::new, 0.0f, 0.0f)
            .build());

    // Healing Magic School (Additional Support School: Elementary -> Saint)
    public static final Spell HEALING = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "healing"), MagicSchool.HEALING, SpellRank.ELEMENTARY)
            .castTime(com.mushokucraft.config.MushokuConfig.HEALING_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.HEALING_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.HEALING_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.healing.incantation")
            .projectile(com.mushokucraft.magic.entity.HealingOrbEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell EX_HEALING = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "ex_healing"), MagicSchool.HEALING, SpellRank.INTERMEDIATE)
            .castTime(com.mushokucraft.config.MushokuConfig.EX_HEALING_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.EX_HEALING_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.EX_HEALING_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.ex_healing.incantation")
            .projectile(com.mushokucraft.magic.entity.ExHealingEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell HIGH_HEALING = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "high_healing"), MagicSchool.HEALING, SpellRank.ADVANCED)
            .castTime(com.mushokucraft.config.MushokuConfig.HIGH_HEALING_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.HIGH_HEALING_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.HIGH_HEALING_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.high_healing.incantation")
            .projectile(com.mushokucraft.magic.entity.HighHealingEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell SAINT_HEALING = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "saint_healing"), MagicSchool.HEALING, SpellRank.SAINT)
            .castTime(com.mushokucraft.config.MushokuConfig.SAINT_HEALING_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.SAINT_HEALING_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.SAINT_HEALING_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.saint_healing.incantation")
            .channeled(true)
            .projectile(com.mushokucraft.magic.entity.SaintHealingEntity::new, 0.0f, 0.0f)
            .build());

    // ==========================================
    // King-Tier (Rank 5) Spells (All Schools except Barrier)
    // ==========================================
    public static final Spell LIGHTNING = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "lightning"), MagicSchool.WATER, SpellRank.KING)
            .castTime(com.mushokucraft.config.MushokuConfig.LIGHTNING_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.LIGHTNING_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.LIGHTNING_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.lightning.incantation")
            .projectile(com.mushokucraft.magic.entity.LightningKingEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell SOLAR_PROMINENCE = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "solar_prominence"), MagicSchool.FIRE, SpellRank.KING)
            .castTime(com.mushokucraft.config.MushokuConfig.SOLAR_PROMINENCE_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.SOLAR_PROMINENCE_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.SOLAR_PROMINENCE_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.solar_prominence.incantation")
            .projectile(com.mushokucraft.magic.entity.SolarProminenceEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell TECTONIC_CATACLYSM = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "tectonic_cataclysm"), MagicSchool.EARTH, SpellRank.KING)
            .castTime(com.mushokucraft.config.MushokuConfig.TECTONIC_CATACLYSM_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.TECTONIC_CATACLYSM_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.TECTONIC_CATACLYSM_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.tectonic_cataclysm.incantation")
            .projectile(com.mushokucraft.magic.entity.TectonicCataclysmEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell TEMPEST_VORTEX = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "tempest_vortex"), MagicSchool.WIND, SpellRank.KING)
            .castTime(com.mushokucraft.config.MushokuConfig.TEMPEST_VORTEX_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.TEMPEST_VORTEX_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.TEMPEST_VORTEX_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.tempest_vortex.incantation")
            .projectile(com.mushokucraft.magic.entity.TempestVortexEntity::new, 0.0f, 0.0f)
            .build());

    public static final Spell DIVINE_REVIVAL = register(new Spell.Builder(
            ResourceLocation.fromNamespaceAndPath("mushokucraft", "divine_revival"), MagicSchool.HEALING, SpellRank.KING)
            .castTime(com.mushokucraft.config.MushokuConfig.DIVINE_REVIVAL_CAST_TIME_TICKS.get().floatValue())
            .manaCost(com.mushokucraft.config.MushokuConfig.DIVINE_REVIVAL_MANA_COST.get().floatValue())
            .fizzleChance(com.mushokucraft.config.MushokuConfig.DIVINE_REVIVAL_FIZZLE_CHANCE.get().floatValue())
            .incantation("spell.mushokucraft.divine_revival.incantation")
            .projectile(com.mushokucraft.magic.entity.DivineRevivalEntity::new, 0.0f, 0.0f)
            .build());

    private static Spell register(Spell spell) {
        SPELLS.put(spell.getId(), spell);
        return spell;
    }
}





