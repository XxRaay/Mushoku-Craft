package com.mushokucraft.block.dungeon;

import com.mushokucraft.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class DungeonBarrierGateBlockEntity extends BlockEntity {
    @Nullable
    private BlockPos sealPos;

    public DungeonBarrierGateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DUNGEON_BARRIER_GATE_BE.get(), pos, state);
    }

    @Nullable
    public BlockPos getSealPos() {
        return sealPos;
    }

    public void setSealPos(@Nullable BlockPos sealPos) {
        this.sealPos = sealPos;
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (sealPos != null) {
            tag.putInt("SealX", sealPos.getX());
            tag.putInt("SealY", sealPos.getY());
            tag.putInt("SealZ", sealPos.getZ());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("SealX") && tag.contains("SealY") && tag.contains("SealZ")) {
            this.sealPos = new BlockPos(tag.getInt("SealX"), tag.getInt("SealY"), tag.getInt("SealZ"));
        } else {
            this.sealPos = null;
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
