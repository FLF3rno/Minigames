package net.mcreator.minigames.mixin;

import net.mcreator.minigames.network.MinigamesModVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugScreenOverlay.class)
public class DebugScreenOverlayF3Mixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
	private void minigames$disableF3Render(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (this.minecraft.player != null && this.minecraft.player.getData(MinigamesModVariables.PLAYER_VARIABLES).disableF3) {
			if (this.minecraft.debugEntries.isOverlayVisible()) {
				this.minecraft.debugEntries.setOverlayVisible(false);
			}
			ci.cancel();
		}
	}

	@Inject(method = "showDebugScreen", at = @At("HEAD"), cancellable = true)
	private void minigames$disableF3Show(CallbackInfoReturnable<Boolean> cir) {
		if (this.minecraft.player != null && this.minecraft.player.getData(MinigamesModVariables.PLAYER_VARIABLES).disableF3) {
			cir.setReturnValue(false);
		}
	}
}
