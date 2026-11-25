package net.mcreator.minigames.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;

import net.mcreator.minigames.network.MinigamesModVariables;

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
					itemstack.shrink(1);
					if (world instanceof Level _level) {
						if (!_level.isClientSide()) {
							_level.playSound(null, BlockPos.containing(x, y, z), BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("minigames:party_explode")), SoundSource.PLAYERS, 1, 1);
						} else {
							_level.playLocalSound(x, y, z, BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("minigames:party_explode")), SoundSource.PLAYERS, 1, 1, false);
						}
					}
				}
			}
		}
	}
}