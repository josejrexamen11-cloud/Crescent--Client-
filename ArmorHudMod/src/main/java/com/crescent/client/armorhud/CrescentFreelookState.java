package com.crescent.client.armorhud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Independent camera rotation while the physical freelook key is held.
 * Player rotation is left untouched so movement direction remains unchanged.
 */
public final class CrescentFreelookState {
    private static boolean active;
    private static float cameraYaw;
    private static float cameraPitch;

    private CrescentFreelookState() {}

    public static void updateKeyState(boolean pressed, LocalPlayer player) {
        if (pressed && !active && player != null) {
            cameraYaw = player.getYRot();
            cameraPitch = player.getXRot();
            active = true;
        } else if (!pressed) {
            active = false;
        }
    }

    public static boolean isActive() {
        return active;
    }

    public static void addMouseDelta(double yawDelta, double pitchDelta) {
        if (!active) return;
        cameraYaw += (float) yawDelta;
        cameraPitch = Math.max(-90.0f, Math.min(90.0f, cameraPitch + (float) pitchDelta));
    }

    public static void applyCameraRotation(net.minecraft.client.Camera camera) {
        if (active) {
            camera.setRotation(cameraYaw, cameraPitch);
        }
    }
}
