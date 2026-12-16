package net.mcreator.minigames.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.Identifier;

import net.mcreator.minigames.network.MinigamesModVariables;

import java.util.ArrayList;

public class NextTurnTNTRouletteProcedure {
	public static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		if (MinigamesModVariables.MapVariables.get(world).extraTurn <= 0) {
			MinigamesModVariables.MapVariables.get(world).TNTRouletteTurn = MinigamesModVariables.MapVariables.get(world).TNTRouletteTurn + 1;
			MinigamesModVariables.MapVariables.get(world).markSyncDirty();
			if (MinigamesModVariables.MapVariables.get(world).TNTRouletteTurn >= MinigamesModVariables.MapVariables.get(world).TNTRouletteTurnOrder.size()) {
				MinigamesModVariables.MapVariables.get(world).TNTRouletteTurn = 0;
				MinigamesModVariables.MapVariables.get(world).markSyncDirty();
			}
			if (!world.isClientSide() && world.getServer() != null) {
				for (Entity entityiterator : new ArrayList<>(world.getServer().getPlayerList().getPlayers())) {
					if (entityiterator instanceof LivingEntity _entity) {
						AttributeModifier modifier = new AttributeModifier(Identifier.parse("minigames:tntroulette"), (-1), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
						if (!_entity.getAttribute(Attributes.BLOCK_INTERACTION_RANGE).hasModifier(modifier.id())) {
							_entity.getAttribute(Attributes.BLOCK_INTERACTION_RANGE).addPermanentModifier(modifier);
						}
					}
					if (TNTRouletteIsItYourTurnProcedure.execute(world, entityiterator)) {
						if (entityiterator instanceof LivingEntity _entity) {
							_entity.getAttribute(Attributes.BLOCK_INTERACTION_RANGE).removeModifier(Identifier.parse("minigames:tntroulette"));
						}
						if (!entity.getData(MinigamesModVariables.PLAYER_VARIABLES).spectative && !entity.getData(MinigamesModVariables.PLAYER_VARIABLES).seeEnemyHotbar.isEmpty()) {
							entity.getData(MinigamesModVariables.PLAYER_VARIABLES).seeEnemyHotbar.clear();
							entity.getData(MinigamesModVariables.PLAYER_VARIABLES).markSyncDirty();
						}
						if (entity.getData(MinigamesModVariables.PLAYER_VARIABLES).shieldHearts > 0) {
							{
								MinigamesModVariables.PlayerVariables _vars = entity.getData(MinigamesModVariables.PLAYER_VARIABLES);
								_vars.shieldHearts = entity.getData(MinigamesModVariables.PLAYER_VARIABLES).shieldHearts - 1;
								_vars.markSyncDirty();
							}
						}
					}
				}
			}
		} else {
			MinigamesModVariables.MapVariables.get(world).extraTurn = MinigamesModVariables.MapVariables.get(world).extraTurn - 1;
			MinigamesModVariables.MapVariables.get(world).markSyncDirty();
		}
	}
}