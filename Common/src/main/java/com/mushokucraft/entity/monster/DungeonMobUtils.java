package com.mushokucraft.entity.monster;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Shared spatial safety and line-of-sight helpers for dungeon monsters/bosses
 * so teleports and summons stay inside cleared dungeon rooms and never clip through seals or floors.
 */
public final class DungeonMobUtils {

    private DungeonMobUtils() {
    }

    public static boolean canStandAt(Level level, Entity entity, double x, double y, double z) {
        return canStandAt(level, entity, x, y, z, true);
    }

    public static boolean canStandAt(Level level, Entity entity, double x, double y, double z, boolean requireRayClear) {
        if (!level.isInWorldBounds(BlockPos.containing(x, y, z))) {
            return false;
        }
        BlockPos below = BlockPos.containing(x, y - 0.15D, z);
        BlockState belowState = level.getBlockState(below);
        if (belowState.getCollisionShape(level, below).isEmpty()) {
            return false;
        }

        AABB movedBox = entity.getBoundingBox().move(x - entity.getX(), y - entity.getY(), z - entity.getZ()).deflate(0.05D);
        if (!level.noCollision(entity, movedBox)) {
            return false;
        }
        if (containsFluid(level, movedBox)) {
            return false;
        }

        if (requireRayClear) {
            double halfH = Math.max(0.5D, entity.getBbHeight() * 0.5D);
            Vec3 from = new Vec3(entity.getX(), entity.getY() + halfH, entity.getZ());
            Vec3 to = new Vec3(x, y + halfH, z);
            HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
            if (hit.getType() != HitResult.Type.MISS) {
                return false;
            }
        }
        return true;
    }

    public static boolean canFloatAt(Level level, Entity entity, double x, double y, double z,
                                     @Nullable Entity rayOriginEntity, boolean requireRayClear) {
        if (!level.isInWorldBounds(BlockPos.containing(x, y, z))) {
            return false;
        }
        AABB movedBox = entity.getBoundingBox().move(x - entity.getX(), y - entity.getY(), z - entity.getZ()).deflate(0.05D);
        if (!level.noCollision(entity, movedBox) || containsFluid(level, movedBox)) {
            return false;
        }
        if (requireRayClear && rayOriginEntity != null) {
            double originHalfH = Math.max(0.5D, rayOriginEntity.getBbHeight() * 0.5D);
            double destHalfH = Math.max(0.5D, entity.getBbHeight() * 0.5D);
            Vec3 from = new Vec3(rayOriginEntity.getX(), rayOriginEntity.getY() + originHalfH, rayOriginEntity.getZ());
            Vec3 to = new Vec3(x, y + destHalfH, z);
            HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, rayOriginEntity));
            if (hit.getType() != HitResult.Type.MISS) {
                return false;
            }
        }
        return true;
    }

    public static double snapToGround(Level level, double x, double startY, double z, int maxDropBlocks) {
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        int baseY = Mth.floor(startY + 0.25D);
        for (int drop = 0; drop <= maxDropBlocks; drop++) {
            int y = baseY - drop;
            BlockPos ground = new BlockPos(bx, y - 1, bz);
            BlockPos space = new BlockPos(bx, y, bz);
            if (!level.isInWorldBounds(ground) || !level.isInWorldBounds(space)) {
                continue;
            }
            BlockState groundState = level.getBlockState(ground);
            BlockState spaceState = level.getBlockState(space);
            if (!groundState.getCollisionShape(level, ground).isEmpty()
                    && spaceState.getCollisionShape(level, space).isEmpty()) {
                double topY = groundState.getCollisionShape(level, ground).max(net.minecraft.core.Direction.Axis.Y);
                return ground.getY() + (topY > 0.0D ? topY : 1.0D);
            }
        }
        return startY;
    }

    private static boolean containsFluid(Level level, AABB box) {
        int minX = Mth.floor(box.minX);
        int minY = Mth.floor(box.minY);
        int minZ = Mth.floor(box.minZ);
        int maxX = Mth.floor(box.maxX);
        int maxY = Mth.floor(box.maxY);
        int maxZ = Mth.floor(box.maxZ);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    cursor.set(x, y, z);
                    if (!level.getFluidState(cursor).isEmpty()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Nullable
    public static Vec3 findSafeBehindOrNear(Mob mob, LivingEntity target, double desiredDist) {
        Level level = mob.level();
        float yawRad = target.getYRot() * Mth.DEG_TO_RAD;
        double baseBackX = Mth.sin(yawRad);
        double baseBackZ = -Mth.cos(yawRad);

        // Try directly behind, then angled flank offsets so walls behind player never break blink logic.
        double[] angleOffsetsDeg = {0.0D, 35.0D, -35.0D, 75.0D, -75.0D, 120.0D, -120.0D, 180.0D};
        int[] yOffsets = {0, 1, -1};

        for (double deg : angleOffsetsDeg) {
            double rad = deg * Mth.DEG_TO_RAD;
            double cos = Math.cos(rad);
            double sin = Math.sin(rad);
            double dx = (baseBackX * cos - baseBackZ * sin) * desiredDist;
            double dz = (baseBackX * sin + baseBackZ * cos) * desiredDist;
            double cx = target.getX() + dx;
            double cz = target.getZ() + dz;

            for (int dy : yOffsets) {
                double cy = Math.floor(target.getY()) + dy;
                if (canStandAt(level, mob, cx, cy, cz, true)) {
                    return new Vec3(cx, cy, cz);
                }
            }
        }
        return null;
    }

    @Nullable
    public static Vec3 findSafeArenaPoint(Level level, Entity entity, double centerX, double baseY, double centerZ,
                                          double minRadius, double maxRadius, int attempts) {
        for (int i = 0; i < attempts; i++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double radius = minRadius + level.random.nextDouble() * (maxRadius - minRadius);
            double cx = centerX + Math.cos(angle) * radius;
            double cz = centerZ + Math.sin(angle) * radius;
            for (int dy = 0; dy <= 2; dy++) {
                double testY = Math.floor(baseY) + (dy == 2 ? -1 : dy);
                if (canStandAt(level, entity, cx, testY, cz, true)) {
                    return new Vec3(cx, testY, cz);
                }
            }
        }
        return null;
    }

    public static boolean hasClearLineBetween(Level level, Entity a, Entity b) {
        Vec3 from = a.position().add(0.0D, Math.min(1.0D, a.getBbHeight() * 0.5D), 0.0D);
        Vec3 to = b.position().add(0.0D, Math.min(1.0D, b.getBbHeight() * 0.5D), 0.0D);
        HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, a));
        return hit.getType() == HitResult.Type.MISS;
    }

    /**
     * Predicts a target's future ground position using server-side position delta (works for ServerPlayer)
     * with fallback to deltaMovement, clamped to arena walls via raycast.
     */
    public static Vec3 predictGroundTarget(Level level, LivingEntity target, double leadTicks, double maxLeadDist, double jitterRadius) {
        double vx = target.getX() - target.xo;
        double vz = target.getZ() - target.zo;
        if (vx * vx + vz * vz < 1.0E-5D) {
            Vec3 dm = target.getDeltaMovement();
            vx = dm.x;
            vz = dm.z;
        }
        double leadX = vx * leadTicks;
        double leadZ = vz * leadTicks;
        double leadLenSqr = leadX * leadX + leadZ * leadZ;
        if (leadLenSqr > maxLeadDist * maxLeadDist && leadLenSqr > 1.0E-6D) {
            double scale = maxLeadDist / Math.sqrt(leadLenSqr);
            leadX *= scale;
            leadZ *= scale;
        }
        if (jitterRadius > 0.0D) {
            leadX += (level.random.nextDouble() - 0.5D) * 2.0D * jitterRadius;
            leadZ += (level.random.nextDouble() - 0.5D) * 2.0D * jitterRadius;
        }

        double rx = target.getX() + leadX;
        double rz = target.getZ() + leadZ;
        Vec3 from = target.position().add(0.0D, 0.8D, 0.0D);
        Vec3 to = new Vec3(rx, target.getY() + 0.8D, rz);
        HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, target));
        if (hit.getType() != HitResult.Type.MISS) {
            Vec3 hitLoc = hit.getLocation();
            Vec3 back = from.subtract(hitLoc);
            if (back.lengthSqr() > 1.0E-4D) {
                Vec3 safe = hitLoc.add(back.normalize().scale(0.6D));
                rx = safe.x;
                rz = safe.z;
            } else {
                rx = target.getX();
                rz = target.getZ();
            }
        }
        double ry = snapToGround(level, rx, target.getY(), rz, 4);
        return new Vec3(rx, ry, rz);
    }
}
