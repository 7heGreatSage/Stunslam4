package com.shieldmace;

import com.mojang.blaze3d.platform.InputConstants;
import com.shieldmace.combo.ComboManager;
import com.shieldmace.config.ShieldMaceConfig;
import com.shieldmace.gui.ShieldMaceConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class ShieldMaceClient implements ClientModInitializer {
    public static final String MOD_ID = "shieldmace";

    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "category"));

    public static KeyMapping AXE_SWAP_KEY;
    public static KeyMapping MACE_SWAP_KEY;
    public static KeyMapping OPEN_CONFIG_KEY;
    public static KeyMapping TOGGLE_MOD_KEY;

    @Override
    public void onInitializeClient() {
        ShieldMaceConfig.load();

        AXE_SWAP_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.shieldmace.axe_swap",
                InputConstants.Type.MOUSE,
                GLFW.GLFW_MOUSE_BUTTON_5,
                CATEGORY
        ));

        MACE_SWAP_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.shieldmace.mace_swap",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                CATEGORY
        ));

        OPEN_CONFIG_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.shieldmace.open_config",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                CATEGORY
        ));

        TOGGLE_MOD_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.shieldmace.toggle_mod",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_CONFIG_KEY.consumeClick()) {
                client.setScreen(new ShieldMaceConfigScreen(client.screen));
            }
            while (TOGGLE_MOD_KEY.consumeClick()) {
                ShieldMaceConfig cfg = ShieldMaceConfig.get();
                cfg.enabled = !cfg.enabled;
                ShieldMaceConfig.save();
                if (client.player != null) {
                    client.player.displayClientMessage(
                            Component.literal("§6[ShieldMace]§r " + (cfg.enabled ? "§aEnabled" : "§cDisabled")),
                            true
                    );
                }
            }
            ComboManager.getInstance().onFrame(client);
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("shieldmace")
                        .executes(context -> {
                            var mc = context.getSource().getClient();
                            mc.execute(() -> mc.setScreen(new ShieldMaceConfigScreen(null)));
                            return 1;
                        }))
        );
    }
}
