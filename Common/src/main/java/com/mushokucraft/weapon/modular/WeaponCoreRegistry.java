package com.mushokucraft.weapon.modular;

import com.mushokucraft.init.ModItems;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class WeaponCoreRegistry {
    private static final Map<String, WeaponCoreType> CORES = new LinkedHashMap<>();

    public static final WeaponCoreType SABERTOOTH_WOLF = register(new WeaponCoreType(
            "sabertooth_wolf",
            "item.mushokucraft.sabertooth_core",
            0xFF6600,
            "core.mushokucraft.sabertooth_wolf.perk",
            "core.mushokucraft.sabertooth_wolf.desc"
    ));

    public static final WeaponCoreType ARCANE_TOAD = register(new WeaponCoreType(
            "arcane_toad",
            "item.mushokucraft.arcane_toad_core",
            0x38D996,
            "core.mushokucraft.arcane_toad.perk",
            "core.mushokucraft.arcane_toad.desc"
    ));

    public static final WeaponCoreType ENT = register(new WeaponCoreType(
            "ent",
            "item.mushokucraft.ent_core",
            0x4EA832,
            "core.mushokucraft.ent.perk",
            "core.mushokucraft.ent.desc"
    ));

    public static final WeaponCoreType RED_DRAGON = register(new WeaponCoreType(
            "red_dragon",
            "item.mushokucraft.red_dragon_core",
            0xFF3B1F,
            "core.mushokucraft.red_dragon.perk",
            "core.mushokucraft.red_dragon.desc"
    ));

    public static final WeaponCoreType RIFT_STALKER = register(new WeaponCoreType(
            "rift_stalker",
            "item.mushokucraft.rift_stalker_core",
            0xB954FF,
            "core.mushokucraft.rift_stalker.perk",
            "core.mushokucraft.rift_stalker.desc"
    ));

    public static final WeaponCoreType MANATITE_HYDRA = register(new WeaponCoreType(
            "manatite_hydra",
            "item.mushokucraft.manatite_hydra_core",
            0x9333EA,
            "core.mushokucraft.manatite_hydra.perk",
            "core.mushokucraft.manatite_hydra.desc"
    ));

    public static final WeaponCoreType LIVING_AEGIS = register(new WeaponCoreType(
            "living_aegis",
            "item.mushokucraft.living_aegis_core",
            0x38BDF8,
            "core.mushokucraft.living_aegis.perk",
            "core.mushokucraft.living_aegis.desc"
    ));

    public static final WeaponCoreType BASTION_ARCHON = register(new WeaponCoreType(
            "bastion_archon",
            "item.mushokucraft.bastion_archon_core",
            0xFACC15,
            "core.mushokucraft.bastion_archon.perk",
            "core.mushokucraft.bastion_archon.desc"
    ));

    public static WeaponCoreType register(WeaponCoreType core) {
        CORES.put(core.getId(), core);
        return core;
    }

    public static WeaponCoreType get(String id) {
        if (id == null) return null;
        return CORES.get(id.toLowerCase());
    }

    public static Collection<WeaponCoreType> getAll() {
        return Collections.unmodifiableCollection(CORES.values());
    }

    public static WeaponCoreType fromItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        if (stack.is(ModItems.SABERTOOTH_CORE.get())) {
            return SABERTOOTH_WOLF;
        }
        if (stack.is(ModItems.ARCANE_TOAD_CORE.get())) {
            return ARCANE_TOAD;
        }
        if (stack.is(ModItems.ENT_CORE.get())) {
            return ENT;
        }
        if (stack.is(ModItems.RED_DRAGON_CORE.get())) {
            return RED_DRAGON;
        }
        if (stack.is(ModItems.RIFT_STALKER_CORE.get())) {
            return RIFT_STALKER;
        }
        if (stack.is(ModItems.MANATITE_HYDRA_CORE.get())) {
            return MANATITE_HYDRA;
        }
        if (stack.is(ModItems.LIVING_AEGIS_CORE.get())) {
            return LIVING_AEGIS;
        }
        if (stack.is(ModItems.BASTION_ARCHON_CORE.get())) {
            return BASTION_ARCHON;
        }
        return null;
    }
}
