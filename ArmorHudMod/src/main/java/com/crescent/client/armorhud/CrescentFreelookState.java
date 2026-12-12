package com.crescent.client.armorhud;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Keeps the player's body rotation independent from the camera while freelook is active.
 * Mouse deltas use the same 0.15 scale as Minecraft's entity look rotation.
 */
public final class CrescentFreelookState {
    private static boolean active;
    private static float cameraYaw;
    private static float cameraPitch;
    private static float anchorYaw;
    private static CameraType previousPerspective;
    private static CameraType activePerspective;

    private CrescentFreelookState() {}

    public static void start(Minecraft client, LocalPlayer player, CameraType perspective) {
        if (client == null || player == null || perspective == null) return;
        if (!active) {
            cameraYaw = player.getYRot();
            cameraPitch = player.getXRot();
            anchorYaw = cameraYaw;
            previousPerspective = client.options.getCameraType();
            active = true;
        }
        setPerspective(client, perspective);
    }

    public static void setPerspective(Minecraft client, CameraType perspective) {
        if (!active || client == null || perspective == null) return;
        activePerspective = perspective;
        client.options.setCameraType(perspective);
    }

    public static void stop(Minecraft client) {
        if (!active) return;
        active = false;
        activePerspective = null;
        if (client != null && previousPerspective != null) {
            client.options.setCameraType(previousPerspective);
        }
        previousPerspective = null;
    }

    public static boolean isActive() {
        return active;
    }

    public static CameraType getActivePerspective() {
        return activePerspective;
    }

    public static void addMouseDelta(double yawDelta, double pitchDelta) {
        if (!active) return;

        float yawStep = (float) yawDelta * 0.15f;
        float pitchStep = (float) pitchDelta * 0.15f;
        float limit = CrescentFreelookConfig.getMaxHeadYaw();

        if (limit >= 360.0f) {
            cameraYaw += yawStep;
        } else {
            cameraYaw = clamp(cameraYaw + yawStep, anchorYaw - limit, anchorYaw + limit);
        }
        cameraPitch = clamp(cameraPitch + pitchStep, -90.0f, 90.0f);
    }

    public static void applyCameraRotation(Camera camera) {
        if (active && camera != null) {
            camera.setRotation(cameraYaw, cameraPitch);
        }
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
