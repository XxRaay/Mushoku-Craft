package com.mushokucraft.staff;

import com.mushokucraft.accessory.AccessoryHelper;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.event.ModGameEvents;
import com.mushokucraft.magic.MagicSchool;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class StaffHelper {

    private StaffHelper() {
    }

    /**
     * Returns the active StaffItem held in mainhand (prioritized) or offhand.
     * Prevents double-stacking if a player holds two staffs at once.
     */
    public static ItemStack getActiveStaffStack(LivingEntity entity) {
        if (entity == null) {
            return ItemStack.EMPTY;
        }
        ItemStack main = entity.getMainHandItem();
        if (main.getItem() instanceof StaffItem) {
            return main;
        }
        ItemStack off = entity.getOffhandItem();
        if (off.getItem() instanceof StaffItem) {
            return off;
        }
        return ItemStack.EMPTY;
    }

    public static StaffItem getActiveStaff(LivingEntity entity) {
        ItemStack stack = getActiveStaffStack(entity);
        return stack.getItem() instanceof StaffItem staff ? staff : null;
    }

    public static float getMaxManaBonus(Player player) {
        StaffItem staff = getActiveStaff(player);
        if (staff == null) {
            return 0.0f;
        }
        return staff.getMaxManaBonus() * MushokuConfig.STAFF_MANA_BONUS_SCALE.get().floatValue();
    }

    public static float getManaRegenBonus(Player player) {
        StaffItem staff = getActiveStaff(player);
        if (staff == null) {
            return 0.0f;
        }
        float regen = staff.getManaRegenBonus();
        String passive = staff.getPassiveId();
        if (("aqua_heartia".equals(passive) || "water_archmage".equals(passive))
                && (player.isInWaterOrRain() || player.isInWater())) {
            regen *= ("aqua_heartia".equals(passive) ? 2.0f : 1.5f);
        }
        return regen * MushokuConfig.STAFF_REGEN_BONUS_SCALE.get().floatValue();
    }

    public static float getSchoolDamageBonus(LivingEntity entity, MagicSchool school) {
        StaffItem staff = getActiveStaff(entity);
        if (staff == null) {
            return 0.0f;
        }
        float bonus = staff.getDamageBonus(school);
        String passive = staff.getPassiveId();
        if (school == MagicSchool.WATER
                && ("aqua_heartia".equals(passive) || "water_archmage".equals(passive))
                && (entity.isInWaterOrRain() || entity.isInWater())) {
            bonus += 0.15f;
        }
        return bonus * MushokuConfig.STAFF_DAMAGE_SCALE.get().floatValue();
    }

    public static float getManaCostDiscount(Player player) {
        StaffItem staff = getActiveStaff(player);
        return staff != null ? staff.getManaCostDiscount() : 0.0f;
    }

    public static float getCastTimeReduction(Player player) {
        StaffItem staff = getActiveStaff(player);
        return staff != null ? staff.getCastTimeReduction() : 0.0f;
    }

    public static boolean isFizzleImmune(Player player) {
        StaffItem staff = getActiveStaff(player);
        return staff != null && staff.isFizzleImmune();
    }

    /**
     * Ticked once per second (every 20 ticks) for players holding a staff.
     */
    public static void tickHeldStaff(ServerPlayer player, PlayerMasteryData data) {
        StaffItem staff = getActiveStaff(player);
        if (staff == null) {
            return;
        }
        String passive = staff.getPassiveId();
        if (passive == null || passive.isEmpty()) {
            return;
        }

        switch (passive) {
            case "aqua_heartia" -> {
                if (player.isInWaterOrRain() || player.isInWater()) {
                    player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false, true));
                }
            }
            case "water_archmage" -> {
                if (player.isInWater()) {
                    player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false, true));
                }
            }
            case "earth_archmage" -> {
                if (player.getDeltaMovement().horizontalDistanceSqr() < 0.001) {
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 30, 0, true, false, true));
                }
            }
            case "wind_archmage" -> {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 0, true, false, true));
            }
            case "sylphie_breeze" -> {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 0, true, false, true));
                if (player.fallDistance > 2.0f) {
                    player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, true, false, true));
                }
            }
            case "laplace_legacy" -> {
                AABB box = player.getBoundingBox().inflate(20.0);
                List<Monster> hostiles = player.level().getEntitiesOfClass(Monster.class, box);
                for (Monster monster : hostiles) {
                    monster.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0, true, false, false));
                }
            }
            case "celestial_resonance" -> {
                if (player.getHealth() < player.getMaxHealth() * 0.5f) {
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0, true, false, true));
                }
                float effectiveMax = data.getMaxMana() + AccessoryHelper.getMaxManaBonus(player);
                if (data.getMana() < effectiveMax * 0.15f) {
                    data.regenMana(3.0f, effectiveMax);
                    ModGameEvents.syncMana(player, data);
                }
            }
            default -> {
            }
        }
    }
}
