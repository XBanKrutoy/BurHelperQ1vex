package ru.burhelper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.core.component.DataComponents;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public final class BurHelperClient implements ClientModInitializer {
    private static final String MOD_ID = "burhelper";
    private static boolean enabled = true;
    private static int messageCooldown = 0;
    private static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.burhelper.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                enabled = !enabled;
                client.gui.setOverlayMessage(
                        Component.literal("BurHelper: " + (enabled ? "ВКЛ" : "ВЫКЛ")),
                        false
                );
                messageCooldown = 0;
            }

            if (!enabled || client.player == null || client.level == null) {
                return;
            }

            if (messageCooldown > 0) {
                messageCooldown--;
                return;
            }

            ItemStack held = client.player.getMainHandItem();
            if (hasBurThreeByThree(held)) {
                client.gui.setOverlayMessage(
                        Component.literal("§bBurHelper §7| §aБур 3x3 обнаружен"),
                        false
                );
            }
            messageCooldown = 40;
        });
    }

    private static boolean hasBurThreeByThree(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        // На ReallyWorld кастомное зачарование отображается в описании предмета.
        // Проверяем строки Lore, не отправляя никаких дополнительных пакетов серверу.
        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore == null) {
            return false;
        }

        StringBuilder text = new StringBuilder();
        for (Component line : lore.lines()) {
            text.append(line.getString().toLowerCase()).append(' ');
        }

        String loreText = text.toString();
        return loreText.contains("бур") && (
                loreText.contains("3x3")
                || loreText.contains("3х3")
                || loreText.contains("копает 3")
        );
    }

    public static boolean isEnabled() {
        return enabled;
    }
}
