package com.mushokucraft.mixin;

import com.mushokucraft.combat.NorthGodHandler;
import com.mushokucraft.config.MushokuConfig;
import com.mushokucraft.dungeon.DungeonProtectionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents Chorus Fruit and similar randomTeleport effects from blinking players
 * into or through sealed dungeon walls from adjacent Overworld caves,
 * and applies North God Touki fall-damage absorption.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private float mushokucraft$applyNorthGodFallAbsorption(float amount, DamageSource source) {
        return NorthGodHandler.modifyFallDamage((LivingEntity) (Object) this, source, amount);
    }

    @Inject(method = "randomTeleport", at = @At("HEAD"), cancellable = true)
    private void mushokucraft$blockDungeonRandomTeleport(double x, double y, double z, boolean broadcastTeleport,
                                                         CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof Player player)) {
            return;
        }
        if (player.level().isClientSide() || player.isCreative() || !MushokuConfig.DUNGEON_PROTECT_STRUCTURES.get()) {
            return;
        }

        BlockPos destPos = BlockPos.containing(x, y, z);
        if (DungeonProtectionHandler.isProtectedDungeonPos(player.level(), player.blockPosition())
                || DungeonProtectionHandler.isProtectedDungeonPos(player.level(), destPos)) {
            player.displayClientMessage(Component.translatable("message.mushokucraft.dungeon_item_suppressed"), true);
            cir.setReturnValue(false);
        }
    }
}
