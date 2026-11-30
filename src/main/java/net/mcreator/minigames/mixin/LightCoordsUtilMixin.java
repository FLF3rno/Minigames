package net.mcreator.minigames.mixin;

import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.util.LightCoordsUtil;
import net.mcreator.minigames.client.ClientGlowManager;
import net.mcreator.minigames.client.IrisCompat;

@Mixin(LightCoordsUtil.class)
public class LightCoordsUtilMixin {

    @Inject(method = "pack(II)I", at = @At("HEAD"), cancellable = true)
    private static void onPack(int blockLight, int skyLight, CallbackInfoReturnable<Integer> cir) {
        int minLight = ClientGlowManager.getMinLight();
        int maxLight = ClientGlowManager.getMaxLight();
        if (minLight == 0 && maxLight == 15) {
            return;
        }
        if (IrisCompat.isShaderPackInUse()) {
            return;
        }

        int newBlockLight = Mth.clamp(blockLight, minLight, maxLight);
        int newSkyLight = Mth.clamp(skyLight, minLight, maxLight);

        cir.setReturnValue((newBlockLight << 4) | (newSkyLight << 20));
    }
}
