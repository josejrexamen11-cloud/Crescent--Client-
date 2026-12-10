package com.crescent.client.armorhud;

import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Captures player look input and applies the independent rotation to the rendered camera. */
@Mixin(Entity.class)
public abstract class CrescentCameraMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void crescent$captureFreelookInput(double yaw, double pitch, CallbackInfo ci) {
        if ((Object) this instanceof LocalPlayer && CrescentFreelookState.isActive()) {
            CrescentFreelookState.addMouseDelta(yaw, pitch);
            ci.cancel();
        }
    }

    @Mixin(Camera.class)
    public static class CameraRotationMixin {
        @Inject(method = "setup", at = @At("TAIL"))
        private void crescent$applyFreelookRotation(
                net.minecraft.world.level.BlockGetter level,
                Entity entity,
                boolean detached,
                boolean thirdPersonReverse,
                float partialTick,
                CallbackInfo ci
        ) {
            CrescentFreelookState.applyCameraRotation((Camera) (Object) this);
        }
    }
}
