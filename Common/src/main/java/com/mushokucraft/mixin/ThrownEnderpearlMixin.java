package com.mushokucraft.mixin;

import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.dungeon.DungeonProtectionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents Ender Pearls thrown from outside or within the same chunk section
 * from hitting and teleporting players inside protected dungeon bounds.
 */
@Mixin(ThrownEnderpearl.class)
public abstract class ThrownEnderpearlMixin {

    @Inject(method = "onHit", at = @At("HEAD"), cancellable = true)
    private void mushokucraft$blockDungeonPearlHit(HitResult result, CallbackInfo ci) {
        ThrownEnderpearl self = (ThrownEnderpearl) (Object) this;
        if (self.level().isClientSide() || !MushokuConfig.DUNGEON_PROTECT_STRUCTURES.get()) {
            return;
        }
        if (self.getOwner() instanceof Player player && player.isCreative()) {
            return;
        }

        BlockPos pearlPos = self.blockPosition();
        BlockPos hitLocPos = BlockPos.containing(result.getLocation());
        boolean blocked = DungeonProtectionHandler.isProtectedDungeonPos(self.level(), pearlPos)
                || DungeonProtectionHandler.isProtectedDungeonPos(self.level(), hitLocPos);

        if (!blocked && result instanceof BlockHitResult bhr) {
            BlockPos blockPos = bhr.getBlockPos();
            BlockPos adjPos = blockPos.relative(bhr.getDirection());
            blocked = DungeonProtectionHandler.isProtectedDungeonPos(self.level(), blockPos)
                    || DungeonProtectionHandler.isProtectedDungeonPos(self.level(), adjPos);
        }

        if (blocked) {
            if (self.getOwner() instanceof Player player) {
                player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_item_suppressed"), true);
            }
            self.discard();
            ci.cancel();
        }
    }
}
