package com.mushokucraft.client.render.block;

import com.mushokucraft.block.dungeon.DungeonSpawnMarkerBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class DungeonMarkerClientHelper {
    public static void spawnAmbientParticles(Level level, BlockPos pos, RandomSource random) {
        Player localPlayer = Minecraft.getInstance().player;
        if (localPlayer == null) return;
        if (!(level.getBlockEntity(pos) instanceof DungeonSpawnMarkerBlockEntity marker)) return;

        // Per-player visibility: if THIS client's player already triggered the marker, suppress particles!
        if (marker.hasTriggered(localPlayer.getUUID())) {
            return;
        }

        if (random.nextFloat() < 0.45f) {
            boolean isBarrier = marker.getMarkerVariant().contains("barrier");
            boolean isBoss = marker.isBoss();
            double cx = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * (isBoss ? 0.9 : 0.5);
            double cy = pos.getY() + 0.35 + random.nextDouble() * (isBoss ? 1.1 : 0.7);
            double cz = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * (isBoss ? 0.9 : 0.5);
            level.addParticle(isBarrier ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.PORTAL, cx, cy, cz, 0.0, 0.03, 0.0);
            if (isBoss && random.nextFloat() < 0.35f) {
                level.addParticle(ParticleTypes.END_ROD, cx, cy + 0.2, cz, 0.0, 0.04, 0.0);
            }
        }
    }
}
