package net.mcreator.minigames.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;

public class BlindfoldRightclickedProcedure {
	public static void execute(LevelAccessor world, Entity entity, ItemStack itemstack) {
		if (entity == null)
			return;
		if (TNTRouletteIsItYourTurnProcedure.execute(world, entity)) {
			NextTurnTNTRouletteProcedure.execute(world);
			itemstack.shrink(1);
		}
	}
}