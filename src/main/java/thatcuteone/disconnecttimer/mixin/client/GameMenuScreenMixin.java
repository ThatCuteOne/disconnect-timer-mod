package thatcuteone.disconnecttimer.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.reporting.DraftIconButton;
import net.minecraft.client.multiplayer.chat.report.Report;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import thatcuteone.disconnecttimer.ConfigManager;
import thatcuteone.disconnecttimer.DisconnectConfig;
import thatcuteone.disconnecttimer.DisconnectTimerClient;

import java.util.function.Predicate;


@Mixin(PauseScreen.class)
public class GameMenuScreenMixin {
    private Double timer;
    private Component original_text;
    private DisconnectConfig config = ConfigManager.getConfig();
    private DraftIconButton disconnectButton;

	@Redirect(at = @At(value = "NEW",target = "Lnet/minecraft/client/gui/screens/reporting/DraftIconButton;"), method = "createPauseMenu")
    private DraftIconButton handleExitButtonState(int width, int height, Component message, Button.OnPress onPress, Tooltip tooltip, Predicate<Report> isRelevant) {
        this.disconnectButton = new DraftIconButton(204,20,message,onPress,tooltip,isRelevant);
        if (!config.modEnabled) return null;
        if (Minecraft.getInstance().isLocalServer() && !config.applyToSingleplayer){
            return null;
        }
        timer = config.timer;
        if (this.disconnectButton != null) {
            original_text = this.disconnectButton.getMessage();
            this.disconnectButton.active = false;
            this.disconnectButton.setMessage(
                    Component.literal(String.format("%s (%.1fs)",original_text.getString(), timer))
            );
        }
        return this.disconnectButton;
    }
    @Inject(method = "tick", at = @At("TAIL"))
    private void checkButtonState(CallbackInfo ci) {
        if (!config.modEnabled) return;
        if (Minecraft.getInstance().isLocalServer() && !config.applyToSingleplayer){
            return;
        }
        timer -= 0.05d;
        if (this.disconnectButton != null && timer <= 0) {
            this.disconnectButton.setMessage(original_text);
            this.disconnectButton.active = true;
        }
        else {
            assert this.disconnectButton != null;
            this.disconnectButton.active = DisconnectTimerClient.bypassHeld;
            this.disconnectButton.setMessage(
                    Component.literal(String.format("%s (%.1fs)",original_text.getString(), timer))
            );
        }
    }
}