package net.mcreator.minigames.procedures;

import net.minecraft.client.Minecraft;

public class UpdateWorldRendererProcedure {
	public static void execute() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level != null) {
			mc.levelRenderer.invalidateCompiledGeometry(mc.level, mc.options, mc.gameRenderer.mainCamera(), mc.getBlockColors());
		}
	}
}