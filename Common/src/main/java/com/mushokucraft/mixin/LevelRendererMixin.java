package com.mushokucraft.mixin;

import com.mushokucraft.client.render.CauldronWorldRenderer;
import com.mushokucraft.client.render.CumulonimbusRainRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private RenderBuffers renderBuffers;
    @Shadow private int ticks;
    @Shadow private int rainSoundTime;
    @Shadow @Final private float[] rainSizeX;
    @Shadow @Final private float[] rainSizeZ;
    @Shadow @Final private static ResourceLocation RAIN_LOCATION;

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endLastBatch()V", ordinal = 0))
    private void mushokucraft$renderCauldronIngredients(
            DeltaTracker deltaTracker, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer,
            LightTexture lightTexture, Matrix4f frustumMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
        CauldronWorldRenderer.render(
                this.minecraft, deltaTracker, camera, frustumMatrix, this.renderBuffers.bufferSource());
        com.mushokucraft.client.render.CastIncantationWorldRenderer.render(
                this.minecraft, deltaTracker, camera, this.renderBuffers.bufferSource());
    }

    @Inject(method = "renderSnowAndRain", at = @At("RETURN"))
    private void mushokucraft$renderCumulonimbusRain(
            LightTexture lightTexture, float partialTick, double camX, double camY, double camZ, CallbackInfo ci) {
        CumulonimbusRainRenderer.renderRain(
                this.minecraft, this.ticks, this.rainSizeX, this.rainSizeZ, RAIN_LOCATION,
                lightTexture, partialTick, camX, camY, camZ);
    }

    @Inject(method = "tickRain", at = @At("RETURN"))
    private void mushokucraft$tickCumulonimbusRain(Camera camera, CallbackInfo ci) {
        this.rainSoundTime = CumulonimbusRainRenderer.tickRain(
                this.minecraft, this.ticks, this.rainSoundTime, camera);
    }
}
