package com.crescent.client.armorhud;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Small persistent configuration for Crescent Freelook. */
public final class CrescentFreelookConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("crescent-freelook.properties");
    private static boolean toggleMode;
    private static int defaultPerspective;
    private static float maxHeadYaw = 360.0f;

    private CrescentFreelookConfig() {}

    public static synchronized void load() {
        if (!Files.isRegularFile(FILE)) return;
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            toggleMode = Boolean.parseBoolean(properties.getProperty("toggleMode", "false"));
            defaultPerspective = parseInt(properties.getProperty("defaultPerspective"), 0);
            float limit = parseFloat(properties.getProperty("maxHeadYaw"), 360.0f);
            maxHeadYaw = limit == 90.0f || limit == 180.0f ? limit : 360.0f;
        } catch (IOException | RuntimeException ignored) {
            toggleMode = false;
            defaultPerspective = 0;
            maxHeadYaw = 360.0f;
        }
    }

    public static synchronized void save() {
        Properties properties = new Properties();
        properties.setProperty("toggleMode", Boolean.toString(toggleMode));
        properties.setProperty("defaultPerspective", Integer.toString(defaultPerspective));
        properties.setProperty("maxHeadYaw", Float.toString(maxHeadYaw));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "Crescent Freelook settings");
            }
        } catch (IOException ignored) {
            // Keep the current session usable if storage is temporarily unavailable.
        }
    }

    public static synchronized boolean isToggleMode() {
        return toggleMode;
    }

    public static synchronized void setToggleMode(boolean value) {
        toggleMode = value;
        save();
    }

    public static synchronized CameraType getDefaultPerspective() {
        return switch (defaultPerspective) {
            case 1 -> CameraType.THIRD_PERSON_FRONT;
            case 2 -> CameraType.THIRD_PERSON_BACK;
            default -> CameraType.FIRST_PERSON;
        };
    }

    public static synchronized void cycleDefaultPerspective() {
        defaultPerspective = (defaultPerspective + 1) % 3;
        save();
    }

    public static synchronized float getMaxHeadYaw() {
        return maxHeadYaw;
    }

    public static synchronized void cycleMaxHeadYaw() {
        maxHeadYaw = maxHeadYaw == 90.0f ? 180.0f : maxHeadYaw == 180.0f ? 360.0f : 90.0f;
        save();
    }

    private static int parseInt(String value, int fallback) {
        try {
            int parsed = Integer.parseInt(value);
            return parsed >= 0 && parsed <= 2 ? parsed : fallback;
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static float parseFloat(String value, float fallback) {
        try {
            return Float.parseFloat(value);
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }
}
