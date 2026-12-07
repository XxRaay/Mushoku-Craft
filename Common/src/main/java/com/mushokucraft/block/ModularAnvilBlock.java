package com.mushokucraft.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ModularAnvilBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<ModularAnvilBlock> CODEC = simpleCodec(ModularAnvilBlock::new);
    private static final VoxelShape X_AXIS_AABB = Shapes.or(
            Block.box(1.75, 0, 1.25, 14.25, 3.5, 14.75),
            Block.box(3.0, 3.5, 0.85, 13.0, 9.5, 15.15),
            Block.box(3.3, 9.5, 0.4, 12.7, 15.5, 15.6)
    );
    private static final VoxelShape Z_AXIS_AABB = Shapes.or(
            Block.box(1.25, 0, 1.75, 14.75, 3.5, 14.25),
            Block.box(0.85, 3.5, 3.0, 15.15, 9.5, 13.0),
            Block.box(0.4, 9.5, 3.3, 15.6, 15.5, 12.7)
    );

    public ModularAnvilBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction direction = state.getValue(FACING);
        return direction.getAxis() == Direction.Axis.X ? X_AXIS_AABB : Z_AXIS_AABB;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public net.minecraft.world.InteractionResult useWithoutItem(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.BlockHitResult hitResult) {
        if (!level.isClientSide) {
            player.openMenu(new net.minecraft.world.MenuProvider() {
                @Override
                public net.minecraft.network.chat.Component getDisplayName() {
                    return net.minecraft.network.chat.Component.translatable("gui.mushokucraft.modular_anvil.title");
                }

                @Override
                public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inventory, net.minecraft.world.entity.player.Player player) {
                    return new com.mushokucraft.crafting.ModularAnvilMenu(id, inventory, net.minecraft.world.inventory.ContainerLevelAccess.create(level, pos));
                }
            });
        }
        return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
    }
}
