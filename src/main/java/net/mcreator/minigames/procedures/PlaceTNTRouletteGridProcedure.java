package net.mcreator.minigames.procedures;

import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;

import net.mcreator.minigames.network.MinigamesModVariables;
import net.mcreator.minigames.init.MinigamesModBlocks;

public class PlaceTNTRouletteGridProcedure {
	public static void execute(LevelAccessor world) {
		double tnts = 0;
		double powerup = 0;
		double GridLenght = 0;
		double GridHeight = 0;
		double placed = 0;
		double specials = 0;
		double currentID = 0;
		double column = 0;
		double row = 0;
		MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.clear();
		MinigamesModVariables.MapVariables.get(world).FoundTNT = 0;
		MinigamesModVariables.MapVariables.get(world).markSyncDirty();
		tnts = MinigamesModVariables.MapVariables.get(world).TNTamountTNTRoulette;
		powerup = MinigamesModVariables.MapVariables.get(world).PowerupAmountTNTRoulette;
		GridHeight = MinigamesModVariables.MapVariables.get(world).TNTRouletteGridHeight;
		GridLenght = MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength;
		specials = tnts + powerup;
		for (int _i1 = 0; _i1 < (int) (GridHeight * GridLenght); _i1++) {
			MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.add("none");
			MinigamesModVariables.MapVariables.get(world).markSyncDirty();
		}
		placed = 0;
		while (tnts > placed) {
			column = Mth.nextInt(RandomSource.create(), 0, (int) (GridHeight - 1));
			row = Mth.nextInt(RandomSource.create(), 0, (int) (GridLenght - 1));
			currentID = row + column * GridLenght;
			if (!((MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.get((int) currentID) instanceof String _str3 ? _str3 : "").equals("none"))) {
				continue;
			}
			if (!(column == 0) && (MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.get((int) (currentID - GridLenght)) instanceof String _str4 ? _str4 : "").equals("tnt")) {
				continue;
			}
			if (!(column == GridHeight - 1) && (MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.get((int) (currentID + GridLenght)) instanceof String _str5 ? _str5 : "").equals("tnt")) {
				continue;
			}
			if (!(row == 0) && (MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.get((int) (currentID - 1)) instanceof String _str6 ? _str6 : "").equals("tnt")) {
				continue;
			}
			if (!(row == GridLenght - 1) && (MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.get((int) (currentID + 1)) instanceof String _str7 ? _str7 : "").equals("tnt")) {
				continue;
			}
			placed = placed + 1;
			MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.set((int) currentID, "tnt");
			MinigamesModVariables.MapVariables.get(world).markSyncDirty();
		}
		placed = 0;
		while (powerup > placed) {
			column = Mth.nextInt(RandomSource.create(), 0, (int) (GridHeight - 1));
			row = Mth.nextInt(RandomSource.create(), 0, (int) (GridLenght - 1));
			currentID = row + column * GridLenght;
			if (!((MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.get((int) currentID) instanceof String _str11 ? _str11 : "").equals("none"))) {
				continue;
			}
			if (!(column == 0) && (MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.get((int) (currentID - GridLenght)) instanceof String _str12 ? _str12 : "").equals("powerup")) {
				continue;
			}
			if (!(column == GridHeight - 1) && (MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.get((int) (currentID + GridLenght)) instanceof String _str13 ? _str13 : "").equals("powerup")) {
				continue;
			}
			if (!(row == 0) && (MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.get((int) (currentID - 1)) instanceof String _str14 ? _str14 : "").equals("powerup")) {
				continue;
			}
			if (!(row == GridLenght - 1) && (MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.get((int) (currentID + 1)) instanceof String _str15 ? _str15 : "").equals("powerup")) {
				continue;
			}
			placed = placed + 1;
			MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.set((int) currentID, "powerup");
			MinigamesModVariables.MapVariables.get(world).markSyncDirty();
		}
		for (int index = 0; index < (int) ((MinigamesModVariables.MapVariables.get(world).TNTRouletteGridHeight * MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength)); index++) {
			world.setBlock(BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength),
					MinigamesModBlocks.ROULETTE_GRID.get().defaultBlockState(), 3);
			if ((MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.get((int) index) instanceof String _str21 ? _str21 : "").equals("tnt")) {
				{
					String _value = "tnt";
					BlockPos _pos = BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength);
					BlockState _bs = world.getBlockState(_pos);
					if (_bs.getBlock().getStateDefinition().getProperty("gridstate") instanceof EnumProperty _enumProp && _enumProp.getValue(_value).isPresent())
						world.setBlock(_pos, _bs.setValue(_enumProp, (Enum) _enumProp.getValue(_value).get()), 3);
				}
			} else if ((MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.get((int) index) instanceof String _str26 ? _str26 : "").equals("powerup")) {
				{
					String _value = "powerup";
					BlockPos _pos = BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength);
					BlockState _bs = world.getBlockState(_pos);
					if (_bs.getBlock().getStateDefinition().getProperty("gridstate") instanceof EnumProperty _enumProp && _enumProp.getValue(_value).isPresent())
						world.setBlock(_pos, _bs.setValue(_enumProp, (Enum) _enumProp.getValue(_value).get()), 3);
				}
			}
		}
	}
}