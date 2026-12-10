package com.crescent.client.armorhud;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Captures mouse look input without changing the player's body rotation. */
@Mixin(Entity.class)
public abstract class CrescentCameraMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void crescent$captureFreelookInput(double yaw, double pitch, CallbackInfo ci) {
        if ((Object) this instanceof LocalPlayer && CrescentFreelookState.isActive()) {
            CrescentFreelookState.addMouseDelta(yaw, pitch);
            ci.cancel();
        }
    }
}
