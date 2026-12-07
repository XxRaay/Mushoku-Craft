package com.mushokucraft.block.dungeon;

import net.minecraft.util.StringRepresentable;

public enum DungeonVariant implements StringRepresentable {
    TELEPORT("teleport"),
    BARRIER("barrier");

    private final String serializedName;

    DungeonVariant(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    public static DungeonVariant fromString(String value) {
        if ("barrier".equalsIgnoreCase(value) || "barrier_boss".equalsIgnoreCase(value)) {
            return BARRIER;
        }
        return TELEPORT;
    }
}
