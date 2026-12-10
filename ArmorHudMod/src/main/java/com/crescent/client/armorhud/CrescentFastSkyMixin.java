package com.crescent.client.armorhud;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fast Sky: skip the expensive sky pass (sky dome, stars and celestial bodies).
 * The normal world fog and terrain passes are left untouched.
 */
@Mixin(LevelRenderer.class)
public abstract class CrescentFastSkyMixin {
    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private void crescent$skipSkyPass(
            FrameGraphBuilder frameGraphBuilder,
            Camera camera,
            GpuBufferSlice fogBuffer,
            CallbackInfo ci
    ) {
        ci.cancel();
    }
}
