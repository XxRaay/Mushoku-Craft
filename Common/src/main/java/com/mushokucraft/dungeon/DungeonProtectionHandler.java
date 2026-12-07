package com.mushokucraft.dungeon;

import com.mushokucraft.block.MagicCircleBlock;
import com.mushokucraft.block.dungeon.DungeonBarrierGateBlock;
import com.mushokucraft.block.dungeon.DungeonFloorPortalBlock;
import com.mushokucraft.block.dungeon.DungeonSealPedestalBlock;
import com.mushokucraft.block.dungeon.DungeonSpawnMarkerBlock;
import com.mushokucraft.block.dungeon.DungeonSpawnMarkerBlockEntity;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.init.ModBlocks;
import com.mushokucraft.init.ModItems;
import com.mushokucraft.init.ModStructures;
import com.mushokucraft.worldgen.structure.BarrierLabyrinthPiece;
import dev.architectury.event.CompoundEventResult;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.BlockEvent;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.ExplosionEvent;
import dev.architectury.event.events.common.InteractionEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public class DungeonProtectionHandler {

    public static void register() {
        TickEvent.SERVER_POST.register(DungeonSavedData::flushPending);
        LifecycleEvent.SERVER_STOPPED.register(server -> DungeonSavedData.clearPending());

        BlockEvent.BREAK.register((level, pos, state, player, xp) -> {
            if (player != null && player.isCreative()) {
                return EventResult.pass();
            }
            if (!MushokuConfig.DUNGEON_PROTECT_STRUCTURES.get()) {
                return EventResult.pass();
            }
            if (isProtectedDungeonPos(level, pos)) {
                if (isBreakablePlayerUtility(state.getBlock())) {
                    return EventResult.pass();
                }
                if (player != null) {
                    player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_protected_break"), true);
                }
                return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });

        BlockEvent.PLACE.register((level, pos, state, placer) -> {
            if (placer instanceof Player player && player.isCreative()) {
                return EventResult.pass();
            }
            if (!MushokuConfig.DUNGEON_PROTECT_STRUCTURES.get()) {
                return EventResult.pass();
            }
            if (isProtectedDungeonPos(level, pos)) {
                Block block = state.getBlock();
                if (block instanceof MagicCircleBlock) {
                    if (placer instanceof Player player) {
                        player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_no_magic_circle"), true);
                    }
                    return EventResult.interruptFalse();
                }
                if (isNearMechanism(level, pos)) {
                    if (placer instanceof Player player) {
                        player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_protected_mechanism"), true);
                    }
                    return EventResult.interruptFalse();
                }
                if (MushokuConfig.DUNGEON_ALLOW_TORCH_PLACEMENT.get() && isAllowedPlaceableUtility(block)) {
                    return EventResult.pass();
                }
                if (placer instanceof Player player) {
                    player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_protected_place"), true);
                }
                return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });

        InteractionEvent.RIGHT_CLICK_ITEM.register((player, hand) -> {
            if (player == null || player.isCreative() || !MushokuConfig.DUNGEON_PROTECT_STRUCTURES.get()) {
                return CompoundEventResult.pass();
            }
            ItemStack stack = player.getItemInHand(hand);
            if (isSuppressedItem(stack.getItem()) && isProtectedDungeonPos(player.level(), player.blockPosition())) {
                if (!player.level().isClientSide()) {
                    player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_item_suppressed"), true);
                }
                return CompoundEventResult.interruptFalse(stack);
            }
            return CompoundEventResult.pass();
        });

        InteractionEvent.RIGHT_CLICK_BLOCK.register((player, hand, pos, face) -> {
            if (player == null || player.isCreative() || !MushokuConfig.DUNGEON_PROTECT_STRUCTURES.get()) {
                return EventResult.pass();
            }
            ItemStack stack = player.getItemInHand(hand);
            if (isSuppressedBlockItem(stack.getItem()) && (isProtectedDungeonPos(player.level(), pos) || isProtectedDungeonPos(player.level(), pos.relative(face)))) {
                if (!player.level().isClientSide()) {
                    player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_item_suppressed"), true);
                }
                return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });

        ExplosionEvent.DETONATE.register((level, explosion, affectedEntities) -> {
            if (!MushokuConfig.DUNGEON_PROTECT_STRUCTURES.get()) return;
            if (level instanceof ServerLevel sl) {
                explosion.getToBlow().removeIf(pos -> isProtectedDungeonPos(sl, pos));
            }
        });

        EntityEvent.LIVING_DEATH.register((entity, source) -> {
            if (!(entity.level() instanceof ServerLevel sl)) {
                return EventResult.pass();
            }
            if (entity.getTags().contains(DungeonSpawnMarkerBlockEntity.BOSS_MARKER_TAG)) {
                for (String tag : entity.getTags()) {
                    if (tag.startsWith(DungeonSpawnMarkerBlockEntity.BOSS_MARKER_POS_PREFIX)) {
                        try {
                            long packedPos = Long.parseLong(tag.substring(DungeonSpawnMarkerBlockEntity.BOSS_MARKER_POS_PREFIX.length()));
                            BlockPos markerPos = BlockPos.of(packedPos);
                            if (sl.hasChunk(markerPos.getX() >> 4, markerPos.getZ() >> 4)
                                    && sl.getBlockEntity(markerPos) instanceof DungeonSpawnMarkerBlockEntity marker) {
                                marker.markBossDefeated(entity.getUUID());
                            }
                        } catch (NumberFormatException ignored) {}
                        break;
                    }
                }
            }
            return EventResult.pass();
        });

        EntityEvent.ADD.register((entity, level) -> {
            if (!level.isClientSide() && entity instanceof ThrownEnderpearl pearl
                    && MushokuConfig.DUNGEON_PROTECT_STRUCTURES.get()) {
                if (pearl.getOwner() instanceof Player p && p.isCreative()) {
                    return EventResult.pass();
                }
                if (isProtectedDungeonPos(level, entity.blockPosition())) {
                    if (pearl.getOwner() instanceof Player p) {
                        p.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_item_suppressed"), true);
                    }
                    pearl.discard();
                    return EventResult.interruptFalse();
                }
            }
            return EventResult.pass();
        });

        EntityEvent.ENTER_SECTION.register((entity, secX, secY, secZ, prevX, prevY, prevZ) -> {
            if (!entity.level().isClientSide() && entity instanceof ThrownEnderpearl pearl
                    && MushokuConfig.DUNGEON_PROTECT_STRUCTURES.get()) {
                if (pearl.getOwner() instanceof Player p && p.isCreative()) {
                    return;
                }
                if (isProtectedDungeonPos(entity.level(), entity.blockPosition())) {
                    if (pearl.getOwner() instanceof Player p) {
                        p.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_item_suppressed"), true);
                    }
                    pearl.discard();
                }
            }
        });

        PlayerEvent.FILL_BUCKET.register((player, level, stack, target) -> {
            if (!level.isClientSide() && !player.isCreative() && MushokuConfig.DUNGEON_PROTECT_STRUCTURES.get()) {
                if (isProtectedDungeonPos(level, player.blockPosition())) {
                    player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_item_suppressed"), true);
                    return CompoundEventResult.interruptFalse(stack);
                }
                if (target instanceof net.minecraft.world.phys.BlockHitResult bhr) {
                    net.minecraft.core.BlockPos hitPos = bhr.getBlockPos();
                    net.minecraft.core.BlockPos adjPos = hitPos.relative(bhr.getDirection());
                    if (isProtectedDungeonPos(level, hitPos) || isProtectedDungeonPos(level, adjPos)) {
                        player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_item_suppressed"), true);
                        return CompoundEventResult.interruptFalse(stack);
                    }
                }
            }
            return CompoundEventResult.pass();
        });
    }

    public static boolean isProtectedDungeonPos(Level level, BlockPos pos) {
        if (level == null || pos == null) return false;
        if (level.dimension().equals(DungeonManager.TELEPORT_DIM_KEY)) {
            return true;
        }
        if (level instanceof ServerLevel sl) {
            if (DungeonSavedData.isPendingProtected(sl.dimension(), pos)) {
                return true;
            }
            if (DungeonSavedData.get(sl).isProtected(pos)) {
                return true;
            }
            try {
                if (sl.hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) {
                    StructureStart start = sl.structureManager().getStructureWithPieceAt(pos, ModStructures.PROTECTED_DUNGEONS_TAG);
                    if (start != null && start.isValid()) {
                        for (StructurePiece piece : start.getPieces()) {
                            if (piece.getBoundingBox().isInside(pos)) {
                                if (piece instanceof BarrierLabyrinthPiece barrierPiece) {
                                    if (barrierPiece.isProtectedAt(pos)) {
                                        return true;
                                    }
                                } else {
                                    return true;
                                }
                            }
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
        return false;
    }

    private static boolean isBreakablePlayerUtility(Block block) {
        return block == Blocks.TORCH
                || block == Blocks.WALL_TORCH
                || block == Blocks.SOUL_TORCH
                || block == Blocks.SOUL_WALL_TORCH
                || block == Blocks.LANTERN;
    }

    private static boolean isAllowedPlaceableUtility(Block block) {
        return block == Blocks.TORCH
                || block == Blocks.WALL_TORCH
                || block == Blocks.SOUL_TORCH
                || block == Blocks.SOUL_WALL_TORCH
                || block == Blocks.LANTERN;
    }

    private static boolean isSuppressedItem(Item item) {
        return item == Items.ENDER_PEARL
                || item == Items.CHORUS_FRUIT
                || item instanceof BucketItem
                || item instanceof SolidBucketItem
                || item instanceof BoatItem
                || item instanceof MinecartItem
                || item == Items.TNT_MINECART
                || item == Items.ARMOR_STAND
                || item == Items.END_CRYSTAL
                || item == Items.FLINT_AND_STEEL
                || item == Items.FIRE_CHARGE
                || item == Items.WIND_CHARGE
                || item == ModItems.INSCRIBED_MANUSCRIPT.get()
                || item == ModItems.MAGIC_CIRCLE.get();
    }

    private static boolean isSuppressedBlockItem(Item item) {
        return item == Items.ENDER_PEARL
                || item == Items.CHORUS_FRUIT
                || item instanceof BucketItem
                || item instanceof SolidBucketItem
                || item instanceof BoatItem
                || item instanceof MinecartItem
                || item == Items.TNT_MINECART
                || item == Items.ARMOR_STAND
                || item == Items.END_CRYSTAL
                || item == Items.FLINT_AND_STEEL
                || item == Items.FIRE_CHARGE
                || item == Items.WIND_CHARGE
                || item == ModItems.INSCRIBED_MANUSCRIPT.get()
                || item == ModItems.MAGIC_CIRCLE.get();
    }

    private static boolean isNearMechanism(Level level, BlockPos pos) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    Block b = level.getBlockState(pos.offset(dx, dy, dz)).getBlock();
                    if (b instanceof DungeonBarrierGateBlock
                            || b instanceof DungeonFloorPortalBlock
                            || b instanceof DungeonSealPedestalBlock
                            || b instanceof DungeonSpawnMarkerBlock
                            || b == ModBlocks.MAGIC_CIRCLE.get()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
