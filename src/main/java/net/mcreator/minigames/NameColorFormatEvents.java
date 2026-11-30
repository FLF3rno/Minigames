package net.mcreator.minigames;

import net.mcreator.minigames.network.MinigamesModVariables;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.mcreator.minigames.util.ColorUtils;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = MinigamesMod.MODID)
public class NameColorFormatEvents {
	private static final Map<UUID, String> LAST_CLIENT_COLORS = new ConcurrentHashMap<>();

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event) {
		Player player = event.getEntity();
		if (!player.level().isClientSide()) {
			return;
		}
		String color = player.getData(MinigamesModVariables.PLAYER_VARIABLES).color;
		String normalized = color == null ? "" : color;
		String prev = LAST_CLIENT_COLORS.put(player.getUUID(), normalized);
		if (!Objects.equals(prev, normalized)) {
			player.refreshDisplayName();
		}
	}
	@SubscribeEvent
	public static void onNameFormat(PlayerEvent.NameFormat event) {
		Player player = event.getEntity();
		if (player == null) {
			return;
		}
		String nameStr = AccountSwapManager.getSwappedName(player.getUUID());
		if (nameStr == null || nameStr.isEmpty()) {
			nameStr = player.getName().getString();
		}
		String colorStr = AccountSwapManager.getSwappedColor(player.getUUID());
		if (colorStr == null || colorStr.isEmpty()) {
			MinigamesModVariables.PlayerVariables vars = player.getData(MinigamesModVariables.PLAYER_VARIABLES);
			colorStr = vars.color;
		}
		int rgb = ColorUtils.parseHex(colorStr);
		if (rgb != -1 || AccountSwapManager.getSwappedName(player.getUUID()) != null) {
			net.minecraft.network.chat.MutableComponent comp = Component.literal(nameStr);
			if (rgb != -1) {
				comp = comp.withStyle(style -> style.withColor(rgb));
			}
			if (player.getTeam() != null) {
				event.setDisplayname(net.minecraft.world.scores.PlayerTeam.formatNameForTeam(player.getTeam(), comp));
			} else {
				event.setDisplayname(comp);
			}
		}
	}

	@SubscribeEvent
	public static void onTabListNameFormat(PlayerEvent.TabListNameFormat event) {
		Player player = event.getEntity();
		if (player == null) {
			return;
		}
		String swapped = AccountSwapManager.getSwappedName(player.getUUID());
		if (swapped != null && !swapped.isEmpty()) {
			event.setDisplayName(Component.literal(swapped));
		}
		Component colored = coloredName(player);
		if (colored != null) {
			event.setDisplayName(colored);
		}
	}

	private static Component coloredName(Player player) {
		if (player == null) {
			return null;
		}

		String colorStr = AccountSwapManager.getSwappedColor(player.getUUID());
		if (colorStr == null || colorStr.isEmpty()) {
			MinigamesModVariables.PlayerVariables vars = player.getData(MinigamesModVariables.PLAYER_VARIABLES);
			colorStr = vars.color;
		}
		if (colorStr == null || colorStr.isEmpty()) {
			return null;
		}

		String hex = colorStr.startsWith("#") ? colorStr : "#" + colorStr;
		TextColor parsedColor = TextColor.parseColor(hex).result().orElse(null);
		if (parsedColor == null) {
			return null;
		}

		String nameStr = AccountSwapManager.getSwappedName(player.getUUID());
		if (nameStr == null || nameStr.isEmpty()) {
			nameStr = player.getName().getString();
		}

		Component coloredPlayerName = Component.literal(nameStr)
				.setStyle(Style.EMPTY.withColor(parsedColor));

		if (player.getTeam() != null) {
			Component prefix = player.getTeam().getPlayerPrefix();
			Component suffix = player.getTeam().getPlayerSuffix();

			return Component.empty()
					.append(prefix)
					.append(coloredPlayerName)
					.append(suffix);
		}

		return coloredPlayerName;
	}
}

