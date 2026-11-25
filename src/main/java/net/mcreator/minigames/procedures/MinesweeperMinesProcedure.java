package net.mcreator.minigames.procedures;

import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

import net.mcreator.minigames.network.MinigamesModVariables;
import net.mcreator.minigames.network.DisplayBlockOverlayMessage;
import net.mcreator.minigames.init.MinigamesModBlocks;

public class MinesweeperMinesProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, BlockState blockstate, Entity entity) {
		if (entity == null)
			return;
		Vec3 pos = Vec3.ZERO;
		if (MinigamesModVariables.MapVariables.get(world).playingTNTRoulette) {
			if (blockstate.getBlock() == MinigamesModBlocks.ROULETTE_GRID.get()) {
				if (entity instanceof ServerPlayer livEnt) {
					if ((getPropertyByName(blockstate, "gridstate") instanceof EnumProperty _getep3 ? blockstate.getValue(_getep3).toString() : "").equals("none")
							|| (getPropertyByName(blockstate, "gridstate") instanceof EnumProperty _getep5 ? blockstate.getValue(_getep5).toString() : "").equals("powerup")
							|| (getPropertyByName(blockstate, "gridstate") instanceof EnumProperty _getep7 ? blockstate.getValue(_getep7).toString() : "").equals("mined_none")
							|| (getPropertyByName(blockstate, "gridstate") instanceof EnumProperty _getep9 ? blockstate.getValue(_getep9).toString() : "").equals("mined_powerup")) {
						pos = new Vec3(x, y, z);
						if (world instanceof ServerLevel _level) {
							livEnt.getMainHandItem().hurtAndBreak(1, _level, null, _stkprov -> {
							});
						}
						PacketDistributor.sendToPlayer(livEnt, new DisplayBlockOverlayMessage(BlockPos.containing(pos), ReturnAdjacentTNTProcedure.execute(world, pos)));
					}
				}
			}
		}
	}

	private static Property<?> getPropertyByName(BlockState state, String name) {
		for (Property<?> property : state.getProperties()) {
			if (property.getName().equals(name)) {
				return property;
			}
		}
		return null;
	}
}