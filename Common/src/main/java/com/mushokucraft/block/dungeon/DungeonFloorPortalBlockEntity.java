package com.mushokucraft.block.dungeon;

import com.mushokucraft.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class DungeonFloorPortalBlockEntity extends BlockEntity {
    private static final long PORTAL_COOLDOWN_MS = 3000L;
    private static final long HINT_COOLDOWN_MS = 2500L;
    private static final Map<UUID, Long> PORTAL_COOLDOWNS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LOCKED_HINT_COOLDOWNS = new ConcurrentHashMap<>();

    private String portalRole = "next_floor"; // intra_floor, next_floor, prev_floor, return_surface
    @Nullable
    private BlockPos targetPos;
    @Nullable
    private ResourceLocation targetDim;
    private int channelColor = 0;

    public DungeonFloorPortalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DUNGEON_FLOOR_PORTAL_BE.get(), pos, state);
    }

    public void configure(String portalRole, @Nullable BlockPos targetPos, @Nullable ResourceLocation targetDim, int channelColor) {
        this.portalRole = portalRole != null ? portalRole : "next_floor";
        this.targetPos = targetPos;
        this.targetDim = targetDim;
        this.channelColor = channelColor;
        syncToClients();
    }

    public String getPortalRole() {
        return portalRole;
    }

    @Nullable
    public BlockPos getTargetPos() {
        return targetPos;
    }

    @Nullable
    public ResourceLocation getTargetDim() {
        return targetDim;
    }

    public int getChannelColor() {
        return channelColor;
    }

    private void syncToClients() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DungeonFloorPortalBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) return;
        if (sl.getGameTime() % 2 != 0) return;

        AABB padBox = new AABB(
                pos.getX() + 0.1, pos.getY(), pos.getZ() + 0.1,
                pos.getX() + 0.9, pos.getY() + 1.2, pos.getZ() + 0.9
        );
        List<ServerPlayer> players = sl.getEntitiesOfClass(ServerPlayer.class, padBox, p -> p.isAlive() && !p.isSpectator());
        if (players.isEmpty()) return;

        boolean active = state.getValue(DungeonFloorPortalBlock.ACTIVE);
        long now = System.currentTimeMillis();

        for (ServerPlayer sp : players) {
            if (!active) {
                long nextHint = LOCKED_HINT_COOLDOWNS.getOrDefault(sp.getUUID(), 0L);
                if (now >= nextHint) {
                    LOCKED_HINT_COOLDOWNS.put(sp.getUUID(), now + HINT_COOLDOWN_MS);
                    sp.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_portal_sealed"), true);
                }
                continue;
            }

            long readyAt = PORTAL_COOLDOWNS.getOrDefault(sp.getUUID(), 0L);
            if (now < readyAt) continue;

            if (be.teleportPlayer(sl, sp)) {
                PORTAL_COOLDOWNS.put(sp.getUUID(), now + PORTAL_COOLDOWN_MS);
            }
        }
    }

    public boolean tryManualUse(ServerLevel sl, ServerPlayer sp) {
        BlockState state = this.getBlockState();
        if (!state.getValue(DungeonFloorPortalBlock.ACTIVE)) {
            sp.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_portal_sealed"), true);
            return false;
        }
        long now = System.currentTimeMillis();
        long readyAt = PORTAL_COOLDOWNS.getOrDefault(sp.getUUID(), 0L);
        if (now < readyAt) {
            return false;
        }
        if (teleportPlayer(sl, sp)) {
            PORTAL_COOLDOWNS.put(sp.getUUID(), now + PORTAL_COOLDOWN_MS);
            return true;
        }
        return false;
    }

    private boolean teleportPlayer(ServerLevel originLevel, ServerPlayer player) {
        ServerLevel destLevel = originLevel;
        if (this.targetDim != null && !this.targetDim.equals(originLevel.dimension().location())) {
            ServerLevel other = originLevel.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, this.targetDim));
            if (other != null) {
                destLevel = other;
            }
        }

        BlockPos destPos = this.targetPos;
        if (destPos == null) {
            if ("return_surface".equals(this.portalRole)) {
                destLevel = originLevel.getServer().overworld();
                destPos = destLevel.getSharedSpawnPos();
            } else {
                return false;
            }
        }

        if (!destLevel.hasChunk(destPos.getX() >> 4, destPos.getZ() >> 4)) {
            destLevel.getChunk(destPos.getX() >> 4, destPos.getZ() >> 4);
        }
        if ("return_surface".equals(this.portalRole)) {
            destPos = com.mushokucraft.dungeon.DungeonManager.findSafeLandingPos(destLevel, destPos);
        }

        double ox = this.worldPosition.getX() + 0.5;
        double oy = this.worldPosition.getY() + 0.3;
        double oz = this.worldPosition.getZ() + 0.5;
        originLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, ox, oy, oz, 35, 0.4, 0.5, 0.4, 0.15);
        originLevel.playSound(null, this.worldPosition, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0f, 1.15f);

        double tx = destPos.getX() + 0.5;
        double ty = destPos.getY() + 0.2;
        double tz = destPos.getZ() + 0.5;

        if (player.isPassenger()) {
            player.stopRiding();
        }
        if (destLevel == originLevel) {
            player.teleportTo(tx, ty, tz);
        } else {
            player.teleportTo(destLevel, tx, ty, tz, player.getYRot(), player.getXRot());
        }
        player.fallDistance = 0.0f;
        player.resetFallDistance();

        destLevel.sendParticles(ParticleTypes.PORTAL, tx, ty + 0.4, tz, 40, 0.4, 0.5, 0.4, 0.2);
        destLevel.playSound(null, destPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0f, 1.25f);

        String msgKey = switch (this.portalRole) {
            case "return_surface" -> "message.mushokucraft.dungeon_portal_returned_surface";
            case "next_floor" -> "message.mushokucraft.dungeon_portal_next_floor";
            case "prev_floor" -> "message.mushokucraft.dungeon_portal_prev_floor";
            default -> "message.mushokucraft.dungeon_portal_warped";
        };
        player.displayClientMessage(Component.translatable(msgKey), true);
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("PortalRole", this.portalRole);
        tag.putInt("ChannelColor", this.channelColor);
        if (this.targetPos != null) {
            tag.putInt("TargetX", this.targetPos.getX());
            tag.putInt("TargetY", this.targetPos.getY());
            tag.putInt("TargetZ", this.targetPos.getZ());
        }
        if (this.targetDim != null) {
            tag.putString("TargetDim", this.targetDim.toString());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("PortalRole")) this.portalRole = tag.getString("PortalRole");
        if (tag.contains("ChannelColor")) this.channelColor = tag.getInt("ChannelColor");
        if (tag.contains("TargetX") && tag.contains("TargetY") && tag.contains("TargetZ")) {
            this.targetPos = new BlockPos(tag.getInt("TargetX"), tag.getInt("TargetY"), tag.getInt("TargetZ"));
        } else {
            this.targetPos = null;
        }
        if (tag.contains("TargetDim")) {
            this.targetDim = ResourceLocation.tryParse(tag.getString("TargetDim"));
        } else {
            this.targetDim = null;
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
