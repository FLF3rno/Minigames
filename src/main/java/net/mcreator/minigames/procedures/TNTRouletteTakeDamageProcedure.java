package net.mcreator.minigames.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;

import net.mcreator.minigames.network.MinigamesModVariables;

import java.util.ArrayList;

public class TNTRouletteTakeDamageProcedure {
	public static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		double alive = 0;
		if (entity.getData(MinigamesModVariables.PLAYER_VARIABLES).shieldHearts > 0) {
			{
				MinigamesModVariables.PlayerVariables _vars = entity.getData(MinigamesModVariables.PLAYER_VARIABLES);
				_vars.shieldHearts = entity.getData(MinigamesModVariables.PLAYER_VARIABLES).shieldHearts - 1;
				_vars.markSyncDirty();
			}
		} else {
			if ((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) <= 2) {
				EnableSpectativeProcedure.execute(world, entity);
				if (world instanceof ServerLevel _level) {
					_level.getServer().getPlayerList().broadcastSystemMessage(Component.literal((entity.getDisplayName().getString() + " died!")).withColor(0xff3333), false);
				}
				MinigamesModVariables.MapVariables.get(world).TNTRouletteTurnOrder.remove((int) MinigamesModVariables.MapVariables.get(world).TNTRouletteTurnOrder.indexOf((entity.getStringUUID())));
				MinigamesModVariables.MapVariables.get(world).markSyncDirty();
				alive = 0;
				if (!world.isClientSide() && world.getServer() != null) {
					for (Entity entityiterator : new ArrayList<>(world.getServer().getPlayerList().getPlayers())) {
						if (entityiterator instanceof Player && !entityiterator.getData(MinigamesModVariables.PLAYER_VARIABLES).spectative) {
							alive = alive + 1;
						}
					}
				}
				if (alive <= 1) {
					StopTNTRouletteProcedure.execute(world);
				}
			} else {
				{
					Entity _ent = entity;
					if (_ent.level() instanceof ServerLevel _serverLevel) {
						_ent.hurtServer(_serverLevel, new DamageSource(world.holderOrThrow(DamageTypes.EXPLOSION)), 2);
					}
				}
			}
		}
	}
}