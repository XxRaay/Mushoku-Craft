package com.mushokucraft.alchemy.plant;

import net.minecraft.network.chat.Component;

public enum HeatLevel {
    NONE("heat.mushokucraft.none", 0x888888),
    CAMPFIRE("heat.mushokucraft.campfire", 0xFFA500),
    LAVA("heat.mushokucraft.lava", 0xFF4500),
    SOUL_FIRE("heat.mushokucraft.soul_fire", 0x00E5FF);

    private final String translationKey;
    private final int color;

    HeatLevel(String translationKey, int color) {
        this.translationKey = translationKey;
        this.color = color;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }

    public int getColor() {
        return this.color;
    }

    public Component getDisplayName() {
        return Component.translatable(this.translationKey);
    }

    public static HeatLevel fromBlockState(net.minecraft.world.level.block.state.BlockState state) {
        if (state.is(net.minecraft.world.level.block.Blocks.SOUL_FIRE) ||
                (state.is(net.minecraft.world.level.block.Blocks.SOUL_CAMPFIRE) && state.hasProperty(net.minecraft.world.level.block.CampfireBlock.LIT) && state.getValue(net.minecraft.world.level.block.CampfireBlock.LIT))) {
            return SOUL_FIRE;
        }
        if (state.is(net.minecraft.world.level.block.Blocks.LAVA) ||
                state.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK)) {
            return LAVA;
        }
        if (state.is(net.minecraft.world.level.block.Blocks.FIRE) ||
                (state.is(net.minecraft.world.level.block.Blocks.CAMPFIRE) && state.hasProperty(net.minecraft.world.level.block.CampfireBlock.LIT) && state.getValue(net.minecraft.world.level.block.CampfireBlock.LIT))) {
            return CAMPFIRE;
        }
        return NONE;
    }
}
