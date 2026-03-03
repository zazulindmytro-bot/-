package com.example.visuals;

import com.example.visuals.gui.ClickGuiScreen;
import com.example.visuals.gui.StartupOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class VisualsClientMod implements ClientModInitializer {
    private static final String CATEGORY = "PulseAura Visuals";
    private static KeyBinding openClickGui;

    @Override
    public void onInitializeClient() {
        openClickGui = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.pulseaura.open_gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY)
        );

        StartupOverlay.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openClickGui.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                } else {
                    client.setScreen(null);
                }
            }
        });
    }
}
