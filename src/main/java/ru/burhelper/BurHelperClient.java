package ru.burhelper;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class BurHelperClient implements ClientModInitializer {
    public static final String MOD_ID = "burhelper";

    private static KeyMapping openMenuKey;
    private static KeyMapping toggleOverlayKey;

    @Override
    public void onInitializeClient() {
        BurHelperConfig.load();
        BurHelperRenderer.register();

        KeyMapping.Category category = new KeyMapping.Category(
                Identifier.fromNamespaceAndPath(MOD_ID, "controls")
        );

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.burhelper.open_gui",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                category
        ));

        toggleOverlayKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.burhelper.toggle_overlay",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new BurHelperScreen());
                }
            }

            while (toggleOverlayKey.consumeClick()) {
                BurHelperConfig.enabled = !BurHelperConfig.enabled;
                BurHelperConfig.save();
                if (client.player != null) {
                    client.player.displayClientMessage(
                            Component.translatable(BurHelperConfig.enabled
                                    ? "burhelper.status.on" : "burhelper.status.off"),
                            true
                    );
                }
            }
        });
    }
}
