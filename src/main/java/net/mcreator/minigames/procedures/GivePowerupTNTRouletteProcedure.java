package net.mcreator.minigames.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Prediction;
import net.minecraft.tags.ItemTags;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;

import net.mcreator.minigames.network.MinigamesModVariables;

public class GivePowerupTNTRouletteProcedure {
	public static void execute(LevelAccessor world, Entity entity, double amount) {
		if (entity == null)
			return;
		ItemStack chosenPower = ItemStack.EMPTY;
		if (!world.isClientSide()) {
			{
				MinigamesModVariables.PlayerVariables _vars = entity.getData(MinigamesModVariables.PLAYER_VARIABLES);
				_vars.TNTRoulettePowerupProgress = entity.getData(MinigamesModVariables.PLAYER_VARIABLES).TNTRoulettePowerupProgress + amount;
				_vars.markSyncDirty();
			}
			if (entity.getData(MinigamesModVariables.PLAYER_VARIABLES).TNTRoulettePowerupProgress >= MinigamesModVariables.MapVariables.get(world).TNTRoulettePowerupRequiredProgress) {
				{
					MinigamesModVariables.PlayerVariables _vars = entity.getData(MinigamesModVariables.PLAYER_VARIABLES);
					_vars.TNTRoulettePowerupProgress = entity.getData(MinigamesModVariables.PLAYER_VARIABLES).TNTRoulettePowerupProgress - MinigamesModVariables.MapVariables.get(world).TNTRoulettePowerupRequiredProgress;
					_vars.markSyncDirty();
				}
				chosenPower = new ItemStack((BuiltInRegistries.ITEM.getRandomElementOf(ItemTags.create(Identifier.parse("minigames:tnt_roulette")), RandomSource.create()).orElseGet(() -> BuiltInRegistries.ITEM.wrapAsHolder(Items.AIR)).value()))
						.copy();
				if (entity instanceof Player _player) {
					ItemStack _setstack = chosenPower.copy();
					_setstack.setCount(1);
					_player.getInventory().placeItemBackInInventory(_setstack, Prediction.SERVER_ONLY);
				}
			}
		}
	}
}