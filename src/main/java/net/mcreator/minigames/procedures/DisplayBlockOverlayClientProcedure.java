package net.mcreator.minigames.procedures;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mcreator.minigames.block.RouletteGridBlock;
import net.mcreator.minigames.init.MinigamesModBlocks;
import net.mcreator.minigames.network.MinigamesModVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = "minigames", value = Dist.CLIENT)
public class DisplayBlockOverlayClientProcedure {
	private static final Identifier crystal_ball = Identifier.parse("minigames:textures/block/overlay/crystal_ball.png");
	static Map<BlockPos, String>  overlays = new ConcurrentHashMap<>();
	public static void execute(BlockPos pos, String overlayType) {
		overlays.put(pos.immutable(), overlayType);
	}
	@SubscribeEvent public static void onRenderLevelStage(SubmitCustomGeometryEvent event) {
		Minecraft mc = Minecraft.getInstance();
		if ((mc.level == null || mc.player == null) || !MinigamesModVariables.MapVariables.get(mc.level).playingTNTRoulette) { overlays.clear(); return; }
		if (overlays.isEmpty()) return;
		overlays.entrySet().removeIf(entry -> {
					BlockState state = mc.level.getBlockState(entry.getKey());
					if (!state.is(MinigamesModBlocks.ROULETTE_GRID.get())) return true;
					RouletteGridBlock.GridstateProperty gridstate = state.getValue(RouletteGridBlock.GRIDSTATE);
					boolean broken = gridstate == RouletteGridBlock.GridstateProperty.MINED_NONE || gridstate == RouletteGridBlock.GridstateProperty.MINED_TNT || gridstate == RouletteGridBlock.GridstateProperty.MINED_POWERUP;
					return broken;
                }
		);
		if (overlays.isEmpty()) return;
		PoseStack poseStack = event.getPoseStack();
		Vec3 cameraPos = mc.gameRenderer.mainCamera().position();

		for (Map.Entry<BlockPos, String> entry : overlays.entrySet()) {
			BlockPos pos = entry.getKey();
			String overlayType = entry.getValue();
			Identifier texture = null;
			switch (overlayType) {
				case "crystal_ball": texture = crystal_ball; break;
				default: break;
			}
			if (texture == null) continue;
			RenderType renderType = RenderTypes.entityTranslucent(texture);
			float x0 = (float) (pos.getX() - cameraPos.x); float x1 = x0 + 1.0F;
			float y = (float) (pos.getY() + 1.01 - cameraPos.y);
			float z0 = (float) (pos.getZ() - cameraPos.z); float z1 = z0 + 1.0F;
            event.getSubmitNodeCollector().submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
				buffer.addVertex(x0, y, z0).setColor(255, 255, 255, 255).setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0, 1, 0);
				buffer.addVertex(x0, y, z1).setColor(255, 255, 255, 255).setUv(0.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0, 1, 0);
				buffer.addVertex(x1, y, z1).setColor(255, 255, 255, 255).setUv(1.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0, 1, 0);
				buffer.addVertex(x1, y, z0).setColor(255, 255, 255, 255).setUv(1.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0, 1, 0);
			});

		}

	}
}