package com.mushokucraft.magic;

/**
 * Represents a school of magic.
 * Main elemental schools: Water, Fire, Earth, Wind.
 * Additional schools: Healing, Barrier, Sword Arts.
 * Each school has its own mastery level that reduces mana costs.
 */
public enum MagicSchool {
    WATER("water", 0x3498DB, true),
    FIRE("fire", 0xE74C3C, true),
    EARTH("earth", 0x8B4513, true),
    WIND("wind", 0x2ECC71, true),
    HEALING("healing", 0x55FF88, false),
    BARRIER("barrier", 0xF5B041, false),
    SWORD_ARTS("sword_arts", 0xCCCCCC, false);

    private final String id;
    private final int color;
    private final boolean mainSchool;

    MagicSchool(String id, int color, boolean mainSchool) {
        this.id = id;
        this.color = color;
        this.mainSchool = mainSchool;
    }

    public String getId() {
        return id;
    }

    public int getColor() {
        return color;
    }

    /**
     * Returns true for the four primary elemental schools (Water, Fire, Earth, Wind),
     * and false for additional/specialized schools (such as Barrier).
     */
    public boolean isMainSchool() {
        return mainSchool;
    }
}





