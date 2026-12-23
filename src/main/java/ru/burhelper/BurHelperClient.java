package ru.burhelper;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

public final class BurHelperClient implements ClientModInitializer {
    public static final String MOD_ID = "burhelper";
    private static KeyMapping openGuiKey;

    @Override
    public void onInitializeClient() {
        BurHelperConfig.load();
        BurHelperRenderer.register();
        KeyMapping.Category category = KeyMapping.Category.register(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "main")
        );
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.burhelper.open_gui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new BurHelperScreen());
            }
        });
    }

}
