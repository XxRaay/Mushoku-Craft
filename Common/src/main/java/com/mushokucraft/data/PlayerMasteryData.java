package com.mushokucraft.data;

import com.mushokucraft.combat.SwordStyle;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.magic.MagicSchool;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

public class PlayerMasteryData
{
    private float mana;
    private float maxMana;
    private float manaRegenRate;
    private float waterMastery;
    private float fireMastery = 0.0f;
    private float earthMastery = 0.0f;
    private float windMastery = 0.0f;
    private float healingMastery = 0.0f;
    private float barrierMastery = 0.0f;
    private boolean unlockedLongswordOfSilence = false;
    private boolean unlockedNorthGodSmokeClones = false;
    private boolean unlockedWaterGodDomain = false;
    private final Map<ResourceLocation, Float> spellMasteryMap = new HashMap<ResourceLocation, Float>();
    private float baseSwordMastery;
    private float swordGodMastery;
    private float waterGodMastery;
    private float northGodMastery;
    private SwordStyle activeStance = null;
    public int parryTicks = 0;
    private boolean unlockedSwordGod = false;
    private boolean unlockedWaterGod = false;
    private boolean unlockedNorthGod = false;
    private boolean isToukiActive = false;
    private boolean isAirCushionActive = false;
    private int shieldBlocks = 0;
    private final Map<ResourceLocation, Long> itemCooldownEnds = new HashMap<ResourceLocation, Long>();
    private final java.util.Set<ResourceLocation> studiedCircles = new java.util.HashSet<ResourceLocation>();
    private net.minecraft.core.BlockPos soulAnchorPos = null;
    private ResourceLocation soulAnchorDim = null;

    public boolean hasSoulAnchor() {
        return this.soulAnchorPos != null && this.soulAnchorDim != null;
    }

    public net.minecraft.core.BlockPos getSoulAnchorPos() {
        return this.soulAnchorPos;
    }

    public ResourceLocation getSoulAnchorDim() {
        return this.soulAnchorDim;
    }

    public void setSoulAnchor(net.minecraft.core.BlockPos pos, ResourceLocation dim) {
        this.soulAnchorPos = pos;
        this.soulAnchorDim = dim;
    }

    public void clearSoulAnchor() {
        this.soulAnchorPos = null;
        this.soulAnchorDim = null;
    }

    public boolean isCircleStudied(ResourceLocation circleTypeId) {
        return this.studiedCircles.contains(circleTypeId);
    }

    public boolean studyCircle(ResourceLocation circleTypeId) {
        return this.studiedCircles.add(circleTypeId);
    }

    public java.util.Set<ResourceLocation> getStudiedCircles() {
        return java.util.Collections.unmodifiableSet(this.studiedCircles);
    }

    private final java.util.Map<ResourceLocation, Integer> discoveredPlantTraits = new java.util.HashMap<ResourceLocation, Integer>();

    public boolean isPlantDiscovered(ResourceLocation plantId) {
        return this.discoveredPlantTraits.getOrDefault(plantId, 0) > 0;
    }

    public boolean isPlantFullyDiscovered(ResourceLocation plantId) {
        return getDiscoveredTraits(plantId) == com.mushokucraft.alchemy.plant.PlantTrait.ALL_MASK;
    }

    public boolean studySpecificTrait(ResourceLocation plantId, com.mushokucraft.alchemy.plant.PlantTrait trait) {
        int currentMask = this.discoveredPlantTraits.getOrDefault(plantId, 0);
        if ((currentMask & trait.getMask()) != 0) {
            return false;
        }
        this.discoveredPlantTraits.put(plantId, currentMask | trait.getMask());
        return true;
    }

    public int getDiscoveredTraits(ResourceLocation plantId) {
        return this.discoveredPlantTraits.getOrDefault(plantId, 0);
    }

    public boolean isTraitDiscovered(ResourceLocation plantId, com.mushokucraft.alchemy.plant.PlantTrait trait) {
        return (getDiscoveredTraits(plantId) & trait.getMask()) != 0;
    }

    public com.mushokucraft.alchemy.plant.PlantTrait studyPlantTrait(ResourceLocation plantId) {
        int currentMask = this.discoveredPlantTraits.getOrDefault(plantId, 0);
        java.util.List<com.mushokucraft.alchemy.plant.PlantTrait> unrevealed = new java.util.ArrayList<>();
        for (com.mushokucraft.alchemy.plant.PlantTrait trait : com.mushokucraft.alchemy.plant.PlantTrait.values()) {
            if ((currentMask & trait.getMask()) == 0) {
                unrevealed.add(trait);
            }
        }
        if (unrevealed.isEmpty()) {
            return null; // Fully discovered!
        }
        com.mushokucraft.alchemy.plant.PlantTrait picked = unrevealed.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(unrevealed.size()));
        this.discoveredPlantTraits.put(plantId, currentMask | picked.getMask());
        return picked;
    }

    public void setDiscoveredTraits(ResourceLocation plantId, int mask) {
        this.discoveredPlantTraits.put(plantId, mask);
    }

    public java.util.Map<ResourceLocation, Integer> getDiscoveredPlantTraits() {
        return java.util.Collections.unmodifiableMap(this.discoveredPlantTraits);
    }

    public java.util.Set<ResourceLocation> getDiscoveredPlants() {
        return this.discoveredPlantTraits.keySet();
    }

    public PlayerMasteryData() {
        this.mana = ((Double)MushokuConfig.DEFAULT_MANA.get()).floatValue();
        this.maxMana = ((Double)MushokuConfig.DEFAULT_MAX_MANA.get()).floatValue();
        this.manaRegenRate = ((Double)MushokuConfig.DEFAULT_MANA_REGEN_RATE.get()).floatValue();
    }

    public float getMana() {
        return this.mana;
    }

    public float getMaxMana() {
        return this.maxMana;
    }

    private static float clampFinite(float val, float min, float max) {
        return Float.isFinite(val) ? Math.clamp(val, min, max) : min;
    }

    public boolean consumeMana(float amount) {
        if (!Float.isFinite(amount) || amount < 0.0f) {
            return false;
        }
        if (this.mana >= amount) {
            this.mana -= amount;
            return true;
        }
        return false;
    }

    public void regenMana(float amount) {
        this.regenMana(amount, this.maxMana);
    }

    public void regenMana(float amount, float maxLimit) {
        if (!Float.isFinite(amount) || amount <= 0.0f || !Float.isFinite(maxLimit)) {
            return;
        }
        this.mana = Math.min(this.mana + amount, Math.max(0.0f, maxLimit));
    }

    public void fullRestore() {
        this.mana = this.maxMana;
    }

    public void fullRestore(float maxLimit) {
        this.mana = maxLimit;
    }

    public float getSchoolMastery(MagicSchool school) {
        return switch (school) {
            default -> throw new MatchException(null, null);
            case MagicSchool.WATER -> this.waterMastery;
            case MagicSchool.FIRE -> this.fireMastery;
            case MagicSchool.EARTH -> this.earthMastery;
            case MagicSchool.WIND -> this.windMastery;
            case MagicSchool.HEALING -> this.healingMastery;
            case MagicSchool.BARRIER -> this.barrierMastery;
            case MagicSchool.SWORD_ARTS -> this.getStanceMastery(SwordStyle.SWORD_GOD);
        };
    }

    public void addSchoolMastery(MagicSchool school, float amount) {
        switch (school) {
            case WATER: {
                this.waterMastery = Math.min(1.0f, this.waterMastery + amount);
                break;
            }
            case FIRE: {
                this.fireMastery = Math.min(1.0f, this.fireMastery + amount);
                break;
            }
            case EARTH: {
                this.earthMastery = Math.min(1.0f, this.earthMastery + amount);
                break;
            }
            case WIND: {
                this.windMastery = Math.min(1.0f, this.windMastery + amount);
                break;
            }
            case HEALING: {
                this.healingMastery = Math.min(1.0f, this.healingMastery + amount);
                break;
            }
            case BARRIER: {
                this.barrierMastery = Math.min(1.0f, this.barrierMastery + amount);
                break;
            }
        }
    }

    public void setSchoolMastery(MagicSchool school, float amount) {
        float clamped = clampFinite(amount, 0.0f, 1.0f);
        switch (school) {
            case WATER: {
                this.waterMastery = clamped;
                break;
            }
            case FIRE: {
                this.fireMastery = clamped;
                break;
            }
            case EARTH: {
                this.earthMastery = clamped;
                break;
            }
            case WIND: {
                this.windMastery = clamped;
                break;
            }
            case HEALING: {
                this.healingMastery = clamped;
                break;
            }
            case BARRIER: {
                this.barrierMastery = clamped;
                break;
            }
        }
    }

    public float getSpellMastery(ResourceLocation spellId) {
        return this.spellMasteryMap.getOrDefault(spellId, Float.valueOf(0.0f)).floatValue();
    }

    public void addSpellMastery(ResourceLocation spellId, float amount) {
        if (spellId == null || !Float.isFinite(amount) || amount <= 0.0f) return;
        float current = this.getSpellMastery(spellId);
        this.spellMasteryMap.put(spellId, Float.valueOf(Math.min(1.0f, current + amount)));
    }

    public void setSpellMastery(ResourceLocation spellId, float amount) {
        if (spellId == null) return;
        this.spellMasteryMap.put(spellId, Float.valueOf(clampFinite(amount, 0.0f, 1.0f)));
    }

    public float getStanceMastery(SwordStyle stance) {
        if (stance == null) {
            return this.baseSwordMastery;
        }
        return switch (stance) {
            default -> throw new MatchException(null, null);
            case SwordStyle.SWORD_GOD -> this.swordGodMastery;
            case SwordStyle.WATER_GOD -> this.waterGodMastery;
            case SwordStyle.NORTH_GOD -> this.northGodMastery;
        };
    }

    public void setSwordGodMastery(float mastery) {
        this.swordGodMastery = clampFinite(mastery, 0.0f, 1.0f);
    }

    public void setWaterGodMastery(float mastery) {
        this.waterGodMastery = clampFinite(mastery, 0.0f, 1.0f);
    }

    public void setNorthGodMastery(float mastery) {
        this.northGodMastery = clampFinite(mastery, 0.0f, 1.0f);
    }

    public SwordStyle getActiveStance() {
        return this.activeStance;
    }

    public void setActiveStance(SwordStyle activeStance) {
        this.activeStance = activeStance;
    }

    public boolean isStyleUnlocked(SwordStyle style) {
        if (style == null) {
            return true;
        }
        return switch (style) {
            default -> throw new MatchException(null, null);
            case SwordStyle.SWORD_GOD -> this.unlockedSwordGod;
            case SwordStyle.WATER_GOD -> this.unlockedWaterGod;
            case SwordStyle.NORTH_GOD -> this.unlockedNorthGod;
        };
    }

    public void unlockStyle(SwordStyle style) {
        if (style == null) {
            return;
        }
        switch (style) {
            case SWORD_GOD: {
                this.unlockedSwordGod = true;
                break;
            }
            case WATER_GOD: {
                this.unlockedWaterGod = true;
                break;
            }
            case NORTH_GOD: {
                this.unlockedNorthGod = true;
            }
        }
    }

    public boolean isToukiActive() {
        return this.isToukiActive;
    }

    public void setToukiActive(boolean active) {
        this.isToukiActive = active;
    }

    public boolean isAirCushionActive() {
        return this.isAirCushionActive;
    }

    public void setAirCushionActive(boolean active) {
        this.isAirCushionActive = active;
    }

    public int getShieldBlocks() {
        return this.shieldBlocks;
    }

    public void incrementShieldBlocks() {
        ++this.shieldBlocks;
    }

    private transient float lastSyncedEffectiveMax = -1.0f;

    public float getLastSyncedEffectiveMax() {
        return this.lastSyncedEffectiveMax;
    }

    public void setLastSyncedEffectiveMax(float value) {
        this.lastSyncedEffectiveMax = value;
    }

    public void setMana(float amount) {
        this.mana = Float.isFinite(amount) ? Math.max(0.0f, amount) : 0.0f;
    }

    public void setMana(float amount, float maxLimit) {
        float safeAmount = Float.isFinite(amount) ? amount : 0.0f;
        float safeLimit = Float.isFinite(maxLimit) ? Math.max(0.0f, maxLimit) : 0.0f;
        this.mana = Math.max(0.0f, Math.min(safeAmount, safeLimit));
    }

    public void setMaxMana(float amount) {
        this.maxMana = Float.isFinite(amount) ? Math.max(0.0f, amount) : 0.0f;
    }

    public void addMaxMana(float amount) {
        if (!Float.isFinite(amount) || amount <= 0.0f) {
            return;
        }
        double cap = MushokuConfig.MAX_MANA_CAP.get();
        if (cap > 0.0) {
            this.maxMana = (float) Math.min(cap, this.maxMana + amount);
        } else {
            this.maxMana += amount;
        }
    }

    public void setManaRegenRate(float amount) {
        this.manaRegenRate = Float.isFinite(amount) ? Math.max(0.0f, amount) : 0.0f;
    }

    public float getManaRegenRate() {
        return this.manaRegenRate;
    }

    public boolean hasUnlockedLongswordOfSilence() {
        return this.unlockedLongswordOfSilence;
    }

    public void setUnlockedLongswordOfSilence(boolean unlocked) {
        this.unlockedLongswordOfSilence = unlocked;
    }

    public boolean hasUnlockedNorthGodSmokeClones() {
        return this.unlockedNorthGodSmokeClones;
    }

    public void setUnlockedNorthGodSmokeClones(boolean unlocked) {
        this.unlockedNorthGodSmokeClones = unlocked;
    }

    public boolean hasUnlockedWaterGodDomain() {
        return this.unlockedWaterGodDomain;
    }

    public void setUnlockedWaterGodDomain(boolean unlocked) {
        this.unlockedWaterGodDomain = unlocked;
    }

    public void setItemCooldownEnd(ResourceLocation itemId, long endTimeMillis) {
        this.itemCooldownEnds.put(itemId, endTimeMillis);
    }

    public Map<ResourceLocation, Long> getItemCooldownEnds() {
        return this.itemCooldownEnds;
    }

    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("Mana", this.mana);
        tag.putFloat("MaxMana", this.maxMana);
        tag.putFloat("ManaRegenRate", this.manaRegenRate);
        tag.putFloat("WaterMastery", this.waterMastery);
        tag.putFloat("FireMastery", this.fireMastery);
        tag.putFloat("EarthMastery", this.earthMastery);
        tag.putFloat("WindMastery", this.windMastery);
        tag.putFloat("HealingMastery", this.healingMastery);
        tag.putFloat("BarrierMastery", this.barrierMastery);
        CompoundTag spellsTag = new CompoundTag();
        for (Map.Entry<ResourceLocation, Float> entry : this.spellMasteryMap.entrySet()) {
            spellsTag.putFloat(entry.getKey().toString(), entry.getValue().floatValue());
        }
        tag.put("SpellMastery", (Tag)spellsTag);
        tag.putFloat("BaseSwordMastery", this.baseSwordMastery);
        tag.putFloat("SwordGodMastery", this.swordGodMastery);
        tag.putFloat("WaterGodMastery", this.waterGodMastery);
        tag.putFloat("NorthGodMastery", this.northGodMastery);
        if (this.activeStance != null) {
            tag.putString("activeStance", this.activeStance.name());
        }
        tag.putBoolean("UnlockedSwordGod", this.unlockedSwordGod);
        tag.putBoolean("UnlockedWaterGod", this.unlockedWaterGod);
        tag.putBoolean("UnlockedNorthGod", this.unlockedNorthGod);
        tag.putInt("ShieldBlocks", this.shieldBlocks);
        tag.putBoolean("UnlockedLongswordOfSilence", this.unlockedLongswordOfSilence);
        tag.putBoolean("UnlockedNorthGodSmokeClones", this.unlockedNorthGodSmokeClones);
        tag.putBoolean("UnlockedWaterGodDomain", this.unlockedWaterGodDomain);
        CompoundTag cdTag = new CompoundTag();
        for (Map.Entry<ResourceLocation, Long> entry : this.itemCooldownEnds.entrySet()) {
            cdTag.putLong(entry.getKey().toString(), entry.getValue().longValue());
        }
        tag.put("ItemCooldownEnds", (Tag)cdTag);

        net.minecraft.nbt.ListTag circlesTag = new net.minecraft.nbt.ListTag();
        for (ResourceLocation id : this.studiedCircles) {
            circlesTag.add(net.minecraft.nbt.StringTag.valueOf(id.toString()));
        }
        tag.put("StudiedCircles", (Tag)circlesTag);

        CompoundTag plantTraitsTag = new CompoundTag();
        for (Map.Entry<ResourceLocation, Integer> entry : this.discoveredPlantTraits.entrySet()) {
            plantTraitsTag.putInt(entry.getKey().toString(), entry.getValue());
        }
        tag.put("DiscoveredPlantTraits", plantTraitsTag);

        if (this.soulAnchorPos != null && this.soulAnchorDim != null) {
            tag.putInt("SoulAnchorX", this.soulAnchorPos.getX());
            tag.putInt("SoulAnchorY", this.soulAnchorPos.getY());
            tag.putInt("SoulAnchorZ", this.soulAnchorPos.getZ());
            tag.putString("SoulAnchorDim", this.soulAnchorDim.toString());
        }

        return tag;
    }

    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        if (tag.contains("MaxMana")) {
            this.maxMana = tag.getFloat("MaxMana");
        }
        if (this.maxMana <= 0.0f) {
            this.maxMana = ((Double)MushokuConfig.DEFAULT_MAX_MANA.get()).floatValue();
        }
        if (tag.contains("Mana")) {
            this.mana = tag.getFloat("Mana");
        } else {
            this.mana = this.maxMana;
        }
        if (tag.contains("ManaRegenRate")) {
            this.manaRegenRate = tag.getFloat("ManaRegenRate");
        } else {
            this.manaRegenRate = ((Double)MushokuConfig.DEFAULT_MANA_REGEN_RATE.get()).floatValue();
        }
        this.waterMastery = tag.getFloat("WaterMastery");
        this.fireMastery = tag.getFloat("FireMastery");
        this.earthMastery = tag.getFloat("EarthMastery");
        this.windMastery = tag.getFloat("WindMastery");
        this.healingMastery = tag.getFloat("HealingMastery");
        this.barrierMastery = tag.getFloat("BarrierMastery");
        this.spellMasteryMap.clear();
        if (tag.contains("SpellMastery")) {
            CompoundTag spellsTag = tag.getCompound("SpellMastery");
            for (String key : spellsTag.getAllKeys()) {
                ResourceLocation parsed = ResourceLocation.tryParse(key);
                if (parsed != null) {
                    this.spellMasteryMap.put(parsed, Float.valueOf(clampFinite(spellsTag.getFloat(key), 0.0f, 1.0f)));
                }
            }
        }
        this.baseSwordMastery = tag.getFloat("BaseSwordMastery");
        this.swordGodMastery = clampFinite(tag.getFloat("SwordGodMastery"), 0.0f, 1.0f);
        this.waterGodMastery = clampFinite(tag.getFloat("WaterGodMastery"), 0.0f, 1.0f);
        this.northGodMastery = clampFinite(tag.getFloat("NorthGodMastery"), 0.0f, 1.0f);
        if (tag.contains("activeStance")) {
            try {
                this.activeStance = SwordStyle.valueOf(tag.getString("activeStance"));
            }
            catch (IllegalArgumentException e) {
                this.activeStance = null;
            }
        } else {
            this.activeStance = null;
        }
        this.unlockedSwordGod = tag.getBoolean("UnlockedSwordGod");
        this.unlockedWaterGod = tag.getBoolean("UnlockedWaterGod");
        this.unlockedNorthGod = tag.getBoolean("UnlockedNorthGod");
        this.shieldBlocks = tag.getInt("ShieldBlocks");
        if (tag.contains("UnlockedLongswordOfSilence")) {
            this.unlockedLongswordOfSilence = tag.getBoolean("UnlockedLongswordOfSilence");
        }
        if (tag.contains("UnlockedNorthGodSmokeClones")) {
            this.unlockedNorthGodSmokeClones = tag.getBoolean("UnlockedNorthGodSmokeClones");
        }
        if (tag.contains("UnlockedWaterGodDomain")) {
            this.unlockedWaterGodDomain = tag.getBoolean("UnlockedWaterGodDomain");
        }
        this.itemCooldownEnds.clear();
        if (tag.contains("ItemCooldownEnds")) {
            CompoundTag cdTag = tag.getCompound("ItemCooldownEnds");
            for (String key : cdTag.getAllKeys()) {
                ResourceLocation parsed = ResourceLocation.tryParse(key);
                if (parsed != null) {
                    this.itemCooldownEnds.put(parsed, cdTag.getLong(key));
                }
            }
        }
        this.studiedCircles.clear();
        if (tag.contains("StudiedCircles", Tag.TAG_LIST)) {
            net.minecraft.nbt.ListTag circlesTag = tag.getList("StudiedCircles", Tag.TAG_STRING);
            for (int i = 0; i < circlesTag.size(); i++) {
                ResourceLocation parsed = ResourceLocation.tryParse(circlesTag.getString(i));
                if (parsed != null) {
                    this.studiedCircles.add(parsed);
                }
            }
        }
        this.discoveredPlantTraits.clear();
        if (tag.contains("DiscoveredPlantTraits")) {
            CompoundTag ptTag = tag.getCompound("DiscoveredPlantTraits");
            for (String key : ptTag.getAllKeys()) {
                ResourceLocation parsed = ResourceLocation.tryParse(key);
                if (parsed != null) {
                    this.discoveredPlantTraits.put(parsed, ptTag.getInt(key));
                }
            }
        } else if (tag.contains("DiscoveredPlants", Tag.TAG_LIST)) {
            net.minecraft.nbt.ListTag plantsTag = tag.getList("DiscoveredPlants", Tag.TAG_STRING);
            for (int i = 0; i < plantsTag.size(); i++) {
                ResourceLocation parsed = ResourceLocation.tryParse(plantsTag.getString(i));
                if (parsed != null) {
                    this.discoveredPlantTraits.put(parsed, 1);
                }
            }
        }
        if (tag.contains("SoulAnchorX") && tag.contains("SoulAnchorDim")) {
            ResourceLocation parsedDim = ResourceLocation.tryParse(tag.getString("SoulAnchorDim"));
            if (parsedDim != null) {
                this.soulAnchorPos = new net.minecraft.core.BlockPos(
                        tag.getInt("SoulAnchorX"),
                        tag.getInt("SoulAnchorY"),
                        tag.getInt("SoulAnchorZ"));
                this.soulAnchorDim = parsedDim;
            } else {
                this.soulAnchorPos = null;
                this.soulAnchorDim = null;
            }
        } else {
            this.soulAnchorPos = null;
            this.soulAnchorDim = null;
        }
        this.isToukiActive = false;
        this.isAirCushionActive = false;
    }
}


