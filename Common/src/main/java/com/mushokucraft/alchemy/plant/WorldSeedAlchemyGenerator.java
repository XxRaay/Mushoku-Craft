package com.mushokucraft.alchemy.plant;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import com.mushokucraft.init.ModEffects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffects;

public class WorldSeedAlchemyGenerator {
    private static final Map<Long, Map<ResourceLocation, PlantAlchemyProperties>> CACHE = new ConcurrentHashMap<>();

    private static List<Holder<MobEffect>> primaryEffects = null;
    private static List<Holder<MobEffect>> sideEffects = null;

    private static List<Holder<MobEffect>> getPrimaryEffects() {
        if (primaryEffects == null) {
            primaryEffects = List.of(
                    MobEffects.REGENERATION,
                    MobEffects.HEAL,
                    MobEffects.MOVEMENT_SPEED,
                    MobEffects.DAMAGE_BOOST,
                    MobEffects.DAMAGE_RESISTANCE,
                    MobEffects.FIRE_RESISTANCE,
                    MobEffects.NIGHT_VISION,
                    MobEffects.JUMP,
                    MobEffects.ABSORPTION,
                    MobEffects.INVISIBILITY,
                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.MANA_BOOST.get()),
                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.MANA_REGENERATION.get()),
                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.MANA_RECOVERY.get()),
                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.MAGIC_POTENCY.get())
            );
        }
        return primaryEffects;
    }

    private static List<Holder<MobEffect>> getSideEffects() {
        if (sideEffects == null) {
            sideEffects = List.of(
                    MobEffects.CONFUSION,         // Nausea
                    MobEffects.MOVEMENT_SLOWDOWN, // Slowness
                    MobEffects.WEAKNESS,
                    MobEffects.HUNGER,
                    MobEffects.BLINDNESS,
                    MobEffects.DIG_SLOWDOWN,      // Mining fatigue
                    MobEffects.POISON,
                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.MANA_BURNOUT.get())
            );
        }
        return sideEffects;
    }

    public static PlantAlchemyProperties getProperties(long seed, AlchemyPlant plant) {
        return getProperties(seed, plant.getId(), plant.getDefaultColor());
    }

    public static PlantAlchemyProperties getProperties(long seed, ResourceLocation plantId, int defaultColor) {
        Map<ResourceLocation, PlantAlchemyProperties> plantMap = CACHE.computeIfAbsent(seed, k -> new ConcurrentHashMap<>());
        return plantMap.computeIfAbsent(plantId, id -> generate(seed, id, defaultColor));
    }

    private static PlantAlchemyProperties generate(long seed, ResourceLocation plantId, int defaultColor) {
        // Deterministic PRNG uniquely mixing seed and plant identifier
        long mixedSeed = seed ^ (plantId.hashCode() * 6364136223846793005L + 1442695040888963407L);
        Random rng = new Random(mixedSeed);

        // Archetype roll:
        // 0: Mana specialist (Mana restoration / Mana regen / Mana Surge)
        // 1: Duration Catalyst (+duration, -amplifier)
        // 2: Potency Amplifier (+amplifier, side effect)
        // 3: Pure Healing / Vitality
        // 4: Combat / Utility Buff
        int archetype = rng.nextInt(5);

        Holder<MobEffect> primaryEffect;
        int primaryDuration;
        int primaryAmplifier = 0;
        float manaRestoration = 0.0f;
        float manaRegenBonus = 0.0f;
        float durationMultiplier = 1.0f;
        int amplifierModifier = 0;
        Holder<MobEffect> sideEffect = null;
        int sideDuration = 0;
        int sideAmplifier = 0;

        List<Holder<MobEffect>> primList = getPrimaryEffects();
        List<Holder<MobEffect>> sideList = getSideEffects();

        switch (archetype) {
            case 0 -> {
                // Mana focus: rolls Mana Flow, Mana Surge, or Mana Recovery
                int manaChoice = rng.nextInt(3);
                if (manaChoice == 0) {
                    primaryEffect = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.MANA_REGENERATION.get());
                    primaryDuration = (35 + rng.nextInt(26)) * 20; // 35-60s
                    manaRegenBonus = 2.0f + rng.nextFloat() * 2.0f;
                } else if (manaChoice == 1) {
                    primaryEffect = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.MANA_BOOST.get());
                    primaryDuration = (60 + rng.nextInt(61)) * 20; // 60-120s
                    manaRestoration = 25.0f;
                } else {
                    primaryEffect = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.MANA_RECOVERY.get());
                    primaryDuration = 1; // Instantaneous
                    manaRestoration = 50.0f + rng.nextInt(4) * 25.0f; // 50 - 125 instant mana
                }
                if (rng.nextFloat() < 0.70f) {
                    sideEffect = sideList.get(rng.nextInt(sideList.size()));
                    sideDuration = (8 + rng.nextInt(9)) * 20;
                }
            }
            case 1 -> {
                // Duration Catalyst
                primaryEffect = primList.get(rng.nextInt(primList.size()));
                primaryDuration = (90 + rng.nextInt(91)) * 20; // 90-180s
                durationMultiplier = 1.5f + rng.nextFloat() * 0.5f; // 1.5x - 2.0x duration
                amplifierModifier = -1; // -1 level
                if (rng.nextFloat() < 0.75f) {
                    sideEffect = sideList.get(rng.nextInt(sideList.size()));
                    sideDuration = (12 + rng.nextInt(11)) * 20;
                }
            }
            case 2 -> {
                // Potency Booster
                primaryEffect = primList.get(rng.nextInt(primList.size()));
                primaryDuration = (25 + rng.nextInt(26)) * 20; // 25-50s
                amplifierModifier = 1; // +1 level (e.g. Strength II / Speed II / Magic Potency II)
                primaryAmplifier = 1;
                // Guaranteed side effect
                sideEffect = sideList.get(rng.nextInt(sideList.size()));
                sideDuration = (10 + rng.nextInt(11)) * 20;
                sideAmplifier = 0;
            }
            case 3 -> {
                // Healing / Restoration
                primaryEffect = rng.nextBoolean() ? MobEffects.REGENERATION : MobEffects.HEAL;
                primaryDuration = primaryEffect == MobEffects.HEAL ? 1 : (20 + rng.nextInt(21)) * 20;
                manaRestoration = 15.0f + rng.nextInt(4) * 10.0f;
                if (rng.nextFloat() < 0.50f) {
                    sideEffect = sideList.get(rng.nextInt(sideList.size()));
                    sideDuration = (6 + rng.nextInt(7)) * 20;
                }
            }
            default -> {
                // Versatile buff
                primaryEffect = primList.get(rng.nextInt(primList.size()));
                primaryDuration = (45 + rng.nextInt(46)) * 20; // 45-90s
                if (rng.nextFloat() < 0.75f) {
                    sideEffect = sideList.get(rng.nextInt(sideList.size()));
                    sideDuration = (8 + rng.nextInt(9)) * 20;
                }
            }
        }

        // Optimal heat level:
        // Campfire: 45%, Lava: 35%, Soul Fire: 20%
        float heatRoll = rng.nextFloat();
        HeatLevel optimalHeat;
        if (heatRoll < 0.45f) {
            optimalHeat = HeatLevel.CAMPFIRE;
        } else if (heatRoll < 0.80f) {
            optimalHeat = HeatLevel.LAVA;
        } else {
            optimalHeat = HeatLevel.SOUL_FIRE;
        }

        // Volatility / Explosive risk:
        // Especially high if optimal is gentle campfire or soul fire, but brewed on scorching lava
        boolean explosive = rng.nextFloat() < 0.35f;

        // Mana needed to infuse in cauldron: 20 - 50 mana
        float manaCost = 20.0f + rng.nextInt(7) * 5.0f;

        // Dynamic potion color: blend default plant color with archetype hue
        int red = ((defaultColor >> 16) & 0xFF);
        int green = ((defaultColor >> 8) & 0xFF);
        int blue = (defaultColor & 0xFF);

        // Perturb color slightly deterministically
        red = Math.clamp(red + rng.nextInt(41) - 20, 30, 240);
        green = Math.clamp(green + rng.nextInt(41) - 20, 30, 240);
        blue = Math.clamp(blue + rng.nextInt(41) - 20, 30, 240);
        int liquidColor = (red << 16) | (green << 8) | blue;

        return new PlantAlchemyProperties(
                primaryEffect,
                primaryDuration,
                primaryAmplifier,
                manaRestoration,
                manaRegenBonus,
                sideEffect,
                sideDuration,
                sideAmplifier,
                durationMultiplier,
                amplifierModifier,
                optimalHeat,
                explosive,
                manaCost,
                liquidColor
        );
    }

    public static void clearCache() {
        CACHE.clear();
    }
}
