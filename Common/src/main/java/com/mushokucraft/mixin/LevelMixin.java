package com.mushokucraft.mixin;

import com.mushokucraft.magic.LocalizedRainTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin {

    @Inject(method = "isRainingAt", at = @At("RETURN"), cancellable = true)
    private void mushokucraft$checkLocalizedStormRain(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && LocalizedRainTracker.isRainingAt((Level) (Object) this, pos)) {
            cir.setReturnValue(true);
        }
    }
}
