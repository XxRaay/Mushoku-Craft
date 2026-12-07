package com.mushokucraft.dungeon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class DungeonSavedData extends SavedData {
    private static final String DATA_NAME = "mushokucraft_dungeons";

    public static final Factory<DungeonSavedData> FACTORY = new Factory<>(
            DungeonSavedData::new,
            DungeonSavedData::load,
            null
    );

    public record ProtectedDungeonEntry(String dungeonType, BoundingBox bounds, BlockPos anchorPos, long seed,
                                        List<BoundingBox> protectionBoxes) {
        public ProtectedDungeonEntry(String dungeonType, BoundingBox bounds, BlockPos anchorPos, long seed) {
            this(dungeonType, bounds, anchorPos, seed, List.of(bounds));
        }

        public boolean contains(BlockPos pos) {
            if (!bounds.isInside(pos)) {
                return false;
            }
            if (protectionBoxes == null || protectionBoxes.isEmpty()) {
                return true;
            }
            for (BoundingBox box : protectionBoxes) {
                if (box.isInside(pos)) {
                    return true;
                }
            }
            return false;
        }

        public CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putString("Type", dungeonType);
            tag.putInt("MinX", bounds.minX());
            tag.putInt("MinY", bounds.minY());
            tag.putInt("MinZ", bounds.minZ());
            tag.putInt("MaxX", bounds.maxX());
            tag.putInt("MaxY", bounds.maxY());
            tag.putInt("MaxZ", bounds.maxZ());
            tag.putInt("AnchorX", anchorPos.getX());
            tag.putInt("AnchorY", anchorPos.getY());
            tag.putInt("AnchorZ", anchorPos.getZ());
            tag.putLong("Seed", seed);
            if (protectionBoxes != null && !protectionBoxes.isEmpty()) {
                ListTag subList = new ListTag();
                for (BoundingBox box : protectionBoxes) {
                    CompoundTag bTag = new CompoundTag();
                    bTag.putInt("MinX", box.minX());
                    bTag.putInt("MinY", box.minY());
                    bTag.putInt("MinZ", box.minZ());
                    bTag.putInt("MaxX", box.maxX());
                    bTag.putInt("MaxY", box.maxY());
                    bTag.putInt("MaxZ", box.maxZ());
                    subList.add(bTag);
                }
                tag.put("SubBounds", subList);
            }
            return tag;
        }

        public static ProtectedDungeonEntry load(CompoundTag tag) {
            String type = tag.getString("Type");
            BoundingBox box = new BoundingBox(
                    tag.getInt("MinX"), tag.getInt("MinY"), tag.getInt("MinZ"),
                    tag.getInt("MaxX"), tag.getInt("MaxY"), tag.getInt("MaxZ")
            );
            BlockPos anchor = new BlockPos(tag.getInt("AnchorX"), tag.getInt("AnchorY"), tag.getInt("AnchorZ"));
            long seed = tag.getLong("Seed");
            List<BoundingBox> subBoxes = new ArrayList<>();
            if (tag.contains("SubBounds", Tag.TAG_LIST)) {
                ListTag subList = tag.getList("SubBounds", Tag.TAG_COMPOUND);
                for (int i = 0; i < subList.size(); i++) {
                    CompoundTag bTag = subList.getCompound(i);
                    subBoxes.add(new BoundingBox(
                            bTag.getInt("MinX"), bTag.getInt("MinY"), bTag.getInt("MinZ"),
                            bTag.getInt("MaxX"), bTag.getInt("MaxY"), bTag.getInt("MaxZ")
                    ));
                }
            }
            if (subBoxes.isEmpty()) {
                subBoxes.add(box);
            }
            return new ProtectedDungeonEntry(type, box, anchor, seed, List.copyOf(subBoxes));
        }
    }

    /**
     * Thread-safe staging queue for worldgen chunk-worker threads so they never touch SavedData off-thread.
     */
    private static final Map<ResourceKey<Level>, ConcurrentLinkedQueue<ProtectedDungeonEntry>> PENDING_ENTRIES = new ConcurrentHashMap<>();

    private final List<ProtectedDungeonEntry> dungeons = new ArrayList<>();
    private final Map<BlockPos, BlockPos> entranceLinks = new HashMap<>();
    private int nextTeleportSlot = 0;

    public static DungeonSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public static void queueWorldgenRegistration(ResourceKey<Level> dimension, String dungeonType, BoundingBox bounds, BlockPos anchorPos, long seed) {
        queueWorldgenRegistration(dimension, dungeonType, bounds, List.of(bounds), anchorPos, seed);
    }

    public static void queueWorldgenRegistration(ResourceKey<Level> dimension, String dungeonType, BoundingBox bounds,
                                                 List<BoundingBox> protectionBoxes, BlockPos anchorPos, long seed) {
        List<BoundingBox> boxes = (protectionBoxes == null || protectionBoxes.isEmpty())
                ? List.of(bounds)
                : List.copyOf(protectionBoxes);
        PENDING_ENTRIES.computeIfAbsent(dimension, k -> new ConcurrentLinkedQueue<>())
                .add(new ProtectedDungeonEntry(dungeonType, bounds, anchorPos.immutable(), seed, boxes));
    }

    public static void clearPending() {
        PENDING_ENTRIES.clear();
    }

    public static void flushPending(MinecraftServer server) {
        for (Map.Entry<ResourceKey<Level>, ConcurrentLinkedQueue<ProtectedDungeonEntry>> entry : PENDING_ENTRIES.entrySet()) {
            ServerLevel level = server.getLevel(entry.getKey());
            if (level == null) continue;
            ConcurrentLinkedQueue<ProtectedDungeonEntry> queue = entry.getValue();
            if (queue.isEmpty()) continue;

            DungeonSavedData data = get(level);
            ProtectedDungeonEntry item;
            while ((item = queue.poll()) != null) {
                data.registerEntry(item);
            }
        }
    }

    public static boolean isPendingProtected(ResourceKey<Level> dimension, BlockPos pos) {
        ConcurrentLinkedQueue<ProtectedDungeonEntry> queue = PENDING_ENTRIES.get(dimension);
        if (queue == null || queue.isEmpty()) return false;
        for (ProtectedDungeonEntry entry : queue) {
            if (entry.contains(pos)) {
                return true;
            }
        }
        return false;
    }

    public synchronized void registerEntry(ProtectedDungeonEntry entry) {
        for (ProtectedDungeonEntry existing : this.dungeons) {
            if (existing.bounds().equals(entry.bounds()) && existing.anchorPos().equals(entry.anchorPos())) {
                return;
            }
        }
        this.dungeons.add(entry);
        setDirty();
    }

    public synchronized void registerDungeonBounds(String dungeonType, BoundingBox bounds, BlockPos anchorPos, long seed) {
        registerEntry(new ProtectedDungeonEntry(dungeonType, bounds, anchorPos.immutable(), seed));
    }

    public synchronized void registerDungeonBounds(String dungeonType, BoundingBox bounds, List<BoundingBox> protectionBoxes, BlockPos anchorPos, long seed) {
        List<BoundingBox> boxes = (protectionBoxes == null || protectionBoxes.isEmpty())
                ? List.of(bounds)
                : List.copyOf(protectionBoxes);
        registerEntry(new ProtectedDungeonEntry(dungeonType, bounds, anchorPos.immutable(), seed, boxes));
    }

    public synchronized boolean isProtected(BlockPos pos) {
        for (ProtectedDungeonEntry entry : this.dungeons) {
            if (entry.contains(pos)) {
                return true;
            }
        }
        return false;
    }

    public synchronized List<ProtectedDungeonEntry> getDungeonsSnapshot() {
        return new ArrayList<>(this.dungeons);
    }

    public synchronized int allocateNextTeleportSlot() {
        int slot = this.nextTeleportSlot++;
        setDirty();
        return slot;
    }

    public synchronized void setEntranceLink(BlockPos surfacePos, BlockPos labyrinthReturnPos) {
        this.entranceLinks.put(surfacePos.immutable(), labyrinthReturnPos.immutable());
        setDirty();
    }

    public synchronized BlockPos getEntranceLink(BlockPos surfacePos) {
        return this.entranceLinks.get(surfacePos);
    }

    @Override
    public synchronized CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        for (ProtectedDungeonEntry entry : this.dungeons) {
            list.add(entry.save());
        }
        tag.put("Dungeons", list);
        tag.putInt("NextTeleportSlot", this.nextTeleportSlot);

        ListTag linkList = new ListTag();
        for (Map.Entry<BlockPos, BlockPos> e : this.entranceLinks.entrySet()) {
            CompoundTag lt = new CompoundTag();
            lt.putInt("SX", e.getKey().getX());
            lt.putInt("SY", e.getKey().getY());
            lt.putInt("SZ", e.getKey().getZ());
            lt.putInt("LX", e.getValue().getX());
            lt.putInt("LY", e.getValue().getY());
            lt.putInt("LZ", e.getValue().getZ());
            linkList.add(lt);
        }
        tag.put("EntranceLinks", linkList);
        return tag;
    }

    public static DungeonSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        DungeonSavedData data = new DungeonSavedData();
        if (tag.contains("Dungeons", Tag.TAG_LIST)) {
            ListTag list = tag.getList("Dungeons", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                data.dungeons.add(ProtectedDungeonEntry.load(list.getCompound(i)));
            }
        }
        data.nextTeleportSlot = tag.getInt("NextTeleportSlot");
        if (tag.contains("EntranceLinks", Tag.TAG_LIST)) {
            ListTag linkList = tag.getList("EntranceLinks", Tag.TAG_COMPOUND);
            for (int i = 0; i < linkList.size(); i++) {
                CompoundTag lt = linkList.getCompound(i);
                BlockPos sPos = new BlockPos(lt.getInt("SX"), lt.getInt("SY"), lt.getInt("SZ"));
                BlockPos lPos = new BlockPos(lt.getInt("LX"), lt.getInt("LY"), lt.getInt("LZ"));
                data.entranceLinks.put(sPos, lPos);
            }
        }
        return data;
    }
}
