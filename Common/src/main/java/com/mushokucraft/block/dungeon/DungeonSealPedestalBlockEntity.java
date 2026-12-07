package com.mushokucraft.block.dungeon;

import com.mushokucraft.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DungeonSealPedestalBlockEntity extends BlockEntity {
    private String mode = "floor_seal"; // "floor_seal" or "boss_watch"
    private int floorNumber = 1;
    @Nullable
    private BlockPos bossMarkerPos = null;
    private final List<BlockPos> linkedGates = new ArrayList<>();
    private final List<BlockPos> linkedPortals = new ArrayList<>();

    public DungeonSealPedestalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DUNGEON_SEAL_PEDESTAL_BE.get(), pos, state);
    }

    public void configureFloorSeal(int floorNumber, List<BlockPos> gates, List<BlockPos> portals) {
        this.mode = "floor_seal";
        this.floorNumber = floorNumber;
        this.bossMarkerPos = null;
        this.linkedGates.clear();
        if (gates != null) this.linkedGates.addAll(gates);
        this.linkedPortals.clear();
        if (portals != null) this.linkedPortals.addAll(portals);
        syncToClients();
    }

    public void configureBossWatch(int floorNumber, BlockPos bossMarkerPos, List<BlockPos> gates, List<BlockPos> portals) {
        this.mode = "boss_watch";
        this.floorNumber = floorNumber;
        this.bossMarkerPos = bossMarkerPos;
        this.linkedGates.clear();
        if (gates != null) this.linkedGates.addAll(gates);
        this.linkedPortals.clear();
        if (portals != null) this.linkedPortals.addAll(portals);
        syncToClients();
    }

    public String getMode() {
        return mode;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    private void syncToClients() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DungeonSealPedestalBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) return;
        if (!"boss_watch".equals(be.mode)) return;
        if (state.getValue(DungeonSealPedestalBlock.ACTIVATED)) return;
        if ((sl.getGameTime() + Math.abs(pos.hashCode())) % 10 != 0) return;

        if (be.bossMarkerPos != null && sl.isLoaded(be.bossMarkerPos)) {
            if (sl.getBlockEntity(be.bossMarkerPos) instanceof DungeonSpawnMarkerBlockEntity marker) {
                if (marker.isBossDefeated() && !marker.isBossAlive(sl)) {
                    be.activateSeal(sl, null);
                }
            }
        }
    }

    public boolean tryActivate(ServerLevel sl, ServerPlayer player) {
        BlockState state = this.getBlockState();
        if (state.hasProperty(DungeonSealPedestalBlock.ACTIVATED) && state.getValue(DungeonSealPedestalBlock.ACTIVATED)) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_seal_already_broken"), true);
            return false;
        }

        if ("boss_watch".equals(this.mode)) {
            if (player.isCreative()) {
                activateSeal(sl, player);
                return true;
            }
            if (this.bossMarkerPos != null && sl.getBlockEntity(this.bossMarkerPos) instanceof DungeonSpawnMarkerBlockEntity marker) {
                if (marker.isBossDefeated() && !marker.isBossAlive(sl)) {
                    activateSeal(sl, player);
                    return true;
                }
            }
            player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_seal_requires_boss"), true);
            sl.playSound(null, this.worldPosition, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 0.8f, 0.6f);
            return false;
        }

        // For floor_seal: force any untriggered chamber marker first, then require clearing guardians in this chamber (unless Creative)
        if (!player.isCreative()) {
            if (player instanceof ServerPlayer sp) {
                for (BlockPos checkPos : BlockPos.betweenClosed(
                        this.worldPosition.offset(-4, -2, -4),
                        this.worldPosition.offset(4, 3, 4))) {
                    if (sl.getBlockEntity(checkPos) instanceof DungeonSpawnMarkerBlockEntity marker
                            && !marker.hasTriggered(sp.getUUID())) {
                        marker.triggerForPlayer(sl, sp);
                    }
                }
            }
            AABB roomBox = new AABB(
                    this.worldPosition.getX() - 7.5, this.worldPosition.getY() - 2.0, this.worldPosition.getZ() - 7.5,
                    this.worldPosition.getX() + 8.5, this.worldPosition.getY() + 4.5, this.worldPosition.getZ() + 8.5
            );
            List<Monster> guardians = sl.getEntitiesOfClass(Monster.class, roomBox, m -> m.isAlive() && !m.isAlliedTo(player));
            if (!guardians.isEmpty()) {
                player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_seal_guardians_alive", guardians.size()), true);
                sl.playSound(null, this.worldPosition, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.BLOCKS, 0.9f, 0.7f);
                return false;
            }
        }

        activateSeal(sl, player);
        return true;
    }

    public void activateSeal(ServerLevel sl, @Nullable Player actor) {
        BlockState state = this.getBlockState();
        if (state.hasProperty(DungeonSealPedestalBlock.ACTIVATED) && !state.getValue(DungeonSealPedestalBlock.ACTIVATED)) {
            sl.setBlock(this.worldPosition, state.setValue(DungeonSealPedestalBlock.ACTIVATED, true), 3);
        }

        for (BlockPos gatePos : this.linkedGates) {
            if (!sl.hasChunk(gatePos.getX() >> 4, gatePos.getZ() >> 4)) {
                sl.getChunk(gatePos.getX() >> 4, gatePos.getZ() >> 4);
            }
            BlockState gs = sl.getBlockState(gatePos);
            if (gs.getBlock() instanceof DungeonBarrierGateBlock && !gs.getValue(DungeonBarrierGateBlock.OPEN)) {
                sl.setBlock(gatePos, gs.setValue(DungeonBarrierGateBlock.OPEN, true), 3);
                sl.sendParticles(ParticleTypes.END_ROD, gatePos.getX() + 0.5, gatePos.getY() + 0.5, gatePos.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.05);
            }
        }

        for (BlockPos portalPos : this.linkedPortals) {
            if (!sl.hasChunk(portalPos.getX() >> 4, portalPos.getZ() >> 4)) {
                sl.getChunk(portalPos.getX() >> 4, portalPos.getZ() >> 4);
            }
            BlockState ps = sl.getBlockState(portalPos);
            if (ps.getBlock() instanceof DungeonFloorPortalBlock && !ps.getValue(DungeonFloorPortalBlock.ACTIVE)) {
                sl.setBlock(portalPos, ps.setValue(DungeonFloorPortalBlock.ACTIVE, true), 3);
                sl.sendParticles(ParticleTypes.REVERSE_PORTAL, portalPos.getX() + 0.5, portalPos.getY() + 0.4, portalPos.getZ() + 0.5, 20, 0.4, 0.3, 0.4, 0.1);
            }
        }

        sl.playSound(null, this.worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.3f, 1.35f);
        sl.playSound(null, this.worldPosition, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.0f, 0.8f);
        sl.sendParticles(ParticleTypes.FLASH, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 1.2, this.worldPosition.getZ() + 0.5, 2, 0.1, 0.1, 0.1, 0.0);
        sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 1.0, this.worldPosition.getZ() + 0.5, 35, 0.8, 0.6, 0.8, 0.15);

        Component announcement = "boss_watch".equals(this.mode)
                ? Component.translatable("message.mushokucraft.dungeon_boss_vault_unlocked")
                : Component.translatable("message.mushokucraft.dungeon_floor_seal_broken", this.floorNumber);

        AABB broadcastBox = new AABB(this.worldPosition).inflate(80.0);
        for (ServerPlayer nearby : sl.getEntitiesOfClass(ServerPlayer.class, broadcastBox)) {
            nearby.displayClientMessage(announcement, false);
        }
        if (actor instanceof ServerPlayer sp && !broadcastBox.contains(sp.position())) {
            sp.displayClientMessage(announcement, false);
        }

        syncToClients();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("Mode", this.mode);
        tag.putInt("FloorNumber", this.floorNumber);
        if (this.bossMarkerPos != null) {
            tag.putInt("BossMX", this.bossMarkerPos.getX());
            tag.putInt("BossMY", this.bossMarkerPos.getY());
            tag.putInt("BossMZ", this.bossMarkerPos.getZ());
        }
        tag.put("LinkedGates", savePosList(this.linkedGates));
        tag.put("LinkedPortals", savePosList(this.linkedPortals));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Mode")) this.mode = tag.getString("Mode");
        if (tag.contains("FloorNumber")) this.floorNumber = tag.getInt("FloorNumber");
        if (tag.contains("BossMX") && tag.contains("BossMY") && tag.contains("BossMZ")) {
            this.bossMarkerPos = new BlockPos(tag.getInt("BossMX"), tag.getInt("BossMY"), tag.getInt("BossMZ"));
        } else {
            this.bossMarkerPos = null;
        }
        loadPosList(tag, "LinkedGates", this.linkedGates);
        loadPosList(tag, "LinkedPortals", this.linkedPortals);
    }

    private static ListTag savePosList(List<BlockPos> list) {
        ListTag lt = new ListTag();
        for (BlockPos p : list) {
            CompoundTag t = new CompoundTag();
            t.putInt("X", p.getX());
            t.putInt("Y", p.getY());
            t.putInt("Z", p.getZ());
            lt.add(t);
        }
        return lt;
    }

    private static void loadPosList(CompoundTag tag, String key, List<BlockPos> dest) {
        dest.clear();
        if (tag.contains(key, Tag.TAG_LIST)) {
            ListTag lt = tag.getList(key, Tag.TAG_COMPOUND);
            for (int i = 0; i < lt.size(); i++) {
                CompoundTag t = lt.getCompound(i);
                dest.add(new BlockPos(t.getInt("X"), t.getInt("Y"), t.getInt("Z")));
            }
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }
}
