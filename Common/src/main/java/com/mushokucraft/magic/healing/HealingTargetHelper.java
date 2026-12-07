package com.mushokucraft.magic.healing;

import com.mushokucraft.accessory.AccessoryHelper;
import com.mushokucraft.data.PlayerMasteryData;
import com.mushokucraft.data.PlayerMasteryProvider;
import com.mushokucraft.init.ModEffects;
import com.mushokucraft.magic.MagicSchool;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Shared targeting, scaling, cleansing, and feedback helpers for Healing Magic spells.
 * Supports healing self (sneak or empty aim), other players, and any living mob in aim.
 */
public final class HealingTargetHelper {

    public record AreaTarget(Vec3 centerPos, LivingEntity explicitTarget) {}

    private HealingTargetHelper() {
    }

    /**
     * Finds a LivingEntity along the caster's line of sight up to maxRange, respecting solid blocks.
     * Returns null if crouching or no entity is aimed at.
     */
    public static LivingEntity findLookedAtLivingEntity(LivingEntity caster, Level level, double maxRange) {
        if (caster == null || level == null || caster.isShiftKeyDown()) {
            return null;
        }
        Vec3 eyePos = caster.getEyePosition();
        Vec3 look = caster.getLookAngle();
        Vec3 endPos = eyePos.add(look.scale(maxRange));

        HitResult blockClip = level.clip(new ClipContext(
                eyePos, endPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster
        ));
        double effectiveDist = maxRange;
        if (blockClip.getType() != HitResult.Type.MISS) {
            effectiveDist = blockClip.getLocation().distanceTo(eyePos);
            endPos = blockClip.getLocation();
        }

        AABB searchBox = caster.getBoundingBox().expandTowards(look.scale(effectiveDist)).inflate(1.2);
        List<Entity> candidates = level.getEntities(caster, searchBox,
                e -> e instanceof LivingEntity living && living.isAlive() && living.isPickable() && living != caster);

        LivingEntity bestTarget = null;
        double bestDistSq = effectiveDist * effectiveDist;

        for (Entity entity : candidates) {
            AABB box = entity.getBoundingBox().inflate(0.55);
            Optional<Vec3> hit = box.clip(eyePos, endPos);
            if (hit.isPresent()) {
                double distSq = eyePos.distanceToSqr(hit.get());
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    bestTarget = (LivingEntity) entity;
                }
            }
        }
        return bestTarget;
    }

    /**
     * Resolves a single-target healing recipient:
     * aimed LivingEntity (player or mob), or the caster if sneaking / aiming at nothing.
     */
    public static LivingEntity resolveSingleTarget(LivingEntity caster, Level level, double maxRange) {
        LivingEntity aimed = findLookedAtLivingEntity(caster, level, maxRange);
        return aimed != null ? aimed : caster;
    }

    /**
     * Resolves an area healing center:
     * 1) If sneaking -> caster position.
     * 2) If aiming at a LivingEntity -> that entity's position (and marks it as explicitTarget).
     * 3) If aiming at a block within range (and not looking steeply down) -> block hit pos.
     * 4) Fallback -> caster position.
     */
    public static AreaTarget resolveAreaTarget(LivingEntity caster, Level level, double maxRange) {
        if (caster.isShiftKeyDown()) {
            return new AreaTarget(caster.position(), null);
        }
        LivingEntity aimed = findLookedAtLivingEntity(caster, level, maxRange);
        if (aimed != null) {
            return new AreaTarget(aimed.position(), aimed);
        }
        Vec3 look = caster.getLookAngle();
        if (look.y < -0.55) {
            return new AreaTarget(caster.position(), null);
        }
        Vec3 eyePos = caster.getEyePosition();
        Vec3 endPos = eyePos.add(look.scale(maxRange));
        HitResult blockClip = level.clip(new ClipContext(
                eyePos, endPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster
        ));
        if (blockClip.getType() == HitResult.Type.BLOCK) {
            return new AreaTarget(blockClip.getLocation(), null);
        }
        return new AreaTarget(caster.position(), null);
    }

    /**
     * Determines if a candidate in an AoE heal radius should be healed.
     * Always heals caster, explicit aimed target (even if hostile mob), players, allies, and non-hostile mobs.
     */
    public static boolean shouldHealInArea(LivingEntity caster, LivingEntity candidate, LivingEntity explicitTarget) {
        if (candidate == null || !candidate.isAlive()) {
            return false;
        }
        if (candidate == caster || candidate == explicitTarget) {
            return true;
        }
        if (candidate instanceof Player || (caster != null && candidate.isAlliedTo(caster))) {
            return true;
        }
        return !(candidate instanceof Enemy);
    }

    /**
     * Computes scaled healing potency using school mastery, equipment bonuses, and spell charge scale.
     */
    public static float calculateHealAmount(LivingEntity caster, float baseAmount, float chargeScale) {
        float schoolMastery = 0.0f;
        if (caster instanceof ServerPlayer sp) {
            PlayerMasteryData data = PlayerMasteryProvider.get(sp);
            if (data != null) {
                schoolMastery = data.getSchoolMastery(MagicSchool.HEALING);
            }
        }
        float charge = Math.max(1.0f, chargeScale);
        float chargeMult = 1.0f + (charge - 1.0f) * 0.60f;
        float masteryMult = 1.0f + schoolMastery * 0.60f;
        return AccessoryHelper.applyMagicDamageBonus(caster, MagicSchool.HEALING, baseAmount * masteryMult * chargeMult);
    }

    /**
     * Safely heals any LivingEntity (players, friendly mobs, hostile mobs, and undead alike)
     * and returns the actual health restored.
     */
    public static float applyDirectHeal(LivingEntity target, float amount) {
        if (target == null || !target.isAlive() || amount <= 0.0f) {
            return 0.0f;
        }
        float before = target.getHealth();
        target.heal(amount);
        return Math.max(0.0f, target.getHealth() - before);
    }

    /**
     * Extinguishes fire, clears bleeding, and optionally purifies harmful potion effects.
     */
    public static void cleanseDebuffs(LivingEntity target, boolean fullPurify) {
        if (target == null || !target.isAlive()) {
            return;
        }
        target.clearFire();
        target.removeEffect(ModEffects.holder(ModEffects.BLEEDING));

        if (!fullPurify) {
            return;
        }
        List<Holder<MobEffect>> toRemove = new ArrayList<>();
        for (MobEffectInstance inst : target.getActiveEffects()) {
            Holder<MobEffect> effectHolder = inst.getEffect();
            if (!effectHolder.value().isBeneficial()
                    && !effectHolder.equals(ModEffects.holder(ModEffects.MANA_BURNOUT))) {
                toRemove.add(effectHolder);
            }
        }
        for (Holder<MobEffect> holder : toRemove) {
            target.removeEffect(holder);
        }
    }

    /**
     * Sends a soft particle stream from the caster's hands to a distant target.
     */
    public static void spawnHealingBeam(ServerLevel level, LivingEntity from, LivingEntity to, ParticleOptions particle) {
        if (from == null || to == null || from == to) {
            return;
        }
        Vec3 start = from.getEyePosition().add(from.getLookAngle().scale(0.5)).subtract(0.0, 0.25, 0.0);
        Vec3 end = to.position().add(0.0, to.getBbHeight() * 0.55, 0.0);
        Vec3 delta = end.subtract(start);
        double dist = delta.length();
        if (dist < 0.2) {
            return;
        }
        int steps = Math.min(28, Math.max(6, (int) (dist * 3.0)));
        Vec3 step = delta.scale(1.0 / steps);
        for (int i = 1; i <= steps; i++) {
            Vec3 p = start.add(step.scale(i));
            level.sendParticles(particle, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.01);
        }
    }

    /**
     * Displays concise actionbar feedback to the caster indicating who was healed.
     */
    public static void notifyCaster(LivingEntity caster, LivingEntity target, float amountAttempted, float actualRestored) {
        if (!(caster instanceof ServerPlayer sp) || target == null) {
            return;
        }
        String hpText = String.format(java.util.Locale.US, "%.1f", Math.max(actualRestored, amountAttempted > 0 ? actualRestored : 0.0f));
        if (target == sp) {
            sp.displayClientMessage(Component.translatable("message.mushokucraft.healed_self", hpText), true);
        } else {
            sp.displayClientMessage(Component.translatable("message.mushokucraft.healed_target", target.getDisplayName(), hpText), true);
        }
    }
}
