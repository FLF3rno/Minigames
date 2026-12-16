package net.mcreator.minigames.client.screens;

import net.mcreator.minigames.network.MinigamesModVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@EventBusSubscriber(Dist.CLIENT)
public class TNTRouletteBossbarOverlay {
	private static final Identifier tnt = Identifier.parse("minecraft:textures/block/tnt_side.png");
	private static final Identifier HEART_FULL = Identifier.withDefaultNamespace("hud/heart/full");
	private static final Identifier SHIELD = Identifier.withDefaultNamespace("hud/heart/shield");
	private static final Identifier HEART_EMPTY = Identifier.withDefaultNamespace("hud/heart/container");

	private static final int TOP_Y = 9;
	private static final int FACE_SIZE = 16;
	private static final int HEART_SIZE = 7;
	private static final int HEART_STEP = 7;
	private static final int HEARTS_Y = TOP_Y + FACE_SIZE + 2;

	private record PlayerSlot(PlayerSkin skin, int fullHearts, int width) {}

	@SubscribeEvent(priority = EventPriority.NORMAL)
	public static void eventHandler(RenderGuiEvent.Pre event) {
		Minecraft mc = Minecraft.getInstance();
		int w = event.getGuiGraphics().guiWidth();
		int h = event.getGuiGraphics().guiHeight();
		Level world = null;
		Player entity = mc.player;

		if (entity != null) {
			world = entity.level();
		}
		if (world == null) {
			return;
		}

		MinigamesModVariables.MapVariables mapVars = MinigamesModVariables.MapVariables.get(world);
		if (!mapVars.playingTNTRoulette) {
			return;
		}

		var turnOrder = mapVars.TNTRouletteTurnOrder;
		int turnIndex = (int) mapVars.TNTRouletteTurn;
		String playerName = "john ";
		if (turnOrder != null && turnIndex >= 0 && turnIndex < turnOrder.size()) {
			if (turnOrder.get(turnIndex) instanceof String uuidStr && !uuidStr.isEmpty()) {
				try {
					UUID uuid = UUID.fromString(uuidStr);
					PlayerInfo info = mc.getConnection() != null ? mc.getConnection().getPlayerInfo(uuid) : null;
					if (info != null) {
						playerName = info.getProfile().name();
					} else {
						Player turnPlayer = world.getPlayerByUUID(uuid);
						if (turnPlayer != null) {
							playerName = turnPlayer.getDisplayName().getString();
						}
					}
				} catch (IllegalArgumentException ignored) {
				}
			}
		}

		String text = playerName + "'s turn";
		event.getGuiGraphics().text(mc.font, text, w / 2 - (mc.font.width(text) / 2), TOP_Y, -1908529, true);

		int tntamount = Math.max(0, (int) mapVars.TNTamountTNTRoulette - (int) mapVars.FoundTNT);
		for (int i = 0; i < tntamount; i++) {
			event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, tnt, (int) ((w * 0.3F) - tntamount * 8) + i * 24, TOP_Y, 0, 0, 16, 16, 16, 16);
		}

		if (turnOrder != null && !turnOrder.isEmpty()) {
			List<PlayerSlot> slots = new ArrayList<>(turnOrder.size());
			int totalWidth = 0;
			for (Object entry : turnOrder) {
				if (!(entry instanceof String uuidStr) || uuidStr.isEmpty()) {
					continue;
				}
				try {
					UUID uuid = UUID.fromString(uuidStr);
					Player p = world.getPlayerByUUID(uuid);
					if (p != null && p.getData(MinigamesModVariables.PLAYER_VARIABLES).spectative) {
						continue;
					}
					PlayerInfo info = mc.getConnection() != null ? mc.getConnection().getPlayerInfo(uuid) : null;

					PlayerSkin skin;
					if (p instanceof AbstractClientPlayer acp) {
						skin = acp.getSkin();
					} else if (info != null) {
						skin = info.getSkin();
					} else {
						skin = DefaultPlayerSkin.get(uuid);
					}

					int fullHearts = p != null ? Math.max(0, (int) (p.getHealth() / 2.0F)) : 0;
					int heartsWidth = fullHearts > 0 ? (fullHearts - 1) * HEART_STEP + HEART_SIZE : 0;
					int slotWidth = Math.max(FACE_SIZE + 8, heartsWidth + 6);

					slots.add(new PlayerSlot(skin, fullHearts, slotWidth));
					totalWidth += slotWidth;
				} catch (IllegalArgumentException ignored) {
				}
			}

			int cursorX = Math.round(w * 0.7F) - totalWidth / 2;
			for (PlayerSlot slot : slots) {
				int faceX = cursorX + (slot.width() - FACE_SIZE) / 2;
				PlayerFaceExtractor.extractRenderState(event.getGuiGraphics(), slot.skin(), faceX, TOP_Y, FACE_SIZE);

				if (slot.fullHearts() > 0) {
					int fullHPamount = (int) entity.getData(MinigamesModVariables.PLAYER_VARIABLES).shieldHearts + slot.fullHearts();
					int heartsWidth = (fullHPamount - 1) * HEART_STEP + HEART_SIZE;
					int heartsStartX = cursorX + (slot.width() - heartsWidth) / 2;
					for (int pHeart = 0; pHeart < fullHPamount; pHeart++) {
						if (pHeart <= fullHPamount - entity.getData(MinigamesModVariables.PLAYER_VARIABLES).shieldHearts) {
							event.getGuiGraphics().blitSprite(RenderPipelines.GUI_TEXTURED, HEART_EMPTY, heartsStartX + pHeart * HEART_STEP, HEARTS_Y, HEART_SIZE, HEART_SIZE);
							event.getGuiGraphics().blitSprite(RenderPipelines.GUI_TEXTURED, HEART_FULL, heartsStartX + pHeart * HEART_STEP, HEARTS_Y, HEART_SIZE, HEART_SIZE);
						} else {
							event.getGuiGraphics().blitSprite(RenderPipelines.GUI_TEXTURED, SHIELD, heartsStartX + pHeart * HEART_STEP, HEARTS_Y, HEART_SIZE, HEART_SIZE);
						}
					}
				}

				cursorX += slot.width();
			}
		}

		int progress = (int) entity.getData(MinigamesModVariables.PLAYER_VARIABLES).TNTRoulettePowerupProgress;
		int required = (int) mapVars.TNTRoulettePowerupRequiredProgress;
		String nextItemText = "Next item in: " + progress + "/" + required;
		event.getGuiGraphics().text(mc.font, nextItemText, w / 2 - (mc.font.width(nextItemText) / 2), h - 70, 0xFFFFFFFF, true);
	}
}
