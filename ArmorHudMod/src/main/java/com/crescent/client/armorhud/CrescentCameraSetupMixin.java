package com.crescent.client.armorhud;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the freelook angles after Minecraft finishes its normal camera setup. */
@Mixin(Camera.class)
public abstract class CrescentCameraSetupMixin {
    @Inject(method = "setup", at = @At("TAIL"))
    private void crescent$applyFreelookRotation(
            BlockGetter level,
            Entity entity,
            boolean detached,
            boolean thirdPersonReverse,
            float partialTick,
            CallbackInfo ci
    ) {
        CrescentFreelookState.applyCameraRotation((Camera) (Object) this);
    }
}
