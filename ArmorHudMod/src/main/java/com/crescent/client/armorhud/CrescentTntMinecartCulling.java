package com.crescent.client.armorhud;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/**
 * Density-based visual culling for TNT minecarts.
 * This only skips rendering; it does not remove entities or change gameplay.
 */
public final class CrescentTntMinecartCulling {
    private static final int CULL_THRESHOLD = 8;
    private static int nearbyTntMinecarts;
    private static int tickCounter;

    private CrescentTntMinecartCulling() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (++tickCounter < 10) return;
            tickCounter = 0;
            nearbyTntMinecarts = countTntMinecarts(client);
        });
    }

    private static int countTntMinecarts(Minecraft client) {
        if (client.level == null) return 0;
        int count = 0;
        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity.getType() == EntityType.TNT_MINECART && ++count >= CULL_THRESHOLD) {
                return count;
            }
        }
        return count;
    }

    public static boolean shouldCull(Entity entity) {
        return nearbyTntMinecarts >= CULL_THRESHOLD
                && entity.getType() == EntityType.TNT_MINECART;
    }
}
