package com.nekogan.teasofficial.client;

import com.nekogan.teasofficial.network.VajraNetwork;
import com.nekogan.teasofficial.settings.VajraClientSettings;
import com.nekogan.teasofficial.settings.VajraSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public class VajraSettingsScreen extends Screen {
    private static final double[] MINING_SPEED_STEPS = {1.0D, 2.5D, 5.5D, 10.0D, 20.0D, 50.0D};

    private final Screen parent;
    private Button miningSpeedButton;
    private Button rightClickActionsButton;
    private Button detailedTooltipsButton;

    public VajraSettingsScreen(Screen parent) {
        super(Component.translatable("screen.teasofficial.vajra_settings.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int buttonX = centerX - 110;
        int buttonY = this.height / 2 - 50;

        miningSpeedButton = Button.builder(miningSpeedLabel(), button ->
                        cycleMiningSpeed())
                .bounds(buttonX, buttonY, 220, 20)
                .build();
        rightClickActionsButton = Button.builder(rightClickActionsLabel(), button -> {
                    VajraClientSettings.apply(
                            VajraClientSettings.miningSpeedMultiplier(),
                            !VajraClientSettings.rightClickActions(),
                            VajraClientSettings.detailedTooltips()
                    );
                    VajraNetwork.sendUpdate();
                    updateButtonLabels();
                })
                .bounds(buttonX, buttonY + 28, 220, 20)
                .build();
        detailedTooltipsButton = Button.builder(detailedTooltipsLabel(), button -> {
                    VajraClientSettings.apply(
                            VajraClientSettings.miningSpeedMultiplier(),
                            VajraClientSettings.rightClickActions(),
                            !VajraClientSettings.detailedTooltips()
                    );
                    VajraNetwork.sendUpdate();
                    updateButtonLabels();
                })
                .bounds(buttonX, buttonY + 56, 220, 20)
                .build();

        this.addRenderableWidget(miningSpeedButton);
        this.addRenderableWidget(rightClickActionsButton);
        this.addRenderableWidget(detailedTooltipsButton);
        this.addRenderableWidget(Button.builder(
                        Component.translatable("screen.teasofficial.vajra_settings.reset"),
                        button -> {
                            VajraClientSettings.apply(
                                    VajraSettings.DEFAULT_MINING_SPEED_MULTIPLIER,
                                    VajraSettings.DEFAULT_RIGHT_CLICK_ACTIONS,
                                    VajraSettings.DEFAULT_DETAILED_TOOLTIPS
                            );
                            VajraNetwork.sendUpdate();
                            updateButtonLabels();
                        })
                .bounds(buttonX, buttonY + 96, 104, 20)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.done"),
                        button -> this.onClose())
                .bounds(buttonX + 116, buttonY + 96, 104, 20)
                .build());
    }

    private void cycleMiningSpeed() {
        double current = VajraClientSettings.miningSpeedMultiplier();
        int currentIndex = closestStepIndex(current);
        double next = MINING_SPEED_STEPS[(currentIndex + 1) % MINING_SPEED_STEPS.length];
        VajraClientSettings.apply(
                next,
                VajraClientSettings.rightClickActions(),
                VajraClientSettings.detailedTooltips()
        );
        VajraNetwork.sendUpdate();
        updateButtonLabels();
    }

    private int closestStepIndex(double current) {
        int bestIndex = 0;
        double bestDistance = Double.MAX_VALUE;
        for (int i = 0; i < MINING_SPEED_STEPS.length; i++) {
            double distance = Math.abs(current - MINING_SPEED_STEPS[i]);
            if (distance < bestDistance) {
                bestDistance = distance;
                bestIndex = i;
            }
        }
        return bestIndex;
    }

    private void updateButtonLabels() {
        miningSpeedButton.setMessage(miningSpeedLabel());
        rightClickActionsButton.setMessage(rightClickActionsLabel());
        detailedTooltipsButton.setMessage(detailedTooltipsLabel());
    }

    private Component miningSpeedLabel() {
        String multiplier = String.format(Locale.ROOT, "%.1f×", VajraClientSettings.miningSpeedMultiplier());
        return Component.translatable("screen.teasofficial.vajra_settings.mining_speed", multiplier);
    }

    private Component rightClickActionsLabel() {
        return Component.translatable(
                "screen.teasofficial.vajra_settings.right_click_actions",
                onOff(VajraClientSettings.rightClickActions())
        );
    }

    private Component detailedTooltipsLabel() {
        return Component.translatable(
                "screen.teasofficial.vajra_settings.detailed_tooltips",
                onOff(VajraClientSettings.detailedTooltips())
        );
    }

    private Component onOff(boolean value) {
        return Component.translatable(value
                ? "screen.teasofficial.vajra_settings.on"
                : "screen.teasofficial.vajra_settings.off");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 30, 0xFFFFFF);
        graphics.drawCenteredString(
                this.font,
                Component.translatable("screen.teasofficial.vajra_settings.hint"),
                this.width / 2,
                this.height / 2 + 72,
                0xA0A0A0
        );
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
