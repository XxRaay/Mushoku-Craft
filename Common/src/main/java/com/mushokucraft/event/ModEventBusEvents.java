package com.mushokucraft.event;

import com.mushokucraft.entity.monster.ArcaneToadEntity;
import com.mushokucraft.entity.monster.EntEntity;
import com.mushokucraft.entity.monster.RedDragonEntity;
import com.mushokucraft.entity.monster.SabertoothWolfEntity;
import com.mushokucraft.init.ModEntities;
import dev.architectury.registry.level.entity.SpawnPlacementsRegistry;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;

import dev.architectury.registry.level.entity.EntityAttributeRegistry;


public class ModEventBusEvents {
    public static void register() {
        EntityAttributeRegistry.register(ModEntities.SABERTOOTH_WOLF, SabertoothWolfEntity::createAttributes);
        EntityAttributeRegistry.register(ModEntities.ARCANE_TOAD, ArcaneToadEntity::createAttributes);
        EntityAttributeRegistry.register(ModEntities.ENT, EntEntity::createAttributes);
        EntityAttributeRegistry.register(ModEntities.RED_DRAGON, RedDragonEntity::createAttributes);
        EntityAttributeRegistry.register(ModEntities.NORTH_GOD_CLONE, com.mushokucraft.entity.NorthGodCloneEntity::createAttributes);
        EntityAttributeRegistry.register(ModEntities.RIFT_STALKER, com.mushokucraft.entity.monster.RiftStalkerEntity::createAttributes);
        EntityAttributeRegistry.register(ModEntities.WARP_SENTINEL, com.mushokucraft.entity.monster.WarpSentinelEntity::createAttributes);
        EntityAttributeRegistry.register(ModEntities.MANATITE_HYDRA, com.mushokucraft.entity.monster.ManatiteHydraEntity::createAttributes);
        EntityAttributeRegistry.register(ModEntities.LIVING_AEGIS, com.mushokucraft.entity.monster.LivingAegisEntity::createAttributes);
        EntityAttributeRegistry.register(ModEntities.SEAL_WEAVER, com.mushokucraft.entity.monster.SealWeaverEntity::createAttributes);
        EntityAttributeRegistry.register(ModEntities.BASTION_ARCHON, com.mushokucraft.entity.monster.BastionArchonEntity::createAttributes);
        EntityAttributeRegistry.register(ModEntities.BARRIER_PYLON, com.mushokucraft.entity.monster.BarrierPylonEntity::createAttributes);
        SpawnPlacementsRegistry.register(ModEntities.SABERTOOTH_WOLF, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SabertoothWolfEntity::checkSabertoothSpawnRules);
        SpawnPlacementsRegistry.register(ModEntities.ARCANE_TOAD, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ArcaneToadEntity::checkArcaneToadSpawnRules);
        SpawnPlacementsRegistry.register(ModEntities.ENT, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EntEntity::checkEntSpawnRules);
        SpawnPlacementsRegistry.register(ModEntities.RED_DRAGON, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, RedDragonEntity::checkRedDragonSpawnRules);
    }
}


