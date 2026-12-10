package com.crescent.client.armorhud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class CrescentArmorHudClient implements ClientModInitializer {
    private static final int GOLD = 0xFFFFD54A;
    private static final int PANEL = 0xB8202020;
    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD,
        EquipmentSlot.CHEST,
        EquipmentSlot.LEGS,
        EquipmentSlot.FEET
    };

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("crescent_armor_hud", "armor"),
            CrescentArmorHudClient::render
        );
    }

    private static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker tickCounter) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) return;

        int x = 12;
        int y = 12;
        int slotSize = 34;
        int panelWidth = ARMOR_SLOTS.length * slotSize + 12;

        graphics.fill(x - 5, y - 5, x + panelWidth, y + 43, PANEL);
        graphics.fill(x - 5, y - 5, x + panelWidth, y - 3, GOLD);

        for (int i = 0; i < ARMOR_SLOTS.length; i++) {
            ItemStack stack = minecraft.player.getItemBySlot(ARMOR_SLOTS[i]);
            int slotX = x + i * slotSize;

            if (stack.isEmpty()) {
                graphics.fill(slotX + 7, y + 7, slotX + 25, y + 25, 0x553D3D3D);
                graphics.drawString(minecraft.font, "-", slotX + 14, y + 12, 0xFF888888, false);
                continue;
            }

            graphics.renderItem(stack, slotX + 8, y + 2);
            if (stack.isDamageableItem()) {
                int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
                int percent = Math.round(remaining * 100.0f / stack.getMaxDamage());
                int color = percent <= 20 ? 0xFFFF5555 : percent <= 50 ? 0xFFFFC04D : GOLD;
                graphics.drawString(minecraft.font, percent + "%", slotX + 5, y + 27, color, true);
            } else {
                graphics.drawString(minecraft.font, "OK", slotX + 10, y + 27, GOLD, true);
            }
        }
    }
}
