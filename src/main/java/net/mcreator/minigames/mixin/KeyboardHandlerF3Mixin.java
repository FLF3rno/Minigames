package net.mcreator.minigames.mixin;

import net.mcreator.minigames.network.MinigamesModVariables;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerF3Mixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "handleDebugKeys", at = @At("HEAD"), cancellable = true)
	private void minigames$blockDebugKeyShortcuts(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (this.minecraft.player != null && this.minecraft.player.getData(MinigamesModVariables.PLAYER_VARIABLES).disableF3) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void minigames$blockF3Toggle(long handle, int action, KeyEvent event, CallbackInfo ci) {
		if (this.minecraft.player != null && this.minecraft.player.getData(MinigamesModVariables.PLAYER_VARIABLES).disableF3) {
			if (this.minecraft.options.keyDebugOverlay.matches(event) || this.minecraft.options.keyDebugModifier.matches(event)) {
				this.minecraft.debugEntries.setOverlayVisible(false);
				ci.cancel();
			}
		}
	}
}
