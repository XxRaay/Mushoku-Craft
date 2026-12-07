package com.mushokucraft.block.dungeon;

import com.mojang.serialization.MapCodec;
import com.mushokucraft.init.ModBlockEntities;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class DungeonSpawnMarkerBlock extends BaseEntityBlock {
    public static final MapCodec<DungeonSpawnMarkerBlock> CODEC = simpleCodec(DungeonSpawnMarkerBlock::new);
    private static final VoxelShape MARKER_SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 15.0D, 13.0D);

    public DungeonSpawnMarkerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext ecc && ecc.getEntity() instanceof Player player) {
            if (!player.isCreative() && level.getBlockEntity(pos) instanceof DungeonSpawnMarkerBlockEntity marker) {
                if (marker.hasTriggered(player.getUUID())) {
                    return Shapes.empty();
                }
            }
        }
        return MARKER_SHAPE;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (level.isClientSide()) {
            EnvExecutor.runInEnv(Env.CLIENT, () -> () ->
                    com.mushokucraft.client.render.block.DungeonMarkerClientHelper.spawnAmbientParticles(level, pos, random)
            );
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && player.isCreative()) {
            if (level.getBlockEntity(pos) instanceof DungeonSpawnMarkerBlockEntity marker) {
                player.displayClientMessage(Component.literal(String.format(
                        "§d[Marker] variant=%s, encounter=%s, count=%d, boss=%s, triggered=%d, activeBoss=%s",
                        marker.getMarkerVariant(),
                        marker.getEncounterId(),
                        marker.getSpawnCount(),
                        marker.isBoss(),
                        marker.getTriggeredPlayers().size(),
                        marker.getActiveBossUUID() != null ? marker.getActiveBossUUID().toString().substring(0, 8) : "none"
                )), true);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DungeonSpawnMarkerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (level.isClientSide()) return null;
        return createTickerHelper(blockEntityType, ModBlockEntities.DUNGEON_SPAWN_MARKER_BE.get(), DungeonSpawnMarkerBlockEntity::serverTick);
    }
}
