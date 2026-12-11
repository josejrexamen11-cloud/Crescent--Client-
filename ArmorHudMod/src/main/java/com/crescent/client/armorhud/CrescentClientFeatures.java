package com.crescent.client.armorhud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

/** Live in-game Crescent modules for Minecraft 1.21.11. */
public final class CrescentClientFeatures implements ClientModInitializer {
    private static final int GOLD = 0xFFFFD54A;
    private static KeyMapping freelookKey;

    @Override
    public void onInitializeClient() {
        CrescentTntMinecartCulling.register();
        new CrescentDynamicFps().onInitializeClient();
        freelookKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.crescent.freelook",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client ->
                CrescentFreelookState.updateKeyState(
                        client.player != null && freelookKey.isDown(),
                        client.player
                )
        );

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("crescent_armor_hud", "live_stats"),
                (graphics, tickCounter) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player == null || mc.options.hideGui) return;

                    // This reads the latency for the local player from the active
                    // multiplayer connection, not a separate server status probe.
                    if (mc.getConnection() != null) {
                        var playerInfo = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                        if (playerInfo != null) {
                            String ping = "PING " + playerInfo.getLatency() + " ms";
                            int x = mc.getWindow().getGuiScaledWidth() - mc.font.width(ping) - 10;
                            graphics.drawString(mc.font, ping, x, 10, GOLD, true);
                        }
                    }

                    if (CrescentFreelookState.isActive()) {
                        graphics.drawString(mc.font, "FREELOOK", 10,
                                mc.getWindow().getGuiScaledHeight() - 18, GOLD, true);
                    }
                }
        );
    }
}
