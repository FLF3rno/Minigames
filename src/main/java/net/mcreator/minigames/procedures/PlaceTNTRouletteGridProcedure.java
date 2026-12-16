package net.mcreator.minigames.procedures;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;

import net.mcreator.minigames.network.MinigamesModVariables;
import net.mcreator.minigames.init.MinigamesModBlocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.joml.Vector3d;

import java.util.List;

public class PlaceTNTRouletteGridProcedure {
	public static void execute(LevelAccessor world) {
        double currentID;
		double column;
		double row;

		MinigamesModVariables.MapVariables minigamesModVariables = MinigamesModVariables.MapVariables.get(world);
		DisplayBlockOverlayClientProcedure.overlays.clear();
		minigamesModVariables.TNTRouletteGrid.clear();
		minigamesModVariables.FoundTNT = 0;
		minigamesModVariables.markSyncDirty();

		double tnts = minigamesModVariables.TNTamountTNTRoulette;
		double powerup = minigamesModVariables.PowerupAmountTNTRoulette;
		double GridHeight = minigamesModVariables.TNTRouletteGridHeight;
		double GridLenght = minigamesModVariables.TNTRouletteGridLength;
		Vector3d offset = new Vector3d((GridHeight / 2 - 1.5) * -1, 0, (GridLenght / 2 - 1.5) * -1);
        if (world instanceof ServerLevel _serverworld) {
			StructureTemplate template = _serverworld.getStructureTemplateManager().getOrCreate(Identifier.fromNamespaceAndPath("minigames", "tnt_roulette_board"));
            template.placeInWorld(_serverworld, new BlockPos(-8, 80, -8), new BlockPos(-8, 80, -8), new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setIgnoreEntities(false), _serverworld.getRandom(), 3);
        }

		for (int i = 0; i < (int) (GridHeight * GridLenght); i++) {
			minigamesModVariables.TNTRouletteGrid.add("none");
		}
		minigamesModVariables.markSyncDirty();

		double placed = 0;
		while (tnts > placed) {
			column = Mth.nextInt(RandomSource.create(), 0, (int) (GridHeight - 1));
			row = Mth.nextInt(RandomSource.create(), 0, (int) (GridLenght - 1));
			currentID = row + column * GridLenght;
			if (hasAdjacentType(minigamesModVariables.TNTRouletteGrid, (int) row, (int) column, (int) GridHeight, (int) GridLenght, (int) currentID, "tnt")) {
				continue;
			}

			placed = placed + 1;
			minigamesModVariables.TNTRouletteGrid.set((int) currentID, "tnt");
		}
		minigamesModVariables.markSyncDirty();

		placed = 0;
		RandomSource random = RandomSource.create();
		while (powerup > placed) {
			column = Mth.nextInt(random, 0, (int) (GridHeight - 1));
			row = Mth.nextInt(random, 0, (int) (GridLenght - 1));
			currentID = row + column * GridLenght;
			if (hasAdjacentType(minigamesModVariables.TNTRouletteGrid, (int) row, (int) column, (int) GridHeight, (int) GridLenght, (int) currentID, "powerup")) {
				continue;
			}
			placed = placed + 1;
			minigamesModVariables.TNTRouletteGrid.set((int) currentID, "powerup");
		}
		minigamesModVariables.markSyncDirty();

		for (int i = 0; i < Mth.floor((GridHeight * GridLenght)); i++) {


			world.setBlock(BlockPos.containing(Mth.floor(i / GridLenght) + offset.x, 80, i % GridLenght + offset.z),
					MinigamesModBlocks.ROULETTE_GRID.get().defaultBlockState(), 3);

			BlockPos pos = BlockPos.containing(Mth.floor(i / GridLenght) + offset.x, 80, i % GridLenght + offset.z);
			BlockState blockState = world.getBlockState(pos);

			if ((minigamesModVariables.TNTRouletteGrid.get(i) instanceof String string ? string : "").equals("tnt")) {
				{
					if (blockState.getBlock().getStateDefinition().getProperty("gridstate") instanceof EnumProperty _enumProp && _enumProp.getValue("tnt").isPresent())
						world.setBlock(pos, blockState.setValue(_enumProp, (Enum) _enumProp.getValue("tnt").get()), 3);
				}
			} else if ((minigamesModVariables.TNTRouletteGrid.get(i) instanceof String string ? string : "").equals("powerup")) {
				{
					if (blockState.getBlock().getStateDefinition().getProperty("gridstate") instanceof EnumProperty _enumProp && _enumProp.getValue("powerup").isPresent())
						world.setBlock(pos, blockState.setValue(_enumProp, (Enum) _enumProp.getValue("powerup").get()), 3);
				}
			}
		}
	}

	private static String getCell(List<?> grid, int index) {
		return (index >= 0 && index < grid.size() && grid.get(index) instanceof String s) ? s : "";
	}

	private static boolean hasAdjacentType(List<?> grid, int row, int col, int rows, int cols, int id, String target) {
		if (!"none".equals(getCell(grid, id))) {
			return true;
		}
		if (col > 0 && target.equals(getCell(grid, id - cols))) {
			return true;
		}
		if (col < rows - 1 && target.equals(getCell(grid, id + cols))) {
			return true;
		}
		if (row > 0 && target.equals(getCell(grid, id - 1))) {
			return true;
		}
        return row < cols - 1 && target.equals(getCell(grid, id + 1));
    }

}