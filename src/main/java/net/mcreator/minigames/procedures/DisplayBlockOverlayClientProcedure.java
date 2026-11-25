package net.mcreator.minigames.procedures;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mcreator.minigames.block.RouletteGridBlock;
import net.mcreator.minigames.init.MinigamesModBlocks;
import net.mcreator.minigames.network.MinigamesModVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = "minigames", value = Dist.CLIENT)
public class DisplayBlockOverlayClientProcedure {
	private static final Identifier crystal_ball = Identifier.parse("minigames:textures/block/overlay/crystal_ball.png");
	private static final Identifier tnt = Identifier.parse("minigames:textures/block/overlay/tnt.png");
	private static final Identifier possible_tnt = Identifier.parse("minigames:textures/block/overlay/tnt_transparent.png");
	private static final Identifier misinformation = Identifier.parse("minigames:textures/block/overlay/misinformation.png");
	private static final Identifier confirmed = Identifier.parse("minigames:textures/block/overlay/confirmed.png");

	static Map<BlockPos, String> overlays = new ConcurrentHashMap<>();
	static Set<BlockPos> minedTextPositions = ConcurrentHashMap.newKeySet();

	public static void execute(BlockPos pos, String overlayType) {
		BlockPos immutablePos = pos.immutable();
		minedTextPositions.remove(immutablePos);
		if (overlayType == null || overlayType.isEmpty() || overlayType.equalsIgnoreCase("clear") || overlayType.equalsIgnoreCase("none")) {
			overlays.remove(immutablePos);
			return;
		}
		overlays.put(immutablePos, overlayType);
	}

	private static Identifier getTexture(String overlayType) {
		return switch (overlayType) {
			case "crystal_ball" -> crystal_ball;
			case "tnt" -> tnt;
			case "possible_tnt" -> possible_tnt;
			case "misinformation" -> misinformation;
			case "confirmed" -> confirmed;
			default -> null;
		};
	}

	@SubscribeEvent
	public static void onRenderLevelStage(SubmitCustomGeometryEvent event) {
		Minecraft mc = Minecraft.getInstance();
		if ((mc.level == null || mc.player == null) || !MinigamesModVariables.MapVariables.get(mc.level).playingTNTRoulette) {
			overlays.clear();
			minedTextPositions.clear();
			return;
		}
		if (overlays.isEmpty()) return;
		overlays.entrySet().removeIf(entry -> {
			BlockPos pos = entry.getKey();
			BlockState state = mc.level.getBlockState(pos);
			if (!state.is(MinigamesModBlocks.ROULETTE_GRID.get())) {
				minedTextPositions.remove(pos);
				return true;
			}
			RouletteGridBlock.GridstateProperty gridstate = state.getValue(RouletteGridBlock.GRIDSTATE);
			boolean broken = gridstate == RouletteGridBlock.GridstateProperty.MINED_NONE
					|| gridstate == RouletteGridBlock.GridstateProperty.MINED_TNT
					|| gridstate == RouletteGridBlock.GridstateProperty.MINED_POWERUP;

			if (getTexture(entry.getValue()) != null) {
				return broken;
			} else {
				if (broken) {
					minedTextPositions.add(pos);
					return false;
				}
				if (minedTextPositions.remove(pos)) {
					return true;
				}
				return false;
			}
		});
		if (overlays.isEmpty()) return;

		PoseStack poseStack = event.getPoseStack();
		Vec3 cameraPos = mc.gameRenderer.mainCamera().position();

		for (Map.Entry<BlockPos, String> entry : overlays.entrySet()) {
			BlockPos pos = entry.getKey();
			String overlayType = entry.getValue();
			Identifier texture = getTexture(overlayType);

			if (texture != null) {
				RenderType renderType = RenderTypes.entityTranslucent(texture);
				float x0 = (float) (pos.getX() - cameraPos.x);
				float x1 = x0 + 1.0F;
				float y = (float) (pos.getY() + 1.01 - cameraPos.y);
				float z0 = (float) (pos.getZ() - cameraPos.z);
				float z1 = z0 + 1.0F;
				event.getSubmitNodeCollector().submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
					buffer.addVertex(x0, y, z0).setColor(255, 255, 255, 255).setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0, 1, 0);
					buffer.addVertex(x0, y, z1).setColor(255, 255, 255, 255).setUv(0.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0, 1, 0);
					buffer.addVertex(x1, y, z1).setColor(255, 255, 255, 255).setUv(1.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0, 1, 0);
					buffer.addVertex(x1, y, z0).setColor(255, 255, 255, 255).setUv(1.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0, 1, 0);
				});
			} else {
				String rawText = overlayType.startsWith("text:") ? overlayType.substring(5) : overlayType;
				Font font = mc.font;
				Component textComponent = Component.literal(rawText);
				float textX = -font.width(textComponent) / 2.0F;
				float textY = -font.lineHeight / 2.0F;
				int color = getMinesweeperColor(rawText);

				poseStack.pushPose();
				poseStack.translate(pos.getX() + 0.5 - cameraPos.x, pos.getY() + 1.02 - cameraPos.y, pos.getZ() + 0.5 - cameraPos.z);
				poseStack.rotate(Axis.XP.rotationDegrees(-90.0F));
				poseStack.scale(0.065F, -0.065F, 0.065F);

				event.getSubmitNodeCollector().submitText(
						poseStack,
						textX,
						textY,
						textComponent.getVisualOrderText(),
						true,
						Font.DisplayMode.NORMAL,
						15728880,
						color,
						0,
						0
				);
				poseStack.popPose();
			}
		}
	}

	private static int getMinesweeperColor(String text) {
		return switch (text.trim()) {
			case "0" -> 0xFFAAAAAA;
			case "1" -> 0xFF5599FF;
			case "2" -> 0xFF55FF55;
			case "3" -> 0xFFFF5555;
			case "4" -> 0xFFAA55FF;
			case "5" -> 0xFFFFAA00;
			case "6" -> 0xFF55FFFF;
			case "7" -> 0xFFFFFF55;
			case "8" -> 0xFFFF55FF;
			default -> 0xFFFFFFFF;
		};
	}
}
