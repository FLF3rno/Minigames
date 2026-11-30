package net.mcreator.minigames.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;

import net.mcreator.minigames.network.MinigamesModVariables;
import net.mcreator.minigames.init.MinigamesModMenus;

public class SaveTNTRouletteSettingsProcedure {
	public static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		if (entity instanceof Player _player && _player.containerMenu instanceof MinigamesModMenus.MenuAccessor _menu)
			_menu.sendMenuStateUpdate(_player, 2, "playerhp", MinigamesModVariables.MapVariables.get(world).TNTRouletteHearts, true);
		if (entity instanceof Player _player && _player.containerMenu instanceof MinigamesModMenus.MenuAccessor _menu)
			_menu.sendMenuStateUpdate(_player, 2, "itemeveryblock", MinigamesModVariables.MapVariables.get(world).TNTRoulettePowerupRequiredProgress, true);
		if (entity instanceof Player _player && _player.containerMenu instanceof MinigamesModMenus.MenuAccessor _menu)
			_menu.sendMenuStateUpdate(_player, 2, "gridlength", MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength, true);
		if (entity instanceof Player _player && _player.containerMenu instanceof MinigamesModMenus.MenuAccessor _menu)
			_menu.sendMenuStateUpdate(_player, 2, "gridheight", MinigamesModVariables.MapVariables.get(world).TNTRouletteGridHeight, true);
		if (entity instanceof Player _player && _player.containerMenu instanceof MinigamesModMenus.MenuAccessor _menu)
			_menu.sendMenuStateUpdate(_player, 2, "powerup", MinigamesModVariables.MapVariables.get(world).PowerupAmountTNTRoulette, true);
		if (entity instanceof Player _player && _player.containerMenu instanceof MinigamesModMenus.MenuAccessor _menu)
			_menu.sendMenuStateUpdate(_player, 2, "tntblocks", MinigamesModVariables.MapVariables.get(world).TNTamountTNTRoulette, true);
	}
}