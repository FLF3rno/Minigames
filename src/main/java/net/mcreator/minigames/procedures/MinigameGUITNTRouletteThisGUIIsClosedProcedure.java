package net.mcreator.minigames.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;

import net.mcreator.minigames.network.MinigamesModVariables;
import net.mcreator.minigames.init.MinigamesModMenus;

public class MinigameGUITNTRouletteThisGUIIsClosedProcedure {
	public static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		MinigamesModVariables.MapVariables.get(world).TNTRouletteHearts = (entity instanceof Player _entity0 && _entity0.containerMenu instanceof MinigamesModMenus.MenuAccessor _menu0) ? _menu0.getMenuState(2, "playerhp", 0.0) : 0.0;
		MinigamesModVariables.MapVariables.get(world).TNTRoulettePowerupRequiredProgress = (entity instanceof Player _entity1 && _entity1.containerMenu instanceof MinigamesModMenus.MenuAccessor _menu1)
				? _menu1.getMenuState(2, "itemeveryblock", 0.0)
				: 0.0;
		MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength = (entity instanceof Player _entity2 && _entity2.containerMenu instanceof MinigamesModMenus.MenuAccessor _menu2) ? _menu2.getMenuState(2, "gridlength", 0.0) : 0.0;
		MinigamesModVariables.MapVariables.get(world).TNTRouletteGridHeight = (entity instanceof Player _entity3 && _entity3.containerMenu instanceof MinigamesModMenus.MenuAccessor _menu3) ? _menu3.getMenuState(2, "gridheight", 0.0) : 0.0;
		MinigamesModVariables.MapVariables.get(world).PowerupAmountTNTRoulette = (entity instanceof Player _entity4 && _entity4.containerMenu instanceof MinigamesModMenus.MenuAccessor _menu4) ? _menu4.getMenuState(2, "powerup", 0.0) : 0.0;
		MinigamesModVariables.MapVariables.get(world).TNTamountTNTRoulette = (entity instanceof Player _entity5 && _entity5.containerMenu instanceof MinigamesModMenus.MenuAccessor _menu5) ? _menu5.getMenuState(2, "tntblocks", 0.0) : 0.0;
		MinigamesModVariables.MapVariables.get(world).markSyncDirty();
		if (entity instanceof Player _player)
			_player.closeContainer();
		StartVoteProcedure.execute(world, entity, entity, "tnt roulette");
	}
}