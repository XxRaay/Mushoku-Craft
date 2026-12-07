package com.mushokucraft.alchemy.cauldron;

import com.mushokucraft.alchemy.plant.HeatLevel;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;

public class ClientCauldronState {
    public static class CauldronInfo {
        public final boolean isRuined;
        public final boolean isBrewed;
        public final int color;
        public final List<ResourceLocation> ingredients;

        public CauldronInfo(boolean isRuined, boolean isBrewed, int color, List<ResourceLocation> ingredients) {
            this.isRuined = isRuined;
            this.isBrewed = isBrewed;
            this.color = color;
            this.ingredients = ingredients != null ? List.copyOf(ingredients) : Collections.emptyList();
        }
    }

    private static final Map<BlockPos, CauldronInfo> CAULDRONS = new ConcurrentHashMap<>();

    public static void update(BlockPos pos, boolean isRuined, boolean isBrewed, int color, boolean remove, List<ResourceLocation> ingredients) {
        boolean hasIngredients = ingredients != null && !ingredients.isEmpty();
        if (remove || (!isRuined && !isBrewed && !hasIngredients)) {
            CAULDRONS.remove(pos);
        } else {
            CAULDRONS.put(pos.immutable(), new CauldronInfo(isRuined, isBrewed, color, ingredients));
        }
    }

    public static Map<BlockPos, CauldronInfo> getAll() {
        return Collections.unmodifiableMap(CAULDRONS);
    }

    public static boolean isRuined(BlockPos pos) {
        CauldronInfo info = CAULDRONS.get(pos);
        return info != null && info.isRuined;
    }

    public static boolean isBrewed(BlockPos pos) {
        CauldronInfo info = CAULDRONS.get(pos);
        return info != null && info.isBrewed;
    }

    public static void clientTick(Minecraft mc) {
        ClientLevel level = mc.level;
        if (level == null || CAULDRONS.isEmpty()) return;

        RandomSource rand = level.random;

        for (Map.Entry<BlockPos, CauldronInfo> entry : CAULDRONS.entrySet()) {
            BlockPos pos = entry.getKey();
            CauldronInfo info = entry.getValue();

            // Validate that block is still a cauldron
            if (!level.getBlockState(pos).is(Blocks.WATER_CAULDRON) && !level.getBlockState(pos).is(Blocks.CAULDRON)) {
                CAULDRONS.remove(pos);
                continue;
            }

            double px = pos.getX() + 0.3 + rand.nextDouble() * 0.4;
            double py = pos.getY() + 0.85;
            double pz = pos.getZ() + 0.3 + rand.nextDouble() * 0.4;

            if (info.isRuined) {
                // Permanently emits murky smoke and fizzle bubbles
                level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, px, py, pz, (rand.nextDouble() - 0.5) * 0.02, 0.05, (rand.nextDouble() - 0.5) * 0.02);
                if (rand.nextFloat() < 0.35f) {
                    level.addParticle(ParticleTypes.SQUID_INK, px, py, pz, (rand.nextDouble() - 0.5) * 0.03, 0.02, (rand.nextDouble() - 0.5) * 0.03);
                }
                if (rand.nextFloat() < 0.20f) {
                    level.addParticle(ParticleTypes.BUBBLE_POP, px, py, pz, 0, 0.01, 0);
                }
                if (rand.nextFloat() < 0.03f) {
                    level.playLocalSound(pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.3f, 0.6f, false);
                }
            } else if (info.isBrewed) {
                // Sparkling radiant finished elixir
                if (rand.nextFloat() < 0.45f) {
                    level.addParticle(ParticleTypes.ENCHANT, px, py + 0.1, pz, (rand.nextDouble() - 0.5) * 0.1, 0.1, (rand.nextDouble() - 0.5) * 0.1);
                }
                if (rand.nextFloat() < 0.25f) {
                    level.addParticle(ParticleTypes.WITCH, px, py, pz, (rand.nextDouble() - 0.5) * 0.02, 0.03, (rand.nextDouble() - 0.5) * 0.02);
                }
            } else if (!info.ingredients.isEmpty()) {
                HeatLevel heat = HeatLevel.fromBlockState(level.getBlockState(pos.below()));
                if (heat != HeatLevel.NONE) {
                    if (rand.nextFloat() < (heat == HeatLevel.LAVA ? 0.35f : 0.18f)) {
                        level.addParticle(ParticleTypes.BUBBLE_POP, px, py, pz, 0, 0.02, 0);
                    }
                    if (heat == HeatLevel.SOUL_FIRE && rand.nextFloat() < 0.15f) {
                        level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, px, py, pz, 0, 0.03, 0);
                    } else if (rand.nextFloat() < 0.10f) {
                        level.addParticle(ParticleTypes.SMOKE, px, py, pz, 0, 0.02, 0);
                    }
                }
            }
        }
    }

    public static void clear() {
        CAULDRONS.clear();
    }
}
