package thatcuteone.disconnecttimer;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.resources.Identifier;

public class DisconnectTimerClient implements ClientModInitializer {
    public static KeyMapping bypassTimerKey;
    public static boolean bypassHeld = false;

    @Override
    public void onInitializeClient() {
        ConfigManager.HANDLER.load();
        ClientLifecycleEvents.CLIENT_STOPPING.register(_ -> ConfigManager.HANDLER.save());
        KeyMapping.Category CATEGORY = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("disconnect_timer", "keybinds")
        );
        bypassTimerKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        "keybinds.disconnect_timer.bypass_timer",
                        InputConstants.Type.KEYBOARD,
                        InputConstants.UNKNOWN.getValue(),
                        CATEGORY
                ));

        ScreenEvents.BEFORE_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof PauseScreen)) return;

            ScreenKeyboardEvents.beforeKeyPress(screen).register((s, keyEvent) -> {
                if (bypassTimerKey.matches(keyEvent)) {
                    bypassHeld = true;
                }
            });
            ScreenKeyboardEvents.beforeKeyRelease(screen).register((s, keyEvent) -> {
                if (bypassTimerKey.matches(keyEvent)) {
                    bypassHeld = false;
                }
            });
        });
    }
}