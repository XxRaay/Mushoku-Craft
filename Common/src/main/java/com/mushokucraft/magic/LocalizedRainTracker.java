package com.mushokucraft.magic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks active localized storm entities per side (client / server)
 * so localized rain rendering and gameplay checks can query nearby storms
 * without altering global world weather.
 */
public final class LocalizedRainTracker {
    private static final Set<LocalizedRainStorm> CLIENT_STORMS = ConcurrentHashMap.newKeySet();
    private static final Set<LocalizedRainStorm> SERVER_STORMS = ConcurrentHashMap.newKeySet();

    private LocalizedRainTracker() {}

    public static void track(LocalizedRainStorm storm) {
        if (storm == null || storm.getStormLevel() == null) {
            return;
        }
        getSet(storm.getStormLevel()).add(storm);
    }

    public static void untrack(LocalizedRainStorm storm) {
        if (storm == null) {
            return;
        }
        CLIENT_STORMS.remove(storm);
        SERVER_STORMS.remove(storm);
    }

    public static List<LocalizedRainStorm> getActiveStorms(Level level) {
        if (level == null) {
            return Collections.emptyList();
        }
        Set<LocalizedRainStorm> set = getSet(level);
        if (set.isEmpty()) {
            return Collections.emptyList();
        }

        List<LocalizedRainStorm> result = null;
        Iterator<LocalizedRainStorm> iterator = set.iterator();
        while (iterator.hasNext()) {
            LocalizedRainStorm storm = iterator.next();
            boolean staleOnClient = level.isClientSide && storm.getStormLevel() != level;
            if (staleOnClient || !storm.isStormActive()) {
                iterator.remove();
                continue;
            }
            if (storm.getStormLevel() == level) {
                if (result == null) {
                    result = new ArrayList<>(2);
                }
                result.add(storm);
            }
        }
        return result != null ? result : Collections.emptyList();
    }

    public static boolean isRainingAt(Level level, BlockPos pos) {
        if (level == null) {
            return false;
        }
        Set<LocalizedRainStorm> set = getSet(level);
        if (set.isEmpty()) {
            return false;
        }

        double px = pos.getX() + 0.5;
        double pz = pos.getZ() + 0.5;
        boolean insideAnyStorm = false;

        Iterator<LocalizedRainStorm> iterator = set.iterator();
        while (iterator.hasNext()) {
            LocalizedRainStorm storm = iterator.next();
            boolean staleOnClient = level.isClientSide && storm.getStormLevel() != level;
            if (staleOnClient || !storm.isStormActive()) {
                iterator.remove();
                continue;
            }
            if (storm.getStormLevel() != level) {
                continue;
            }
            double radius = storm.getRainRadius();
            double dx = px - storm.getStormX();
            double dz = pz - storm.getStormZ();
            if (dx * dx + dz * dz <= radius * radius && pos.getY() <= storm.getCloudRainTopY(storm.getStormY())) {
                insideAnyStorm = true;
                break;
            }
        }

        if (!insideAnyStorm) {
            return false;
        }

        if (!level.canSeeSky(pos)) {
            return false;
        }
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) <= pos.getY();
    }

    private static Set<LocalizedRainStorm> getSet(Level level) {
        return level.isClientSide ? CLIENT_STORMS : SERVER_STORMS;
    }
}
