package net.mcreator.minigames.procedures;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.BlockPos;

public class ReturnAdjacentTNTProcedure {
	public static String execute(LevelAccessor world, Vec3 pos) {
		if (pos == null)
			return "";
		double adjacents = 0;
		double xvec = 0;
		double zvec = 0;
		adjacents = 0;
		for (int index = 0; index < (int) (9); index++) {
			xvec = Math.floor(index / 3) - 1 + pos.x();
			zvec = index % 3 - 1 + pos.z();
			if ((getPropertyByName((world.getBlockState(BlockPos.containing(xvec, 80, zvec))), "gridstate") instanceof EnumProperty _getep5 ? (world.getBlockState(BlockPos.containing(xvec, 80, zvec))).getValue(_getep5).toString() : "").equals("tnt")
					|| getPropertyByName((world.getBlockState(BlockPos.containing(xvec, 80, zvec))), "misinformation") instanceof BooleanProperty _getbp7 && (world.getBlockState(BlockPos.containing(xvec, 80, zvec))).getValue(_getbp7)) {
				if (index != 4) {
					adjacents = adjacents + 1;
				}
			}
		}
		return new java.text.DecimalFormat("##").format(adjacents);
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