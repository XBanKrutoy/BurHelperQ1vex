package ru.burhelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class BurHelperScreen extends Screen {
    private static final int PANEL_WIDTH = 340;
    private static final int PANEL_HEIGHT = 238;
    private int panelLeft;
    private int panelTop;

    public BurHelperScreen() {
        super(Component.translatable("burhelper.title"));
    }

    @Override
    protected void init() {
        panelLeft = (width - PANEL_WIDTH) / 2;
        panelTop = (height - PANEL_HEIGHT) / 2;
        int buttonX = panelLeft + 22;
        int buttonWidth = PANEL_WIDTH - 44;

        addRenderableWidget(Button.builder(statusText(), button -> {
            BurHelperConfig.enabled = !BurHelperConfig.enabled;
            BurHelperConfig.save();
            button.setMessage(statusText());
        }).bounds(buttonX, panelTop + 54, buttonWidth, 22).build());

        addRenderableWidget(new AbstractSliderButton(
                buttonX, panelTop + 91, buttonWidth, 22,
                opacityText(), BurHelperConfig.transparency / 100.0
        ) {
            @Override
            protected void updateMessage() {
                setMessage(opacityText());
            }

            @Override
            protected void applyValue() {
                BurHelperConfig.transparency = (int) Math.round(value * 100.0);
                BurHelperConfig.save();
                updateMessage();
            }
        });

        addRenderableWidget(Button.builder(colorText(), button -> {
            BurHelperConfig.nextColor();
            button.setMessage(colorText());
        }).bounds(buttonX, panelTop + 128, buttonWidth, 22).build());

        addRenderableWidget(Button.builder(fillText(), button -> {
            BurHelperConfig.fillEnabled = !BurHelperConfig.fillEnabled;
            BurHelperConfig.save();
            button.setMessage(fillText());
        }).bounds(buttonX, panelTop + 165, buttonWidth, 22).build());

        addRenderableWidget(Button.builder(Component.translatable("burhelper.done"), button -> onClose())
                .bounds(buttonX, panelTop + 202, buttonWidth, 22).build());
    }

    private static Component statusText() {
        return Component.translatable(BurHelperConfig.enabled ? "burhelper.status.on" : "burhelper.status.off");
    }

    private static Component opacityText() {
        return Component.translatable("burhelper.opacity", BurHelperConfig.transparency);
    }

    private static Component colorText() {
        return Component.translatable("burhelper.color", BurHelperConfig.colorName());
    }

    private static Component fillText() {
        return Component.translatable(BurHelperConfig.fillEnabled ? "burhelper.fill.on" : "burhelper.fill.off");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);

        int right = panelLeft + PANEL_WIDTH;
        int bottom = panelTop + PANEL_HEIGHT;
        graphics.fill(panelLeft - 1, panelTop - 1, right + 1, bottom + 1, 0xFF080A12);
        graphics.fill(panelLeft, panelTop, right, bottom, 0xF0181A25);
        graphics.fill(panelLeft, panelTop, right, panelTop + 3, 0xFF9B6BFF);
        graphics.fill(panelLeft + 1, panelTop + 3, right - 1, panelTop + 4, 0xFF343044);

        graphics.drawCenteredString(font, Component.translatable("burhelper.title"), width / 2,
                panelTop + 15, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("burhelper.subtitle"), width / 2,
                panelTop + 32, 0xFFB7B4C7);

        int swatchLeft = right - 36;
        int swatchTop = panelTop + 133;
        graphics.fill(swatchLeft, swatchTop, swatchLeft + 8, swatchTop + 12, 0xFF080A12);
        graphics.fill(swatchLeft + 1, swatchTop + 1, swatchLeft + 7, swatchTop + 11,
                BurHelperConfig.strokeArgb());

        super.render(graphics, mouseX, mouseY, delta);

        Component footer = Component.literal("O — меню   •   K — переключить подсветку");
        graphics.drawCenteredString(font, footer, width / 2, bottom + 9, 0xFF89869A);
    }

    @Override
    public void onClose() {
        BurHelperConfig.save();
        Minecraft.getInstance().setScreen(null);
    }
}
