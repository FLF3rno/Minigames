package net.mcreator.minigames.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Entity;

import net.mcreator.minigames.network.MinigamesModVariables;

import java.util.ArrayList;

public class AddEveryPlayerToSeeHPProcedure {
	public static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		if (!world.isClientSide() && world.getServer() != null) {
			for (Entity entityiterator : new ArrayList<>(world.getServer().getPlayerList().getPlayers())) {
				entity.getData(MinigamesModVariables.PLAYER_VARIABLES).seeEnemyHP.add((entityiterator.getStringUUID()));
				entity.getData(MinigamesModVariables.PLAYER_VARIABLES).markSyncDirty();
			}
		}
	}
}