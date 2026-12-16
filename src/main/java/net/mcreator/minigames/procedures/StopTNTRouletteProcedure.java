package net.mcreator.minigames.procedures;

import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;

import net.mcreator.minigames.network.MinigamesModVariables;

import java.util.ArrayList;

public class StopTNTRouletteProcedure {
	public static void execute(LevelAccessor world) {
		if (world instanceof ServerLevel _serverLevel)
			_serverLevel.getGameRules().set(GameRules.PVP, true, world.getServer());
		if (world instanceof ServerLevel _serverLevel)
			_serverLevel.getGameRules().set(GameRules.NATURAL_HEALTH_REGENERATION, true, world.getServer());
		if (world instanceof ServerLevel _serverLevel)
			_serverLevel.getGameRules().set(GameRules.ADVANCE_TIME, true, world.getServer());
		if (world instanceof ServerLevel _serverLevel)
			_serverLevel.getGameRules().set(GameRules.FALL_DAMAGE, true, world.getServer());
		if (!world.isClientSide() && world.getServer() != null) {
			for (Entity entityiterator : new ArrayList<>(world.getServer().getPlayerList().getPlayers())) {
				if (entityiterator instanceof Player _player)
					_player.getInventory().clearContent();
				DisableSpectativeProcedure.execute(entityiterator);
				{
					MinigamesModVariables.PlayerVariables _vars = entityiterator.getData(MinigamesModVariables.PLAYER_VARIABLES);
					_vars.disableF3 = false;
					_vars.showOnlyHearts = false;
					_vars.markSyncDirty();
				}
				if (entityiterator instanceof LivingEntity _livingEntity5 && _livingEntity5.getAttributes().hasAttribute(Attributes.MAX_HEALTH))
					_livingEntity5.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20);
				{
					MinigamesModVariables.PlayerVariables _vars = entityiterator.getData(MinigamesModVariables.PLAYER_VARIABLES);
					_vars.shieldHearts = 0;
					_vars.markSyncDirty();
				}
				if (entityiterator instanceof LivingEntity _entity) {
					_entity.getAttribute(Attributes.ENTITY_INTERACTION_RANGE).removeModifier(Identifier.parse("minigames:tntroulette"));
				}
				GrantGameCompassProcedure.execute(world, entityiterator);
				if (entityiterator instanceof LivingEntity living)
					living.heal(18);
			}
		}
		MinigamesModVariables.MapVariables.get(world).playingTNTRoulette = false;
		MinigamesModVariables.MapVariables.get(world).markSyncDirty();
	}
}