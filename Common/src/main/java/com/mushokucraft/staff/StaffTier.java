package com.mushokucraft.staff;

import net.minecraft.ChatFormatting;

public enum StaffTier {
    APPRENTICE("apprentice", ChatFormatting.GRAY, 10.0f, 0),
    ADEPT("adept", ChatFormatting.AQUA, 25.0f, 0),
    ARCHMAGE("archmage", ChatFormatting.LIGHT_PURPLE, 45.0f, 1),
    UNIQUE("unique", ChatFormatting.GOLD, 55.0f, 1),
    MYTHIC("mythic", ChatFormatting.DARK_PURPLE, 90.0f, 2);

    private final String id;
    private final ChatFormatting color;
    private final float activeManaRestore;
    private final int activePotencyAmplifier;

    StaffTier(String id, ChatFormatting color, float activeManaRestore, int activePotencyAmplifier) {
        this.id = id;
        this.color = color;
        this.activeManaRestore = activeManaRestore;
        this.activePotencyAmplifier = activePotencyAmplifier;
    }

    public String getId() {
        return id;
    }

    public ChatFormatting getColor() {
        return color;
    }

    public float getActiveManaRestore() {
        return activeManaRestore;
    }

    public int getActivePotencyAmplifier() {
        return activePotencyAmplifier;
    }
}
