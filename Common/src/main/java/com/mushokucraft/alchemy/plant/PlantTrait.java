package com.mushokucraft.alchemy.plant;

public enum PlantTrait {
    PRIMARY_EFFECT(1, "gui.mushokucraft.trait.primary_effect"),
    MANA(2, "gui.mushokucraft.trait.mana"),
    MODIFIER(4, "gui.mushokucraft.trait.modifier"),
    HEAT(8, "gui.mushokucraft.trait.heat"),
    SAFETY(16, "gui.mushokucraft.trait.safety"),
    SIDE_EFFECT(32, "gui.mushokucraft.trait.side_effect");

    public static final int ALL_MASK = (1 << values().length) - 1; // 63

    private final int mask;
    private final String translationKey;

    PlantTrait(int mask, String translationKey) {
        this.mask = mask;
        this.translationKey = translationKey;
    }

    public int getMask() {
        return this.mask;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }
}
