package net.mcreator.minigames.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;

import net.mcreator.minigames.network.MinigamesModVariables;

import java.util.ArrayList;

public class MagnifyingRightclickedProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
		if (entity == null)
			return;
		if (TNTRouletteIsItYourTurnProcedure.execute(world, entity)) {
			if (!entity.getData(MinigamesModVariables.PLAYER_VARIABLES).seeEnemyHotbar.isEmpty()) {
				if (entity instanceof ServerPlayer _player)
					_player.sendSystemMessage(Component.literal("\u00A7cYou are already looking at Hotbars"), true);
			} else {
				if (!world.isClientSide() && world.getServer() != null) {
					for (Entity entityiterator : new ArrayList<>(world.getServer().getPlayerList().getPlayers())) {
						if (entityiterator == entity) {
							entity.getData(MinigamesModVariables.PLAYER_VARIABLES).seeEnemyHotbar.add(entityiterator);
							entity.getData(MinigamesModVariables.PLAYER_VARIABLES).markSyncDirty();
						}
					}
				}
				if (world instanceof Level _level) {
					if (!_level.isClientSide()) {
						_level.playSound(null, BlockPos.containing(x, y, z), BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("item.spyglass.use")), SoundSource.NEUTRAL, 1, 2);
					} else {
						_level.playLocalSound(x, y, z, BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("item.spyglass.use")), SoundSource.NEUTRAL, 1, 2, false);
					}
				}
				itemstack.shrink(1);
				if (entity instanceof Player _player)
					_player.getCooldowns().addCooldown(itemstack, 10);
			}
		}
	}
}