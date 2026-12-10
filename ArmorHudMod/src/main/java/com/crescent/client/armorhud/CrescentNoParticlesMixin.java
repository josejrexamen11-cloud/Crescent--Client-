package com.crescent.client.armorhud;

import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Skips client-side particle rendering to reduce visual effects overhead. */
@Mixin(ParticleEngine.class)
public abstract class CrescentNoParticlesMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void crescent$disableParticleRendering(CallbackInfo ci) {
        ci.cancel();
    }
}
