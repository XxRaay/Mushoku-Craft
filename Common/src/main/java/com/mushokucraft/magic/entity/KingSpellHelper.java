package com.mushokucraft.magic.entity;

import com.mushokucraft.init.ModDamageTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Shared targeting and damage helpers for King-tier spell entities.
 */
public final class KingSpellHelper {

    private KingSpellHelper() {
    }

    public static Vec3 resolveTargetGroundPos(LivingEntity shooter, Level level, double range) {
        Vec3 eyePos = shooter.getEyePosition();
        Vec3 look = shooter.getLookAngle();
        Vec3 endPos = eyePos.add(look.scale(range));
        HitResult hit = level.clip(new ClipContext(
                eyePos, endPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter
        ));
        Vec3 hitPos = hit.getLocation();
        HitResult ground = level.clip(new ClipContext(
                hitPos.add(0, 1.0, 0),
                hitPos.add(0, -32.0, 0),
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                shooter
        ));
        return ground.getType() == HitResult.Type.MISS ? hitPos : ground.getLocation();
    }

    public static DamageSource magicDamage(Level level, Entity projectile, Entity owner) {
        return new DamageSource(
                level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ModDamageTypes.MAGIC),
                projectile,
                owner
        );
    }

    public static boolean isValidHostileTarget(LivingEntity target, Entity owner) {
        if (!target.isAlive() || target == owner) {
            return false;
        }
        if (owner != null && target.isAlliedTo(owner)) {
            return false;
        }
        return true;
    }
}
