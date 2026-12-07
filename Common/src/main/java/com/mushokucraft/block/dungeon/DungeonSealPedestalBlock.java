package com.mushokucraft.block.dungeon;

import com.mojang.serialization.MapCodec;
import com.mushokucraft.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class DungeonSealPedestalBlock extends BaseEntityBlock {
    public static final MapCodec<DungeonSealPedestalBlock> CODEC = simpleCodec(DungeonSealPedestalBlock::new);
    public static final EnumProperty<DungeonVariant> VARIANT = EnumProperty.create("variant", DungeonVariant.class);
    public static final BooleanProperty ACTIVATED = BooleanProperty.create("activated");

    public DungeonSealPedestalBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(VARIANT, DungeonVariant.TELEPORT)
                .setValue(ACTIVATED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(VARIANT, ACTIVATED);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
            if (level.getBlockEntity(pos) instanceof DungeonSealPedestalBlockEntity pedestal) {
                pedestal.tryActivate(sl, sp);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextFloat() < 0.35f) {
            boolean active = state.getValue(ACTIVATED);
            boolean teleport = state.getValue(VARIANT) == DungeonVariant.TELEPORT;
            double px = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6;
            double py = pos.getY() + 1.1 + random.nextDouble() * 0.4;
            double pz = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6;
            level.addParticle(active ? ParticleTypes.END_ROD : (teleport ? ParticleTypes.PORTAL : ParticleTypes.SOUL_FIRE_FLAME),
                    px, py, pz, 0.0, 0.03, 0.0);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DungeonSealPedestalBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (level.isClientSide()) return null;
        return createTickerHelper(blockEntityType, ModBlockEntities.DUNGEON_SEAL_PEDESTAL_BE.get(), DungeonSealPedestalBlockEntity::serverTick);
    }
}
