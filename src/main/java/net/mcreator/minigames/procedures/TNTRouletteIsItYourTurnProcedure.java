package net.mcreator.minigames.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Entity;

import net.mcreator.minigames.network.MinigamesModVariables;

public class TNTRouletteIsItYourTurnProcedure {
	public static boolean execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return false;
		if (MinigamesModVariables.MapVariables.get(world).TNTRouletteTurnOrder.isEmpty()) {
			return false;
		}
		return (MinigamesModVariables.MapVariables.get(world).TNTRouletteTurnOrder.get((int) MinigamesModVariables.MapVariables.get(world).TNTRouletteTurn) instanceof String _str1 ? _str1 : "").equals(entity.getStringUUID());
	}
}