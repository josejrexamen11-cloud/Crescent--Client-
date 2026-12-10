package com.crescent.client.armorhud;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.HashMap;
import java.util.Map;

/**
 * Density-based visual culling for crowded entity groups.
 *
 * Counts every rendered entity type, not just TNT minecarts or non-living
 * entities. When a type is heavily populated, distant instances can be
 * skipped by the renderer. Nearby entities and the local player are retained.
 * This never removes entities or changes their physics or game logic.
 */
public final class CrescentTntMinecartCulling {
    private static final int CULL_THRESHOLD_PER_TYPE = 12;
    private static final double MIN_CULL_DISTANCE_SQUARED = 1024.0; // 32 blocks
    private static final Map<EntityType<?>, Integer> entityCounts = new HashMap<>();
    private static int tickCounter;

    private CrescentTntMinecartCulling() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (++tickCounter < 10) return;
            tickCounter = 0;
            entityCounts.clear();

            if (client.level == null) return;

            for (Entity entity : client.level.entitiesForRendering()) {
                entityCounts.merge(entity.getType(), 1, Integer::sum);
            }
        });
    }

    public static boolean shouldCull(Entity entity) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || entity == client.player) return false;

        boolean crowdedType =
                entityCounts.getOrDefault(entity.getType(), 0) >= CULL_THRESHOLD_PER_TYPE;
        boolean farFromPlayer =
                entity.distanceToSqr(client.player) > MIN_CULL_DISTANCE_SQUARED;

        return crowdedType && farFromPlayer;
    }
}
