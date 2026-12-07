package com.mushokucraft.alchemy.plant;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import org.jetbrains.annotations.Nullable;

public class PlantAlchemyProperties {
    private final Holder<MobEffect> primaryEffect;
    private final int primaryDurationTicks;
    private final int primaryAmplifier;
    private final float manaRestoration;
    private final float manaRegenBonus;
    @Nullable
    private final Holder<MobEffect> sideEffect;
    private final int sideDurationTicks;
    private final int sideAmplifier;
    private final float durationMultiplier;
    private final int amplifierModifier;
    private final HeatLevel optimalHeat;
    private final boolean explosive;
    private final float manaCostToInfuse;
    private final int liquidColor;

    public PlantAlchemyProperties(
            Holder<MobEffect> primaryEffect,
            int primaryDurationTicks,
            int primaryAmplifier,
            float manaRestoration,
            float manaRegenBonus,
            @Nullable Holder<MobEffect> sideEffect,
            int sideDurationTicks,
            int sideAmplifier,
            float durationMultiplier,
            int amplifierModifier,
            HeatLevel optimalHeat,
            boolean explosive,
            float manaCostToInfuse,
            int liquidColor
    ) {
        this.primaryEffect = primaryEffect;
        this.primaryDurationTicks = primaryDurationTicks;
        this.primaryAmplifier = primaryAmplifier;
        this.manaRestoration = manaRestoration;
        this.manaRegenBonus = manaRegenBonus;
        this.sideEffect = sideEffect;
        this.sideDurationTicks = sideDurationTicks;
        this.sideAmplifier = sideAmplifier;
        this.durationMultiplier = durationMultiplier;
        this.amplifierModifier = amplifierModifier;
        this.optimalHeat = optimalHeat;
        this.explosive = explosive;
        this.manaCostToInfuse = manaCostToInfuse;
        this.liquidColor = liquidColor;
    }

    public Holder<MobEffect> getPrimaryEffect() {
        return this.primaryEffect;
    }

    public int getPrimaryDurationTicks() {
        return this.primaryDurationTicks;
    }

    public int getPrimaryAmplifier() {
        return this.primaryAmplifier;
    }

    public float getManaRestoration() {
        return this.manaRestoration;
    }

    public float getManaRegenBonus() {
        return this.manaRegenBonus;
    }

    @Nullable
    public Holder<MobEffect> getSideEffect() {
        return this.sideEffect;
    }

    public int getSideDurationTicks() {
        return this.sideDurationTicks;
    }

    public int getSideAmplifier() {
        return this.sideAmplifier;
    }

    public float getDurationMultiplier() {
        return this.durationMultiplier;
    }

    public int getAmplifierModifier() {
        return this.amplifierModifier;
    }

    public HeatLevel getOptimalHeat() {
        return this.optimalHeat;
    }

    public boolean isExplosive() {
        return this.explosive;
    }

    public float getManaCostToInfuse() {
        return this.manaCostToInfuse;
    }

    public int getLiquidColor() {
        return this.liquidColor;
    }
}
