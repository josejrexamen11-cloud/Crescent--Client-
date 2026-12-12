package com.crescent.client.armorhud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

/** Live in-game Crescent modules for Minecraft 1.21.11. */
public final class CrescentClientFeatures implements ClientModInitializer {
    private static final int GOLD = 0xFFFFD54A;
    private static KeyMapping freelookKey;
    private static KeyMapping freelookFirstPersonKey;
    private static KeyMapping freelookSecondPersonKey;
    private static KeyMapping freelookThirdPersonKey;
    private static KeyMapping freelookMenuKey;

    @Override
    public void onInitializeClient() {
        CrescentFreelookConfig.load();
        CrescentTntMinecartCulling.register();
        new CrescentDynamicFps().onInitializeClient();

        freelookKey = registerKey("key.crescent.freelook", GLFW.GLFW_KEY_V);
        freelookFirstPersonKey = registerUnboundKey("key.crescent.freelook_first_person");
        freelookSecondPersonKey = registerUnboundKey("key.crescent.freelook_second_person");
        freelookThirdPersonKey = registerUnboundKey("key.crescent.freelook_third_person");
        freelookMenuKey = registerKey("key.crescent.freelook_menu", GLFW.GLFW_KEY_F6);

        ClientTickEvents.END_CLIENT_TICK.register(CrescentClientFeatures::tickFreelook);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                CrescentFreelookState.stop(client)
        );

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("crescent_armor_hud", "live_stats"),
                (graphics, tickCounter) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player == null || mc.options.hideGui) return;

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

    private static KeyMapping registerKey(String translationKey, int keyCode) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                translationKey, InputConstants.Type.KEYSYM, keyCode, KeyMapping.Category.MISC
        ));
    }

    private static KeyMapping registerUnboundKey(String translationKey) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                translationKey, InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC
        ));
    }

    private static void tickFreelook(Minecraft client) {
        if (freelookMenuKey.consumeClick() && client.player != null) {
            client.setScreen(new CrescentFreelookSettingsScreen(client.screen));
        }

        if (client.player == null) {
            CrescentFreelookState.stop(client);
            return;
        }

        if (!CrescentFreelookConfig.isToggleMode()) {
            if (client.screen != null) {
                CrescentFreelookState.stop(client);
                return;
            }

            CameraType requested = getHeldPerspective();
            if (requested == null) {
                CrescentFreelookState.stop(client);
            } else if (!CrescentFreelookState.isActive()) {
                CrescentFreelookState.start(client, client.player, requested);
            } else if (requested != CrescentFreelookState.getActivePerspective()) {
                CrescentFreelookState.setPerspective(client, requested);
            }
            return;
        }

        CameraType requested = consumePressedPerspective();
        if (requested == null) return;

        if (CrescentFreelookState.isActive()
                && requested == CrescentFreelookState.getActivePerspective()) {
            CrescentFreelookState.stop(client);
        } else if (!CrescentFreelookState.isActive()) {
            CrescentFreelookState.start(client, client.player, requested);
        } else {
            CrescentFreelookState.setPerspective(client, requested);
        }
    }

    private static CameraType getHeldPerspective() {
        if (freelookFirstPersonKey.isDown()) return CameraType.FIRST_PERSON;
        if (freelookSecondPersonKey.isDown()) return CameraType.THIRD_PERSON_FRONT;
        if (freelookThirdPersonKey.isDown()) return CameraType.THIRD_PERSON_BACK;
        return freelookKey.isDown() ? CrescentFreelookConfig.getDefaultPerspective() : null;
    }

    private static CameraType consumePressedPerspective() {
        if (freelookFirstPersonKey.consumeClick()) return CameraType.FIRST_PERSON;
        if (freelookSecondPersonKey.consumeClick()) return CameraType.THIRD_PERSON_FRONT;
        if (freelookThirdPersonKey.consumeClick()) return CameraType.THIRD_PERSON_BACK;
        return freelookKey.consumeClick() ? CrescentFreelookConfig.getDefaultPerspective() : null;
    }
}
