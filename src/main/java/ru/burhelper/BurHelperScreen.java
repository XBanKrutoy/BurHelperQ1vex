package ru.burhelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class BurHelperScreen extends Screen {
    public BurHelperScreen() { super(Component.literal("BurHelper")); }

    @Override
    protected void init() {
        int center = width / 2;
        int panelWidth = 280;
        int left = center - panelWidth / 2;
        int top = height / 2 - 92;

        addRenderableWidget(Button.builder(toggleText(), button -> {
            BurHelperConfig.enabled = !BurHelperConfig.enabled;
            BurHelperConfig.save();
            button.setMessage(toggleText());
        }).bounds(left + 18, top + 36, panelWidth - 36, 20).build());

        addRenderableWidget(new AbstractSliderButton(left + 18, top + 72, panelWidth - 36, 20,
                Component.literal("Прозрачность заливки: " + BurHelperConfig.transparency + "%"),
                BurHelperConfig.transparency / 95.0) {
            @Override protected void updateMessage() {
                setMessage(Component.literal("Прозрачность заливки: " + BurHelperConfig.transparency + "%"));
            }
            @Override protected void applyValue() {
                BurHelperConfig.transparency = (int) Math.round(value * 95.0);
                BurHelperConfig.save();
                updateMessage();
            }
        });

        addRenderableWidget(Button.builder(colorText(), button -> {
            BurHelperConfig.nextColor();
            button.setMessage(colorText());
        }).bounds(left + 18, top + 108, panelWidth - 36, 20).build());

        addRenderableWidget(Button.builder(fillText(), button -> {
            BurHelperConfig.fillEnabled = !BurHelperConfig.fillEnabled;
            BurHelperConfig.save();
            button.setMessage(fillText());
        }).bounds(left + 18, top + 144, panelWidth - 36, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Готово"), button -> onClose())
                .bounds(left + 18, top + 180, panelWidth - 36, 20).build());
    }

    private static Component toggleText() {
        return Component.literal("Подсветка: " + (BurHelperConfig.enabled ? "ВКЛ" : "ВЫКЛ"));
    }
    private static Component colorText() { return Component.literal("Цвет: " + BurHelperConfig.colorName()); }
    private static Component fillText() {
        return Component.literal("Заливка: " + (BurHelperConfig.fillEnabled ? "ВКЛ" : "ВЫКЛ"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        int left = width / 2 - 140;
        int top = height / 2 - 92;
        graphics.fill(left, top, left + 280, top + 218, 0xEE11121B);
        graphics.fill(left, top, left + 280, top + 2, 0xFF9A65F5);
        graphics.drawCenteredString(font, title, width / 2, top + 12, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.literal("Настройки зоны Бур 3x3"), width / 2, top + 24, 0xFFB9B3C9);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        BurHelperConfig.save();
        Minecraft.getInstance().setScreen(null);
    }
}
