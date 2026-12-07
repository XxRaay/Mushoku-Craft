package com.mushokucraft.accessory;

import com.mushokucraft.magic.MagicSchool;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class AccessoryHelper {

    @FunctionalInterface
    public interface AccessoryProvider {
        List<ItemStack> getAccessories(LivingEntity entity);
    }

    private static AccessoryProvider provider = null;

    public static void registerProvider(AccessoryProvider customProvider) {
        provider = customProvider;
    }

    public static List<ItemStack> getEquippedAccessories(LivingEntity entity) {
        List<ItemStack> list = new ArrayList<>();
        if (entity == null) return list;

        if (provider != null) {
            try {
                list.addAll(provider.getAccessories(entity));
            } catch (Throwable ignored) {}
        }

        // Fallback for environments without Curios or if offhand holds an accessory
        if (list.isEmpty()) {
            if (entity.getOffhandItem().getItem() instanceof AccessoryItem) {
                list.add(entity.getOffhandItem());
            }
        }

        return list;
    }

    public static float getMaxManaBonus(Player player) {
        float total = 0f;
        for (ItemStack stack : getEquippedAccessories(player)) {
            if (stack.getItem() instanceof AccessoryItem acc) {
                total += acc.getMaxManaBonus();
            }
        }
        total += com.mushokucraft.staff.StaffHelper.getMaxManaBonus(player);
        total += com.mushokucraft.armor.ArmorHelper.getMaxManaBonus(player);
        total += com.mushokucraft.effect.ManaBoostEffect.getBonus(player);
        return total;
    }

    public static float getManaRegenBonus(Player player) {
        float total = 0f;
        for (ItemStack stack : getEquippedAccessories(player)) {
            if (stack.getItem() instanceof AccessoryItem acc) {
                total += acc.getManaRegenBonus();
                // Rain / Water synergy for ring of eternal tempest
                if ("tempest_vortex".equals(acc.getPassiveId()) && (player.isInWaterOrRain() || player.isInWater())) {
                    total += 3.5f; // Double regen in storm/water
                }
            }
        }
        total += com.mushokucraft.staff.StaffHelper.getManaRegenBonus(player);
        total += com.mushokucraft.armor.ArmorHelper.getManaRegenBonus(player);
        return total;
    }

    public static float getSchoolDamageMultiplier(net.minecraft.world.entity.Entity caster, MagicSchool school) {
        if (!(caster instanceof LivingEntity living)) return 1.0f;
        float bonus = 0.0f;
        for (ItemStack stack : getEquippedAccessories(living)) {
            if (stack.getItem() instanceof AccessoryItem acc) {
                bonus += acc.getSchoolDamageBonus(school);
                bonus += acc.getAllSchoolDamageBonus();
            }
        }
        bonus += com.mushokucraft.staff.StaffHelper.getSchoolDamageBonus(living, school);
        bonus += com.mushokucraft.armor.ArmorHelper.getSchoolDamageBonus(living, school);
        return (1.0f + bonus) * com.mushokucraft.effect.MagicPotencyEffect.getDamageMultiplier(living);
    }

    public static float applyMagicDamageBonus(net.minecraft.world.entity.Entity caster, MagicSchool school, float baseDamage) {
        return baseDamage * getSchoolDamageMultiplier(caster, school);
    }

    public static float getManaCostDiscount(Player player) {
        float discount = 0f;
        for (ItemStack stack : getEquippedAccessories(player)) {
            if (stack.getItem() instanceof AccessoryItem acc) {
                discount += acc.getManaCostDiscount();
            }
        }
        discount += com.mushokucraft.staff.StaffHelper.getManaCostDiscount(player);
        discount += com.mushokucraft.armor.ArmorHelper.getManaCostDiscount(player);
        return Math.min(com.mushokucraft.config.MushokuConfig.STAFF_DISCOUNT_CAP.get().floatValue(), discount);
    }

    public static float getCastTimeReduction(Player player) {
        float reduction = 0f;
        for (ItemStack stack : getEquippedAccessories(player)) {
            if (stack.getItem() instanceof AccessoryItem acc) {
                reduction += acc.getCastTimeReduction();
            }
        }
        reduction += com.mushokucraft.staff.StaffHelper.getCastTimeReduction(player);
        reduction += com.mushokucraft.armor.ArmorHelper.getCastTimeReduction(player);
        reduction += com.mushokucraft.effect.MagicPotencyEffect.getCastTimeReduction(player);
        return Math.min(com.mushokucraft.config.MushokuConfig.STAFF_CAST_REDUCTION_CAP.get().floatValue(), reduction);
    }

    public static boolean isFizzleImmune(Player player) {
        for (ItemStack stack : getEquippedAccessories(player)) {
            if (stack.getItem() instanceof AccessoryItem acc) {
                if (acc.isFizzleImmune()) return true;
            }
        }
        return com.mushokucraft.staff.StaffHelper.isFizzleImmune(player)
                || com.mushokucraft.armor.ArmorHelper.isFizzleImmune(player);
    }

    public static float getToukiDrainDiscount(Player player) {
        float discount = 0f;
        for (ItemStack stack : getEquippedAccessories(player)) {
            if (stack.getItem() instanceof AccessoryItem acc) {
                discount += acc.getToukiDrainDiscount();
            }
        }
        discount += com.mushokucraft.armor.ArmorHelper.getToukiDrainDiscount(player);
        return Math.min(0.80f, discount); // Capped at 80% Touki drain discount
    }

    public static boolean hasLifeline(Player player) {
        for (ItemStack stack : getEquippedAccessories(player)) {
            if (stack.getItem() instanceof AccessoryItem acc) {
                if ("mana_shield".equals(acc.getPassiveId())) return true;
            }
        }
        return false;
    }

    public static boolean hasVolcanicBurn(Player player) {
        for (ItemStack stack : getEquippedAccessories(player)) {
            if (stack.getItem() instanceof AccessoryItem acc) {
                if ("volcanic_burn".equals(acc.getPassiveId())) return true;
            }
        }
        return false;
    }
}
