package com.mushokucraft.armor;

import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.magic.MagicSchool;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;
import java.util.Map;

public class ArmorHelper {

    public static Map<ArmorSetType, Integer> getEquippedSetCounts(LivingEntity entity) {
        Map<ArmorSetType, Integer> counts = new EnumMap<>(ArmorSetType.class);
        if (entity == null) {
            return counts;
        }
        for (ItemStack stack : entity.getArmorSlots()) {
            if (!stack.isEmpty() && stack.getItem() instanceof MushokuArmorItem armor) {
                counts.merge(armor.getSetType(), 1, Integer::sum);
            }
        }
        return counts;
    }

    public static int getEquippedCount(LivingEntity entity, ArmorSetType setType) {
        if (entity == null || setType == null) {
            return 0;
        }
        int count = 0;
        for (ItemStack stack : entity.getArmorSlots()) {
            if (!stack.isEmpty() && stack.getItem() instanceof MushokuArmorItem armor && armor.getSetType() == setType) {
                count++;
            }
        }
        return count;
    }

    public static boolean hasFullSet(LivingEntity entity, ArmorSetType setType) {
        return getEquippedCount(entity, setType) >= 4;
    }

    public static float getMaxManaBonus(LivingEntity entity) {
        if (entity == null) {
            return 0f;
        }
        float total = 0f;
        for (ItemStack stack : entity.getArmorSlots()) {
            if (!stack.isEmpty() && stack.getItem() instanceof MushokuArmorItem armor) {
                total += armor.getSetType().getMaxManaPerPiece();
            }
        }
        return total;
    }

    public static float getManaRegenBonus(LivingEntity entity) {
        if (entity == null) {
            return 0f;
        }
        float total = 0f;
        for (ItemStack stack : entity.getArmorSlots()) {
            if (!stack.isEmpty() && stack.getItem() instanceof MushokuArmorItem armor) {
                total += armor.getSetType().getManaRegenPerPiece();
            }
        }
        if (hasFullSet(entity, ArmorSetType.WATER_ARCHMAGE) && (entity.isInWaterOrRain() || entity.isInWater())) {
            total += 3.0f;
        }
        return total;
    }

    public static float getSchoolDamageBonus(LivingEntity entity, MagicSchool school) {
        if (entity == null || school == null) {
            return 0f;
        }
        float total = 0f;
        for (ItemStack stack : entity.getArmorSlots()) {
            if (!stack.isEmpty() && stack.getItem() instanceof MushokuArmorItem armor) {
                ArmorSetType set = armor.getSetType();
                total += set.getAllSchoolDamagePerPiece();
                if (set.getPrimarySchool() == school) {
                    total += set.getSchoolDamagePerPiece();
                }
            }
        }
        if (hasFullSet(entity, ArmorSetType.MAGE_KNIGHT)) {
            total += 0.15f;
        }
        return total;
    }

    public static float getManaCostDiscount(LivingEntity entity) {
        if (entity == null) {
            return 0f;
        }
        float total = 0f;
        for (ItemStack stack : entity.getArmorSlots()) {
            if (!stack.isEmpty() && stack.getItem() instanceof MushokuArmorItem armor) {
                total += armor.getSetType().getManaDiscountPerPiece();
            }
        }
        return total;
    }

    public static float getCastTimeReduction(LivingEntity entity) {
        if (entity == null) {
            return 0f;
        }
        float total = 0f;
        for (ItemStack stack : entity.getArmorSlots()) {
            if (!stack.isEmpty() && stack.getItem() instanceof MushokuArmorItem armor) {
                total += armor.getSetType().getCastReductionPerPiece();
            }
        }
        if (hasFullSet(entity, ArmorSetType.WIND_ARCHMAGE)) {
            total += 0.06f;
        }
        return total;
    }

    public static float getToukiDrainDiscount(LivingEntity entity) {
        if (entity == null) {
            return 0f;
        }
        float total = 0f;
        for (ItemStack stack : entity.getArmorSlots()) {
            if (!stack.isEmpty() && stack.getItem() instanceof MushokuArmorItem armor) {
                total += armor.getSetType().getToukiDiscountPerPiece();
            }
        }
        if (hasFullSet(entity, ArmorSetType.RED_DRAGON_SCALE)
                || hasFullSet(entity, ArmorSetType.SWORD_MASTER)
                || hasFullSet(entity, ArmorSetType.MAGE_KNIGHT)) {
            total += 0.10f;
        }
        return total;
    }

    public static boolean isFizzleImmune(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        if (hasFullSet(entity, ArmorSetType.WATER_ARCHMAGE) && (entity.isInWaterOrRain() || entity.isInWater())) {
            return true;
        }
        if (hasFullSet(entity, ArmorSetType.MAGE_KNIGHT) && entity instanceof ServerPlayer player) {
            PlayerMasteryData data = PlayerMasteryProvider.get(player);
            return data != null && data.isToukiActive();
        }
        return false;
    }

    public static void tickEquippedArmor(ServerPlayer player) {
        if (hasFullSet(player, ArmorSetType.RED_DRAGON_SCALE)) {
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false, false));
            if (player.isOnFire()) {
                player.clearFire();
            }
        }
        if (hasFullSet(player, ArmorSetType.FIRE_ARCHMAGE)) {
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false, false));
        }
        if (hasFullSet(player, ArmorSetType.WATER_ARCHMAGE)) {
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false, false));
        }
        if (hasFullSet(player, ArmorSetType.EARTH_ARCHMAGE)) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false, false));
        }
        if (hasFullSet(player, ArmorSetType.SABERTOOTH_DUELIST)) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 0, true, false, false));
        }
        if (hasFullSet(player, ArmorSetType.SWORD_MASTER)) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, false, false));
        }
        if (hasFullSet(player, ArmorSetType.WIND_ARCHMAGE)) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, false, false));
        }
    }

    /**
     * Handles defensive / reactive full-set effects in ModGameEvents.LIVING_HURT.
     *
     * @return true if the incoming damage should be cancelled cleanly.
     */
    public static boolean handleLivingHurt(ServerPlayer player, DamageSource source, float amount) {
        if (hasFullSet(player, ArmorSetType.RED_DRAGON_SCALE)) {
            if (source.is(DamageTypeTags.IS_FIRE)) {
                player.clearFire();
                return true;
            }
            if (source.getEntity() instanceof LivingEntity attacker && attacker != player && player.distanceTo(attacker) <= 4.5) {
                attacker.igniteForSeconds(5);
            }
        }
        if (hasFullSet(player, ArmorSetType.FIRE_ARCHMAGE)) {
            if (source.getEntity() instanceof LivingEntity attacker && attacker != player && player.distanceTo(attacker) <= 4.5) {
                attacker.igniteForSeconds(4);
            }
        }
        if (hasFullSet(player, ArmorSetType.WIND_ARCHMAGE) && source.is(DamageTypeTags.IS_FALL)) {
            if (amount <= 6.0f) {
                return true;
            }
        }
        if (hasFullSet(player, ArmorSetType.SABERTOOTH_DUELIST) && source.is(DamageTypeTags.IS_FALL)) {
            if (amount <= 4.0f) {
                return true;
            }
        }
        return false;
    }
}
