package com.mushokucraft.magic;

import net.minecraft.world.level.Level;

/**
 * Contract for storm entities that produce localized vanilla-style rain
 * around their caster without altering global world weather.
 */
public interface LocalizedRainStorm {
    Level getStormLevel();

    boolean isStormActive();

    double getStormX();

    double getStormY();

    double getStormZ();

    double getStormPrevX();

    double getStormPrevY();

    double getStormPrevZ();

    int getStormTickCount();

    double getRainRadius();

    double getCloudRainTopY(double entityY);
}
