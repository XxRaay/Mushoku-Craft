package com.mushokucraft.dungeon;

public enum DungeonType {
    TELEPORTATION("teleportation"),
    BARRIER("barrier");

    private final String id;

    DungeonType(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public static DungeonType fromId(String id) {
        if ("barrier".equalsIgnoreCase(id)) return BARRIER;
        return TELEPORTATION;
    }
}
