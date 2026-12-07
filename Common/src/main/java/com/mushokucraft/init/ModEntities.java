package com.mushokucraft.init;

import com.mushokucraft.combat.entity.ThrownSwordEntity;
import com.mushokucraft.entity.monster.ArcaneToadEntity;
import com.mushokucraft.entity.monster.DeadArcaneToadEntity;
import com.mushokucraft.entity.monster.DeadEntEntity;
import com.mushokucraft.entity.monster.DeadRedDragonEntity;
import com.mushokucraft.entity.monster.DeadSabertoothWolfEntity;
import com.mushokucraft.entity.monster.EntEntity;
import com.mushokucraft.entity.monster.RedDragonEntity;
import com.mushokucraft.entity.monster.SabertoothWolfEntity;
import com.mushokucraft.magic.entity.AirStrikeEntity;
import com.mushokucraft.magic.entity.FireballEntity;
import com.mushokucraft.magic.entity.RockBulletEntity;
import com.mushokucraft.magic.entity.WaterSliceEntity;
import com.mushokucraft.magic.entity.WaterballEntity;
import com.mushokucraft.magic.entity.IcicleBreakTargetEntity;
import com.mushokucraft.magic.entity.IcicleEntity;
import com.mushokucraft.magic.entity.CumulonimbusStormEntity;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create("mushokucraft", Registries.ENTITY_TYPE);
    public static final RegistrySupplier<EntityType<SabertoothWolfEntity>> SABERTOOTH_WOLF = ENTITIES.register("sabertooth_wolf", () -> EntityType.Builder.<SabertoothWolfEntity>of(SabertoothWolfEntity::new, MobCategory.MONSTER).sized(1.4f, 1.5f).clientTrackingRange(8).build("sabertooth_wolf"));
    public static final Supplier<EntityType<DeadSabertoothWolfEntity>> DEAD_SABERTOOTH_WOLF = ENTITIES.register("dead_sabertooth_wolf", () -> EntityType.Builder.<DeadSabertoothWolfEntity>of(DeadSabertoothWolfEntity::new, MobCategory.MISC).sized(1.6f, 0.5f).clientTrackingRange(8).build("dead_sabertooth_wolf"));
    public static final RegistrySupplier<EntityType<ArcaneToadEntity>> ARCANE_TOAD = ENTITIES.register("arcane_toad", () -> EntityType.Builder.<ArcaneToadEntity>of(ArcaneToadEntity::new, MobCategory.MONSTER).sized(1.4f, 1.3f).clientTrackingRange(8).build("arcane_toad"));
    public static final Supplier<EntityType<DeadArcaneToadEntity>> DEAD_ARCANE_TOAD = ENTITIES.register("dead_arcane_toad", () -> EntityType.Builder.<DeadArcaneToadEntity>of(DeadArcaneToadEntity::new, MobCategory.MISC).sized(1.5f, 0.5f).clientTrackingRange(8).build("dead_arcane_toad"));
    public static final RegistrySupplier<EntityType<EntEntity>> ENT = ENTITIES.register("ent", () -> EntityType.Builder.<EntEntity>of(EntEntity::new, MobCategory.MONSTER).sized(1.1f, 2.85f).clientTrackingRange(8).build("ent"));
    public static final Supplier<EntityType<DeadEntEntity>> DEAD_ENT = ENTITIES.register("dead_ent", () -> EntityType.Builder.<DeadEntEntity>of(DeadEntEntity::new, MobCategory.MISC).sized(2.0f, 0.7f).clientTrackingRange(8).build("dead_ent"));
    public static final RegistrySupplier<EntityType<RedDragonEntity>> RED_DRAGON = ENTITIES.register("red_dragon", () -> EntityType.Builder.<RedDragonEntity>of(RedDragonEntity::new, MobCategory.MONSTER).sized(3.8f, 3.4f).fireImmune().clientTrackingRange(16).build("red_dragon"));
    public static final Supplier<EntityType<DeadRedDragonEntity>> DEAD_RED_DRAGON = ENTITIES.register("dead_red_dragon", () -> EntityType.Builder.<DeadRedDragonEntity>of(DeadRedDragonEntity::new, MobCategory.MISC).sized(3.8f, 1.2f).fireImmune().clientTrackingRange(16).build("dead_red_dragon"));
    public static final Supplier<EntityType<WaterballEntity>> WATERBALL = ENTITIES.register("waterball", () -> EntityType.Builder.<WaterballEntity>of(WaterballEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(10).build("waterball"));
    public static final Supplier<EntityType<WaterSliceEntity>> WATER_SLICE = ENTITIES.register("water_slice", () -> EntityType.Builder.<WaterSliceEntity>of(WaterSliceEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(10).build("water_slice"));
    public static final Supplier<EntityType<FireballEntity>> FIREBALL = ENTITIES.register("fireball", () -> EntityType.Builder.<FireballEntity>of(FireballEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(10).build("fireball"));
    public static final Supplier<EntityType<RockBulletEntity>> ROCK_BULLET = ENTITIES.register("rockbullet", () -> EntityType.Builder.<RockBulletEntity>of(RockBulletEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(6).updateInterval(10).build("rockbullet"));
    public static final Supplier<EntityType<AirStrikeEntity>> AIR_STRIKE = ENTITIES.register("airstrike", () -> EntityType.Builder.<AirStrikeEntity>of(AirStrikeEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(4).updateInterval(10).build("airstrike"));
    public static final Supplier<EntityType<ThrownSwordEntity>> THROWN_SWORD = ENTITIES.register("thrown_sword", () -> EntityType.Builder.<ThrownSwordEntity>of(ThrownSwordEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(10).build("thrown_sword"));
    public static final Supplier<EntityType<IcicleBreakTargetEntity>> ICICLE_BREAK_TARGET = ENTITIES.register("icicle_break_target", () -> EntityType.Builder.<IcicleBreakTargetEntity>of(IcicleBreakTargetEntity::new, MobCategory.MISC).sized(6.0f, 0.1f).clientTrackingRange(10).updateInterval(2).build("icicle_break_target"));
    public static final Supplier<EntityType<IcicleEntity>> ICICLE_ENTITY = ENTITIES.register("icicle_entity", () -> EntityType.Builder.<IcicleEntity>of(IcicleEntity::new, MobCategory.MISC).sized(0.5f, 1.5f).clientTrackingRange(10).updateInterval(2).build("icicle_entity"));
    public static final Supplier<EntityType<CumulonimbusStormEntity>> CUMULONIMBUS_STORM = ENTITIES.register("cumulonimbus_storm", () -> EntityType.Builder.<CumulonimbusStormEntity>of(CumulonimbusStormEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(10).updateInterval(2).build("cumulonimbus_storm"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.FlamePillarEntity>> FLAME_PILLAR = ENTITIES.register("flame_pillar", () -> EntityType.Builder.<com.mushokucraft.magic.entity.FlamePillarEntity>of(com.mushokucraft.magic.entity.FlamePillarEntity::new, MobCategory.MISC).sized(4.0f, 8.0f).clientTrackingRange(10).updateInterval(2).build("flame_pillar"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.ExodusFlameEntity>> EXODUS_FLAME = ENTITIES.register("exodus_flame", () -> EntityType.Builder.<com.mushokucraft.magic.entity.ExodusFlameEntity>of(com.mushokucraft.magic.entity.ExodusFlameEntity::new, MobCategory.MISC).sized(1.5f, 1.5f).clientTrackingRange(10).updateInterval(2).build("exodus_flame"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.FlashoverEntity>> FLASHOVER = ENTITIES.register("flashover", () -> EntityType.Builder.<com.mushokucraft.magic.entity.FlashoverEntity>of(com.mushokucraft.magic.entity.FlashoverEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(10).updateInterval(2).build("flashover"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.EarthLanceEntity>> EARTH_LANCE = ENTITIES.register("earth_lance", () -> EntityType.Builder.<com.mushokucraft.magic.entity.EarthLanceEntity>of(com.mushokucraft.magic.entity.EarthLanceEntity::new, MobCategory.MISC).sized(1.5f, 3.5f).clientTrackingRange(10).updateInterval(2).build("earth_lance"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.StonePillarEntity>> STONE_PILLAR = ENTITIES.register("stone_pillar", () -> EntityType.Builder.<com.mushokucraft.magic.entity.StonePillarEntity>of(com.mushokucraft.magic.entity.StonePillarEntity::new, MobCategory.MISC).sized(3.0f, 10.0f).clientTrackingRange(10).updateInterval(2).build("stone_pillar"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.SandstormEntity>> SANDSTORM = ENTITIES.register("sandstorm", () -> EntityType.Builder.<com.mushokucraft.magic.entity.SandstormEntity>of(com.mushokucraft.magic.entity.SandstormEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(10).updateInterval(2).build("sandstorm"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.TornadoEntity>> TORNADO = ENTITIES.register("tornado", () -> EntityType.Builder.<com.mushokucraft.magic.entity.TornadoEntity>of(com.mushokucraft.magic.entity.TornadoEntity::new, MobCategory.MISC).sized(3.0f, 14.0f).clientTrackingRange(10).updateInterval(2).build("tornado"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.TyphoonEntity>> TYPHOON = ENTITIES.register("typhoon", () -> EntityType.Builder.<com.mushokucraft.magic.entity.TyphoonEntity>of(com.mushokucraft.magic.entity.TyphoonEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(10).updateInterval(2).build("typhoon"));
    public static final dev.architectury.registry.registries.RegistrySupplier<EntityType<com.mushokucraft.entity.NorthGodCloneEntity>> NORTH_GOD_CLONE = ENTITIES.register("north_god_clone", () -> EntityType.Builder.<com.mushokucraft.entity.NorthGodCloneEntity>of(com.mushokucraft.entity.NorthGodCloneEntity::new, MobCategory.MISC).sized(0.6f, 1.8f).clientTrackingRange(8).build("north_god_clone"));
    public static final dev.architectury.registry.registries.RegistrySupplier<EntityType<com.mushokucraft.entity.NorthGodSmokeBombEntity>> NORTH_GOD_SMOKE_BOMB = ENTITIES.register("north_god_smoke_bomb", () -> EntityType.Builder.<com.mushokucraft.entity.NorthGodSmokeBombEntity>of(com.mushokucraft.entity.NorthGodSmokeBombEntity::new, MobCategory.MISC).sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10).build("north_god_smoke_bomb"));
    public static final dev.architectury.registry.registries.RegistrySupplier<EntityType<com.mushokucraft.entity.NorthGodSmokeCloudEntity>> NORTH_GOD_SMOKE_CLOUD = ENTITIES.register("north_god_smoke_cloud", () -> EntityType.Builder.<com.mushokucraft.entity.NorthGodSmokeCloudEntity>of(com.mushokucraft.entity.NorthGodSmokeCloudEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(8).updateInterval(2).build("north_god_smoke_cloud"));
    public static final dev.architectury.registry.registries.RegistrySupplier<EntityType<com.mushokucraft.entity.WaterGodDomeEntity>> WATER_GOD_DOME = ENTITIES.register("water_god_dome", () -> EntityType.Builder.<com.mushokucraft.entity.WaterGodDomeEntity>of(com.mushokucraft.entity.WaterGodDomeEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(10).updateInterval(2).build("water_god_dome"));

    // Barrier Magic School Entities
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.AegisWardEntity>> AEGIS_WARD = ENTITIES.register("aegis_ward", () -> EntityType.Builder.<com.mushokucraft.magic.entity.AegisWardEntity>of(com.mushokucraft.magic.entity.AegisWardEntity::new, MobCategory.MISC).sized(1.2f, 2.0f).clientTrackingRange(10).updateInterval(2).build("aegis_ward"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.RunicBulwarkEntity>> RUNIC_BULWARK = ENTITIES.register("runic_bulwark", () -> EntityType.Builder.<com.mushokucraft.magic.entity.RunicBulwarkEntity>of(com.mushokucraft.magic.entity.RunicBulwarkEntity::new, MobCategory.MISC).sized(3.0f, 2.5f).clientTrackingRange(10).updateInterval(2).build("runic_bulwark"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.DisturbMagicEntity>> DISTURB_MAGIC = ENTITIES.register("disturb_magic", () -> EntityType.Builder.<com.mushokucraft.magic.entity.DisturbMagicEntity>of(com.mushokucraft.magic.entity.DisturbMagicEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(10).updateInterval(1).build("disturb_magic"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.SanctuaryDomeEntity>> SANCTUARY_DOME = ENTITIES.register("sanctuary_dome", () -> EntityType.Builder.<com.mushokucraft.magic.entity.SanctuaryDomeEntity>of(com.mushokucraft.magic.entity.SanctuaryDomeEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(12).updateInterval(2).build("sanctuary_dome"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.AbsoluteBastionEntity>> ABSOLUTE_BASTION = ENTITIES.register("absolute_bastion", () -> EntityType.Builder.<com.mushokucraft.magic.entity.AbsoluteBastionEntity>of(com.mushokucraft.magic.entity.AbsoluteBastionEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(12).updateInterval(2).build("absolute_bastion"));

    // Healing Magic School Entities
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.HealingOrbEntity>> HEALING_ORB = ENTITIES.register("healing_orb", () -> EntityType.Builder.<com.mushokucraft.magic.entity.HealingOrbEntity>of(com.mushokucraft.magic.entity.HealingOrbEntity::new, MobCategory.MISC).sized(1.0f, 1.8f).clientTrackingRange(10).updateInterval(2).build("healing_orb"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.ExHealingEntity>> EX_HEALING = ENTITIES.register("ex_healing", () -> EntityType.Builder.<com.mushokucraft.magic.entity.ExHealingEntity>of(com.mushokucraft.magic.entity.ExHealingEntity::new, MobCategory.MISC).sized(1.2f, 2.0f).clientTrackingRange(10).updateInterval(2).build("ex_healing"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.HighHealingEntity>> HIGH_HEALING = ENTITIES.register("high_healing", () -> EntityType.Builder.<com.mushokucraft.magic.entity.HighHealingEntity>of(com.mushokucraft.magic.entity.HighHealingEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(12).updateInterval(2).build("high_healing"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.SaintHealingEntity>> SAINT_HEALING = ENTITIES.register("saint_healing", () -> EntityType.Builder.<com.mushokucraft.magic.entity.SaintHealingEntity>of(com.mushokucraft.magic.entity.SaintHealingEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(12).updateInterval(2).build("saint_healing"));

    // King-Tier (Rank 5) Spell Entities
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.LightningKingEntity>> LIGHTNING_KING = ENTITIES.register("lightning_king", () -> EntityType.Builder.<com.mushokucraft.magic.entity.LightningKingEntity>of(com.mushokucraft.magic.entity.LightningKingEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(12).updateInterval(2).build("lightning_king"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.SolarProminenceEntity>> SOLAR_PROMINENCE = ENTITIES.register("solar_prominence", () -> EntityType.Builder.<com.mushokucraft.magic.entity.SolarProminenceEntity>of(com.mushokucraft.magic.entity.SolarProminenceEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(12).updateInterval(2).build("solar_prominence"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.TectonicCataclysmEntity>> TECTONIC_CATACLYSM = ENTITIES.register("tectonic_cataclysm", () -> EntityType.Builder.<com.mushokucraft.magic.entity.TectonicCataclysmEntity>of(com.mushokucraft.magic.entity.TectonicCataclysmEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(12).updateInterval(2).build("tectonic_cataclysm"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.TempestVortexEntity>> TEMPEST_VORTEX = ENTITIES.register("tempest_vortex", () -> EntityType.Builder.<com.mushokucraft.magic.entity.TempestVortexEntity>of(com.mushokucraft.magic.entity.TempestVortexEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(12).updateInterval(2).build("tempest_vortex"));
    public static final Supplier<EntityType<com.mushokucraft.magic.entity.DivineRevivalEntity>> DIVINE_REVIVAL = ENTITIES.register("divine_revival", () -> EntityType.Builder.<com.mushokucraft.magic.entity.DivineRevivalEntity>of(com.mushokucraft.magic.entity.DivineRevivalEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(12).updateInterval(2).build("divine_revival"));

    // --- Dungeon Mobs, Bosses & Auxiliary Entities ---
    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.RiftStalkerEntity>> RIFT_STALKER = ENTITIES.register("rift_stalker",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.RiftStalkerEntity>of(com.mushokucraft.entity.monster.RiftStalkerEntity::new, MobCategory.MONSTER)
                    .sized(1.1f, 1.35f).clientTrackingRange(10).build("rift_stalker"));
    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.WarpSentinelEntity>> WARP_SENTINEL = ENTITIES.register("warp_sentinel",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.WarpSentinelEntity>of(com.mushokucraft.entity.monster.WarpSentinelEntity::new, MobCategory.MONSTER)
                    .sized(0.95f, 2.15f).clientTrackingRange(10).build("warp_sentinel"));
    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.ManatiteHydraEntity>> MANATITE_HYDRA = ENTITIES.register("manatite_hydra",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.ManatiteHydraEntity>of(com.mushokucraft.entity.monster.ManatiteHydraEntity::new, MobCategory.MONSTER)
                    .sized(2.6f, 2.8f).clientTrackingRange(10).build("manatite_hydra"));
    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.LivingAegisEntity>> LIVING_AEGIS = ENTITIES.register("living_aegis",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.LivingAegisEntity>of(com.mushokucraft.entity.monster.LivingAegisEntity::new, MobCategory.MONSTER)
                    .sized(1.1f, 2.2f).clientTrackingRange(10).build("living_aegis"));
    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.SealWeaverEntity>> SEAL_WEAVER = ENTITIES.register("seal_weaver",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.SealWeaverEntity>of(com.mushokucraft.entity.monster.SealWeaverEntity::new, MobCategory.MONSTER)
                    .sized(0.95f, 2.15f).clientTrackingRange(10).build("seal_weaver"));
    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.BastionArchonEntity>> BASTION_ARCHON = ENTITIES.register("bastion_archon",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.BastionArchonEntity>of(com.mushokucraft.entity.monster.BastionArchonEntity::new, MobCategory.MONSTER)
                    .sized(1.6f, 3.75f).clientTrackingRange(10).build("bastion_archon"));

    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.DeadRiftStalkerEntity>> DEAD_RIFT_STALKER = ENTITIES.register("dead_rift_stalker",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.DeadRiftStalkerEntity>of(com.mushokucraft.entity.monster.DeadRiftStalkerEntity::new, MobCategory.MISC)
                    .sized(1.4f, 0.7f).clientTrackingRange(8).build("dead_rift_stalker"));
    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.DeadWarpSentinelEntity>> DEAD_WARP_SENTINEL = ENTITIES.register("dead_warp_sentinel",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.DeadWarpSentinelEntity>of(com.mushokucraft.entity.monster.DeadWarpSentinelEntity::new, MobCategory.MISC)
                    .sized(1.5f, 0.65f).clientTrackingRange(8).build("dead_warp_sentinel"));
    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.DeadManatiteHydraEntity>> DEAD_MANATITE_HYDRA = ENTITIES.register("dead_manatite_hydra",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.DeadManatiteHydraEntity>of(com.mushokucraft.entity.monster.DeadManatiteHydraEntity::new, MobCategory.MISC)
                    .sized(2.8f, 1.1f).clientTrackingRange(10).build("dead_manatite_hydra"));
    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.DeadLivingAegisEntity>> DEAD_LIVING_AEGIS = ENTITIES.register("dead_living_aegis",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.DeadLivingAegisEntity>of(com.mushokucraft.entity.monster.DeadLivingAegisEntity::new, MobCategory.MISC)
                    .sized(1.6f, 0.7f).clientTrackingRange(8).build("dead_living_aegis"));
    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.DeadSealWeaverEntity>> DEAD_SEAL_WEAVER = ENTITIES.register("dead_seal_weaver",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.DeadSealWeaverEntity>of(com.mushokucraft.entity.monster.DeadSealWeaverEntity::new, MobCategory.MISC)
                    .sized(1.5f, 0.65f).clientTrackingRange(8).build("dead_seal_weaver"));
    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.DeadBastionArchonEntity>> DEAD_BASTION_ARCHON = ENTITIES.register("dead_bastion_archon",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.DeadBastionArchonEntity>of(com.mushokucraft.entity.monster.DeadBastionArchonEntity::new, MobCategory.MISC)
                    .sized(2.2f, 1.0f).clientTrackingRange(10).build("dead_bastion_archon"));

    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.BarrierPylonEntity>> BARRIER_PYLON = ENTITIES.register("barrier_pylon",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.BarrierPylonEntity>of(com.mushokucraft.entity.monster.BarrierPylonEntity::new, MobCategory.MISC)
                    .sized(0.9f, 1.8f).clientTrackingRange(10).build("barrier_pylon"));
    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.SpatialRiftEntity>> SPATIAL_RIFT = ENTITIES.register("spatial_rift",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.SpatialRiftEntity>of(com.mushokucraft.entity.monster.SpatialRiftEntity::new, MobCategory.MISC)
                    .sized(1.4f, 0.4f).clientTrackingRange(10).updateInterval(2).build("spatial_rift"));
    public static final RegistrySupplier<EntityType<com.mushokucraft.entity.monster.BarrierSnareEntity>> BARRIER_SNARE = ENTITIES.register("barrier_snare",
            () -> EntityType.Builder.<com.mushokucraft.entity.monster.BarrierSnareEntity>of(com.mushokucraft.entity.monster.BarrierSnareEntity::new, MobCategory.MISC)
                    .sized(1.6f, 2.2f).clientTrackingRange(10).updateInterval(2).build("barrier_snare"));

    public static void register() {
        ENTITIES.register();
    }
}


