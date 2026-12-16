package net.mcreator.minigames.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;

import net.mcreator.minigames.network.MinigamesModVariables;

import java.util.ArrayList;

public class FoamFingerRightclickedProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
		if (entity == null)
			return;
		if (TNTRouletteIsItYourTurnProcedure.execute(world, entity)) {
			if (!(ReturnHoveredTeammateProcedure.execute(world, entity) == entity)) {
				if (ReturnHoveredTeammateProcedure.execute(world, entity) != null) {
					MinigamesModVariables.MapVariables.get(world).TNTRouletteTurn = MinigamesModVariables.MapVariables.get(world).TNTRouletteTurnOrder.indexOf((ReturnHoveredTeammateProcedure.execute(world, entity).getStringUUID()));
					MinigamesModVariables.MapVariables.get(world).extraTurn = 1;
					MinigamesModVariables.MapVariables.get(world).markSyncDirty();
					if (world instanceof Level _level) {
						if (!_level.isClientSide()) {
							_level.playSound(null, BlockPos.containing(x, y, z), BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("minigames:party_explode")), SoundSource.PLAYERS, 1, 1);
						} else {
							_level.playLocalSound(x, y, z, BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("minigames:party_explode")), SoundSource.PLAYERS, 1, 1, false);
						}
					}
					if (world instanceof ServerLevel _level) {
						_level.getServer().getPlayerList().broadcastSystemMessage(Component.literal((ReturnHoveredTeammateProcedure.execute(world, entity).getDisplayName().getString() + " takes 2 more turns!")).withColor(0x9966ff), false);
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
							}
						}
					}
					UsePowerupTNTRouletteProcedure.execute(entity, itemstack);
				}
			} else {
				if (entity instanceof ServerPlayer _player)
					_player.sendSystemMessage(Component.literal("\u00A7cNot yourself!!"), true);
			}
		}
	}
}