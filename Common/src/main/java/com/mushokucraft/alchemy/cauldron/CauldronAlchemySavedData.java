package com.mushokucraft.alchemy.cauldron;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class CauldronAlchemySavedData extends SavedData {
    private static final String DATA_NAME = "mushokucraft_cauldrons";

    public static final Factory<CauldronAlchemySavedData> FACTORY = new Factory<>(
            CauldronAlchemySavedData::new,
            CauldronAlchemySavedData::load,
            null
    );

    private final Map<BlockPos, ActiveCauldronData> cauldrons = new HashMap<>();

    public static CauldronAlchemySavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public ActiveCauldronData getOrCreate(BlockPos pos) {
        return this.cauldrons.computeIfAbsent(pos.immutable(), ActiveCauldronData::new);
    }

    public ActiveCauldronData get(BlockPos pos) {
        return this.cauldrons.get(pos);
    }

    public boolean has(BlockPos pos) {
        return this.cauldrons.containsKey(pos);
    }

    public void remove(BlockPos pos) {
        if (this.cauldrons.remove(pos) != null) {
            setDirty();
        }
    }

    public Map<BlockPos, ActiveCauldronData> getAll() {
        return this.cauldrons;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        for (ActiveCauldronData data : this.cauldrons.values()) {
            list.add(data.save(provider));
        }
        tag.put("Cauldrons", list);
        return tag;
    }

    public static CauldronAlchemySavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        CauldronAlchemySavedData data = new CauldronAlchemySavedData();
        if (tag.contains("Cauldrons", Tag.TAG_LIST)) {
            ListTag list = tag.getList("Cauldrons", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                ActiveCauldronData cauldron = ActiveCauldronData.load(list.getCompound(i), provider);
                data.cauldrons.put(cauldron.getPos(), cauldron);
            }
        }
        return data;
    }
}
