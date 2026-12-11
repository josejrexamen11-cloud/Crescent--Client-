package com.crescent.client.armorhud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;

/**
 * Dynamic frame pacing for Crescent Client.
 * Keeps the user's configured FPS cap while playing and lowers the cap while
 * the game is unfocused or has received no keyboard/mouse input for a while.
 */
public final class CrescentDynamicFps implements ClientModInitializer {
    private static final long IDLE_TIMEOUT_MS = 60_000L;
    private static final int UNFOCUSED_FPS = 15;
    private static final int IDLE_FPS = 30;

    private long lastInputAt = System.currentTimeMillis();
    private double lastMouseX = Double.NaN;
    private double lastMouseY = Double.NaN;
    private boolean wasThrottled;
    private int savedUserLimit = -1;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (client == null || client.getWindow() == null) return;
        long window = client.getWindow().getWindow();
        if (window == 0L) return;

        long now = System.currentTimeMillis();
        boolean focused = client.getWindow().isActive();

        if (focused && hasInput(window)) {
            lastInputAt = now;
        }

        boolean idle = focused && now - lastInputAt >= IDLE_TIMEOUT_MS;
        boolean shouldThrottle = !focused || idle;

        if (!shouldThrottle) {
            if (wasThrottled && savedUserLimit >= 0) {
                client.options.framerateLimit().set(savedUserLimit);
            }
            wasThrottled = false;
            savedUserLimit = -1;
            return;
        }

        if (!wasThrottled) {
            savedUserLimit = client.options.framerateLimit().get();
            wasThrottled = true;
        }

        int target = focused ? IDLE_FPS : UNFOCUSED_FPS;
        if (client.options.framerateLimit().get() != target) {
            client.options.framerateLimit().set(target);
        }
    }

    private boolean hasInput(long window) {
        for (int key = GLFW.GLFW_KEY_SPACE; key <= GLFW.GLFW_KEY_LAST; key++) {
            if (GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS) return true;
        }
        for (int button = GLFW.GLFW_MOUSE_BUTTON_1; button <= GLFW.GLFW_MOUSE_BUTTON_LAST; button++) {
            if (GLFW.glfwGetMouseButton(window, button) == GLFW.GLFW_PRESS) return true;
        }

        double[] x = new double[1];
        double[] y = new double[1];
        GLFW.glfwGetCursorPos(window, x, y);
        boolean moved = !Double.isNaN(lastMouseX)
                && (Math.abs(x[0] - lastMouseX) > 1.0 || Math.abs(y[0] - lastMouseY) > 1.0);
        lastMouseX = x[0];
        lastMouseY = y[0];
        return moved;
    }
}
