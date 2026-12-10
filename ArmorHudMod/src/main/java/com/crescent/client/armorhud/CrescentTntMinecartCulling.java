package com.crescent.client.armorhud;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

/**
 * Density-based visual culling for crowded non-living entities.
 *
 * If a particular non-living entity type becomes very numerous, extra
 * rendering work for that type is skipped. Entities are never removed and
 * their physics, collisions, and server-side behavior are untouched.
 */
public final class CrescentTntMinecartCulling {
    private static final int CULL_THRESHOLD_PER_TYPE = 12;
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
                // Never hide players, mobs, or other living entities.
                if (entity instanceof LivingEntity) continue;
                EntityType<?> type = entity.getType();
                entityCounts.merge(type, 1, Integer::sum);
            }
        });
    }

    public static boolean shouldCull(Entity entity) {
        if (entity instanceof LivingEntity) return false;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return false;

        // Keep nearby dropped items and vehicles visible; only trim distant clutter.
        boolean crowdedType = entityCounts.getOrDefault(entity.getType(), 0) >= CULL_THRESHOLD_PER_TYPE;
        boolean farFromPlayer = entity.distanceToSqr(client.player) > 256.0;
        return crowdedType && farFromPlayer;
    }
}
