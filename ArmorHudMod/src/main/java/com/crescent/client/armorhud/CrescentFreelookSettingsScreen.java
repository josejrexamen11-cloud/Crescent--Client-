package com.crescent.client.armorhud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Lightweight in-game settings screen for Freelook. */
public final class CrescentFreelookSettingsScreen extends Screen {
    private final Screen parent;

    public CrescentFreelookSettingsScreen(Screen parent) {
        super(Component.literal("Crescent Freelook"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 105;
        int top = this.height / 2 - 48;

        addRenderableWidget(Button.builder(modeLabel(), button -> {
            CrescentFreelookConfig.setToggleMode(!CrescentFreelookConfig.isToggleMode());
            button.setMessage(modeLabel());
        }).bounds(left, top, 210, 20).build());

        addRenderableWidget(Button.builder(perspectiveLabel(), button -> {
            CrescentFreelookConfig.cycleDefaultPerspective();
            button.setMessage(perspectiveLabel());
        }).bounds(left, top + 27, 210, 20).build());

        addRenderableWidget(Button.builder(limitLabel(), button -> {
            CrescentFreelookConfig.cycleMaxHeadYaw();
            button.setMessage(limitLabel());
        }).bounds(left, top + 54, 210, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(left, top + 88, 210, 20).build());
    }

    private static Component modeLabel() {
        return Component.literal("Activation: " + (CrescentFreelookConfig.isToggleMode() ? "Toggle" : "Hold"));
    }

    private static Component perspectiveLabel() {
        String value = switch (CrescentFreelookConfig.getDefaultPerspective()) {
            case net.minecraft.client.CameraType.THIRD_PERSON_FRONT -> "Third Person Front";
            case net.minecraft.client.CameraType.THIRD_PERSON_BACK -> "Third Person Back";
            default -> "First Person";
        };
        return Component.literal("Default View: " + value);
    }

    private static Component limitLabel() {
        float limit = CrescentFreelookConfig.getMaxHeadYaw();
        return Component.literal("Head Rotation Limit: " + (limit >= 360.0f ? "360° (Full)" : ((int) limit) + "°"));
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 78, 0xFFFFFFFF);
    }
}
