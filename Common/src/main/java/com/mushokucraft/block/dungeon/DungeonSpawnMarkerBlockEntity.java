package com.mushokucraft.block.dungeon;

import com.mushokucraft.MushokuCraftCommon;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class DungeonSpawnMarkerBlockEntity extends BlockEntity implements GeoBlockEntity {
    public static final ResourceLocation RIFT_STALKER_ID = ResourceLocation.fromNamespaceAndPath("mushokucraft", "rift_stalker");
    public static final ResourceLocation WARP_SENTINEL_ID = ResourceLocation.fromNamespaceAndPath("mushokucraft", "warp_sentinel");
    public static final ResourceLocation MANATITE_HYDRA_ID = ResourceLocation.fromNamespaceAndPath("mushokucraft", "manatite_hydra");
    public static final ResourceLocation LIVING_AEGIS_ID = ResourceLocation.fromNamespaceAndPath("mushokucraft", "living_aegis");
    public static final ResourceLocation SEAL_WEAVER_ID = ResourceLocation.fromNamespaceAndPath("mushokucraft", "seal_weaver");
    public static final ResourceLocation BASTION_ARCHON_ID = ResourceLocation.fromNamespaceAndPath("mushokucraft", "bastion_archon");
    public static final String BOSS_MARKER_TAG = "mushokucraft_boss_marker";
    public static final String BOSS_MARKER_POS_PREFIX = "mushokucraft_boss_marker_pos:";

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private String markerVariant = "teleport"; // teleport, barrier, teleport_boss, barrier_boss
    private String encounterId = "";
    private final List<String> entityIds = new ArrayList<>();
    private int spawnCount = 2;
    private double triggerRadius = 0.0;
    private boolean isBoss = false;
    @Nullable
    private BlockPos bossSpawnPos = null;
    @Nullable
    private UUID activeBossUUID = null;
    private boolean bossDefeated = false;
    private int missingBossChecks = 0;
    private final Set<UUID> triggeredPlayers = new LinkedHashSet<>();

    public DungeonSpawnMarkerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DUNGEON_SPAWN_MARKER_BE.get(), pos, state);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idle_controller", 0, state -> {
            state.getController().setAnimation(IDLE_ANIM);
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    public void configure(String markerVariant, String encounterId, List<String> entityIds, int spawnCount, double triggerRadius, boolean isBoss, @Nullable BlockPos bossSpawnPos) {
        this.markerVariant = markerVariant != null ? markerVariant : "teleport";
        this.encounterId = encounterId != null ? encounterId : "";
        this.entityIds.clear();
        if (entityIds != null) {
            this.entityIds.addAll(entityIds);
        }
        this.spawnCount = Math.max(1, spawnCount);
        this.triggerRadius = triggerRadius;
        this.isBoss = isBoss;
        this.bossSpawnPos = bossSpawnPos;
        syncToClients();
    }

    public String getMarkerVariant() {
        return markerVariant;
    }

    public String getEncounterId() {
        return encounterId;
    }

    public int getSpawnCount() {
        return spawnCount;
    }

    public boolean isBoss() {
        return isBoss;
    }

    public double getEffectiveTriggerRadius() {
        if (this.triggerRadius > 0.0) {
            return this.triggerRadius;
        }
        return this.isBoss
                ? MushokuConfig.DUNGEON_BOSS_MARKER_TRIGGER_RADIUS.get()
                : MushokuConfig.DUNGEON_MARKER_TRIGGER_RADIUS.get();
    }

    public boolean hasTriggered(UUID playerId) {
        return playerId != null && this.triggeredPlayers.contains(playerId);
    }

    public boolean hasAnyTriggered() {
        return !this.triggeredPlayers.isEmpty();
    }

    public Set<UUID> getTriggeredPlayers() {
        return Collections.unmodifiableSet(this.triggeredPlayers);
    }

    @Nullable
    public UUID getActiveBossUUID() {
        return activeBossUUID;
    }

    public boolean isBossAlive(ServerLevel level) {
        if (this.activeBossUUID == null) return false;
        Entity e = level.getEntity(this.activeBossUUID);
        return e != null && e.isAlive();
    }

    public boolean isBossDefeated() {
        return this.bossDefeated;
    }

    public void markBossDefeated(@Nullable UUID bossId) {
        if (!this.isBoss) return;
        if (bossId == null || this.activeBossUUID == null || this.activeBossUUID.equals(bossId)) {
            this.activeBossUUID = null;
            this.missingBossChecks = 0;
            this.bossDefeated = true;
            this.syncToClients();
        }
    }

    private static boolean areArenaChunksLoaded(ServerLevel sl, BlockPos center, @Nullable BlockPos bossAnchor) {
        int baseCx = (bossAnchor != null ? bossAnchor.getX() : center.getX()) >> 4;
        int baseCz = (bossAnchor != null ? bossAnchor.getZ() : center.getZ()) >> 4;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (!sl.areEntitiesLoaded(ChunkPos.asLong(baseCx + dx, baseCz + dz))) {
                    return false;
                }
            }
        }
        if (bossAnchor != null && !sl.areEntitiesLoaded(ChunkPos.asLong(center.getX() >> 4, center.getZ() >> 4))) {
            return false;
        }
        return true;
    }

    public void resetTriggeredPlayers() {
        this.triggeredPlayers.clear();
        this.activeBossUUID = null;
        this.bossDefeated = false;
        this.missingBossChecks = 0;
        syncToClients();
    }

    public void resetPlayer(UUID playerId) {
        if (this.triggeredPlayers.remove(playerId)) {
            syncToClients();
        }
    }

    private void syncToClients() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DungeonSpawnMarkerBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) return;
        if ((sl.getGameTime() + Math.abs(pos.hashCode())) % 5 != 0) return;

        // Prune dead activeBossUUID safely without false unlocks while arena chunks are not entity-loaded
        if (be.isBoss && be.activeBossUUID != null) {
            Entity boss = sl.getEntity(be.activeBossUUID);
            if (boss != null) {
                be.missingBossChecks = 0;
                if (!boss.isAlive()) {
                    be.markBossDefeated(boss.getUUID());
                }
            } else if (areArenaChunksLoaded(sl, pos, be.bossSpawnPos)) {
                be.missingBossChecks++;
                if (be.missingBossChecks >= 6) {
                    be.activeBossUUID = null;
                    be.missingBossChecks = 0;
                    be.bossDefeated = true;
                    be.syncToClients();
                }
            }
        }

        double radius = be.getEffectiveTriggerRadius();
        double radiusSq = radius * radius;
        AABB scanBox = new AABB(
                pos.getX() + 0.5 - radius, pos.getY() - 3.5, pos.getZ() + 0.5 - radius,
                pos.getX() + 0.5 + radius, pos.getY() + 4.5, pos.getZ() + 0.5 + radius
        );

        List<ServerPlayer> candidates = sl.getEntitiesOfClass(ServerPlayer.class, scanBox, p -> {
            if (!p.isAlive() || p.isSpectator()) return false;
            if (p.isCreative() && !MushokuConfig.DUNGEON_TRIGGER_IN_CREATIVE.get()) return false;
            if (be.hasTriggered(p.getUUID())) return false;
            if (Math.abs(p.getY() - pos.getY()) > 3.5) return false;
            double dx = p.getX() - (pos.getX() + 0.5);
            double dz = p.getZ() - (pos.getZ() + 0.5);
            return (dx * dx + dz * dz) <= radiusSq;
        });

        for (ServerPlayer player : candidates) {
            if (!hasRoomLineOfSight(sl, pos, player)) continue;
            be.triggerForPlayer(sl, player);
        }
    }

    /**
     * Prevents markers from triggering across solid walls or closed barrier gates from an adjacent corridor.
     */
    private static boolean hasRoomLineOfSight(Level level, BlockPos markerPos, Player player) {
        Vec3[] targets = new Vec3[]{
                Vec3.atCenterOf(markerPos).add(0.0, 0.85, 0.0),
                Vec3.atCenterOf(markerPos).add(0.0, 0.35, 0.0)
        };
        Vec3 eye = player.getEyePosition();
        Vec3 waist = player.position().add(0.0, 0.9, 0.0);

        for (Vec3 t : targets) {
            HitResult r1 = level.clip(new ClipContext(eye, t, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (r1.getType() == HitResult.Type.MISS) return true;
            HitResult r2 = level.clip(new ClipContext(waist, t, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (r2.getType() == HitResult.Type.MISS) return true;
        }
        return false;
    }

    public boolean triggerForPlayer(ServerLevel sl, ServerPlayer player) {
        if (this.triggeredPlayers.contains(player.getUUID())) {
            return false;
        }

        if (this.isBoss) {
            // Co-op Boss Logic:
            // If a boss for this marker is already alive on the arena right now, join the ongoing fight.
            if (this.activeBossUUID != null) {
                Entity existing = sl.getEntity(this.activeBossUUID);
                if (existing != null && existing.isAlive()) {
                    this.triggeredPlayers.add(player.getUUID());
                    this.syncToClients();
                    if (existing instanceof Mob mob && mob.getTarget() == null) {
                        mob.setTarget(player);
                    }
                    player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_boss_coop_joined", existing.getDisplayName()), true);
                    sl.playSound(null, this.worldPosition, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.HOSTILE, 0.8f, 1.2f);
                    return true;
                }
                if (!areArenaChunksLoaded(sl, this.worldPosition, this.bossSpawnPos)) {
                    return false;
                }
                this.activeBossUUID = null;
                this.missingBossChecks = 0;
            }

            // Otherwise spawn a fresh boss for this player
            ResourceLocation bossId = resolveBossEntityId();
            BlockPos desiredPos = this.bossSpawnPos != null ? this.bossSpawnPos : this.worldPosition;
            Entity spawned = spawnMobById(sl, bossId, desiredPos, player, true);
            if (spawned == null) {
                return false;
            }
            spawned.addTag(BOSS_MARKER_TAG);
            spawned.addTag(BOSS_MARKER_POS_PREFIX + this.worldPosition.asLong());
            this.triggeredPlayers.add(player.getUUID());
            this.activeBossUUID = spawned.getUUID();
            this.missingBossChecks = 0;
            spawnBurstFx(sl, true);
            player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_boss_awakened", spawned.getDisplayName()), true);
            this.syncToClients();
            return true;
        }

        // Standard encounter wave for this specific player
        List<ResourceLocation> ids = resolveMobWaveIds(sl.getRandom());
        int spawnedCount = 0;
        for (ResourceLocation mobId : ids) {
            if (spawnMobById(sl, mobId, this.worldPosition, player, false) != null) {
                spawnedCount++;
            }
        }
        if (spawnedCount == 0) {
            return false;
        }
        this.triggeredPlayers.add(player.getUUID());
        this.syncToClients();
        spawnBurstFx(sl, false);
        player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_ambush_triggered"), true);
        return true;
    }

    private ResourceLocation resolveBossEntityId() {
        if (!this.entityIds.isEmpty()) {
            ResourceLocation parsed = ResourceLocation.tryParse(this.entityIds.get(0));
            if (parsed != null) return parsed;
        }
        if (this.markerVariant.contains("barrier")) {
            return BASTION_ARCHON_ID;
        }
        return MANATITE_HYDRA_ID;
    }

    private List<ResourceLocation> resolveMobWaveIds(RandomSource random) {
        List<ResourceLocation> result = new ArrayList<>();
        int count = Math.max(1, this.spawnCount);
        if (!this.entityIds.isEmpty()) {
            for (int i = 0; i < count; i++) {
                String raw = this.entityIds.get(i % this.entityIds.size());
                ResourceLocation parsed = ResourceLocation.tryParse(raw);
                if (parsed != null) result.add(parsed);
            }
            return result;
        }

        boolean isBarrier = this.markerVariant.contains("barrier");
        ResourceLocation primary = isBarrier ? LIVING_AEGIS_ID : RIFT_STALKER_ID;
        ResourceLocation secondary = isBarrier ? SEAL_WEAVER_ID : WARP_SENTINEL_ID;

        for (int i = 0; i < count; i++) {
            if (i == 0) {
                result.add(random.nextFloat() < 0.65f ? primary : secondary);
            } else {
                result.add((i % 2 == 1) ? secondary : primary);
            }
        }
        return result;
    }

    @Nullable
    private Entity spawnMobById(ServerLevel sl, ResourceLocation entityId, BlockPos anchorPos, ServerPlayer triggerPlayer, boolean largeBoss) {
        Optional<EntityType<?>> typeOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(entityId);
        if (typeOpt.isEmpty()) {
            MushokuCraftCommon.LOGGER.warn("DungeonSpawnMarker at {} tried to spawn unregistered entity {}", this.worldPosition, entityId);
            return null;
        }
        EntityType<?> type = typeOpt.get();
        Entity entity = type.create(sl);
        if (entity == null) return null;

        BlockPos safePos = findSafeSpawnPos(sl, entity, anchorPos, sl.getRandom(), largeBoss);
        entity.moveTo(safePos.getX() + 0.5, safePos.getY(), safePos.getZ() + 0.5, sl.getRandom().nextFloat() * 360.0f, 0.0f);

        if (entity instanceof Mob mob) {
            mob.finalizeSpawn(sl, sl.getCurrentDifficultyAt(safePos), MobSpawnType.TRIGGERED, null);
            mob.setPersistenceRequired();
            mob.setTarget(triggerPlayer);
        }

        if (sl.addFreshEntity(entity)) {
            return entity;
        }
        return null;
    }

    private BlockPos findSafeSpawnPos(ServerLevel sl, Entity entity, BlockPos anchor, RandomSource random, boolean largeBoss) {
        int heightNeeded = largeBoss ? 4 : 3;
        int minRadius = largeBoss ? 0 : 1;
        int maxRadius = largeBoss ? 2 : 3;
        int[] dyOrder = new int[]{0, 1, -1};
        BlockPos fallback = null;

        for (int attempt = 0; attempt < 24; attempt++) {
            int dx = attempt == 0 && largeBoss ? 0 : random.nextInt(maxRadius * 2 + 1) - maxRadius;
            int dz = attempt == 0 && largeBoss ? 0 : random.nextInt(maxRadius * 2 + 1) - maxRadius;
            if (Math.abs(dx) < minRadius && Math.abs(dz) < minRadius) continue;

            for (int dy : dyOrder) {
                BlockPos candidate = anchor.offset(dx, dy, dz);
                if (isClearColumn(sl, candidate, heightNeeded) && hasSpawnClearPath(sl, anchor, candidate)) {
                    if (fallback == null) {
                        fallback = candidate;
                    }
                    entity.setPos(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5);
                    if (sl.noCollision(entity)) {
                        return candidate;
                    }
                }
            }
        }

        // Deterministic full-grid fallback prioritizing nearest collision-free spots
        int maxDistSq = maxRadius * maxRadius * 2;
        for (int distSq = 0; distSq <= maxDistSq; distSq++) {
            for (int dx = -maxRadius; dx <= maxRadius; dx++) {
                for (int dz = -maxRadius; dz <= maxRadius; dz++) {
                    if (dx * dx + dz * dz != distSq) continue;
                    if (Math.abs(dx) < minRadius && Math.abs(dz) < minRadius) continue;
                    for (int dy : dyOrder) {
                        BlockPos candidate = anchor.offset(dx, dy, dz);
                        if (isClearColumn(sl, candidate, heightNeeded) && hasSpawnClearPath(sl, anchor, candidate)) {
                            if (fallback == null) {
                                fallback = candidate;
                            }
                            entity.setPos(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5);
                            if (sl.noCollision(entity)) {
                                return candidate;
                            }
                        }
                    }
                }
            }
        }

        return fallback != null ? fallback : anchor;
    }

    private boolean hasSpawnClearPath(ServerLevel sl, BlockPos anchor, BlockPos candidate) {
        if (anchor.equals(candidate)) {
            return true;
        }
        Vec3 from = Vec3.atCenterOf(anchor).add(0.0, 0.8, 0.0);
        Vec3 to = Vec3.atCenterOf(candidate).add(0.0, 0.8, 0.0);
        HitResult hit = sl.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS;
    }

    private boolean isClearColumn(ServerLevel sl, BlockPos base, int height) {
        BlockPos below = base.below();
        if (sl.getBlockState(below).getCollisionShape(sl, below).isEmpty()) {
            return false;
        }
        for (int y = 0; y < height; y++) {
            BlockPos check = base.above(y);
            BlockState st = sl.getBlockState(check);
            if (!st.getCollisionShape(sl, check).isEmpty() || !st.getFluidState().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void spawnBurstFx(ServerLevel sl, boolean boss) {
        double cx = this.worldPosition.getX() + 0.5;
        double cy = this.worldPosition.getY() + 0.8;
        double cz = this.worldPosition.getZ() + 0.5;
        boolean barrier = this.markerVariant.contains("barrier");

        if (boss) {
            sl.playSound(null, this.worldPosition, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.9f, barrier ? 0.85f : 1.15f);
            sl.playSound(null, this.worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.2f, 0.7f);
            sl.sendParticles(barrier ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.REVERSE_PORTAL, cx, cy, cz, 55, 1.2, 1.0, 1.2, 0.12);
            sl.sendParticles(ParticleTypes.END_ROD, cx, cy + 0.5, cz, 25, 0.8, 0.8, 0.8, 0.08);
        } else {
            sl.playSound(null, this.worldPosition, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.9f, barrier ? 0.8f : 1.2f);
            sl.sendParticles(barrier ? ParticleTypes.WAX_ON : ParticleTypes.PORTAL, cx, cy, cz, 30, 0.8, 0.6, 0.8, 0.15);
            sl.sendParticles(ParticleTypes.ENCHANT, cx, cy, cz, 20, 0.6, 0.5, 0.6, 0.1);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("MarkerVariant", this.markerVariant);
        tag.putString("EncounterId", this.encounterId);
        tag.putInt("SpawnCount", this.spawnCount);
        tag.putDouble("TriggerRadius", this.triggerRadius);
        tag.putBoolean("IsBoss", this.isBoss);
        tag.putBoolean("BossDefeated", this.bossDefeated);
        if (this.bossSpawnPos != null) {
            tag.putInt("BossX", this.bossSpawnPos.getX());
            tag.putInt("BossY", this.bossSpawnPos.getY());
            tag.putInt("BossZ", this.bossSpawnPos.getZ());
        }
        if (this.activeBossUUID != null) {
            tag.putUUID("ActiveBossUUID", this.activeBossUUID);
        }

        ListTag eList = new ListTag();
        for (String id : this.entityIds) {
            eList.add(StringTag.valueOf(id));
        }
        tag.put("EntityIds", eList);

        ListTag pList = new ListTag();
        for (UUID uuid : this.triggeredPlayers) {
            pList.add(StringTag.valueOf(uuid.toString()));
        }
        tag.put("TriggeredPlayers", pList);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("MarkerVariant")) {
            this.markerVariant = tag.getString("MarkerVariant");
        }
        if (tag.contains("EncounterId")) {
            this.encounterId = tag.getString("EncounterId");
        }
        if (tag.contains("SpawnCount")) {
            this.spawnCount = Math.max(1, tag.getInt("SpawnCount"));
        }
        if (tag.contains("TriggerRadius")) {
            this.triggerRadius = tag.getDouble("TriggerRadius");
        }
        this.isBoss = tag.getBoolean("IsBoss");
        this.bossDefeated = tag.getBoolean("BossDefeated");
        if (tag.contains("BossX") && tag.contains("BossY") && tag.contains("BossZ")) {
            this.bossSpawnPos = new BlockPos(tag.getInt("BossX"), tag.getInt("BossY"), tag.getInt("BossZ"));
        } else {
            this.bossSpawnPos = null;
        }
        if (tag.hasUUID("ActiveBossUUID")) {
            this.activeBossUUID = tag.getUUID("ActiveBossUUID");
        } else {
            this.activeBossUUID = null;
        }

        this.entityIds.clear();
        if (tag.contains("EntityIds", Tag.TAG_LIST)) {
            ListTag eList = tag.getList("EntityIds", Tag.TAG_STRING);
            for (int i = 0; i < eList.size(); i++) {
                this.entityIds.add(eList.getString(i));
            }
        }

        this.triggeredPlayers.clear();
        if (tag.contains("TriggeredPlayers", Tag.TAG_LIST)) {
            ListTag pList = tag.getList("TriggeredPlayers", Tag.TAG_STRING);
            for (int i = 0; i < pList.size(); i++) {
                try {
                    this.triggeredPlayers.add(UUID.fromString(pList.getString(i)));
                } catch (IllegalArgumentException ignored) {}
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
