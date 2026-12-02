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

public class TNTReboundRightclickedProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
		if (entity == null)
			return;
		if (TNTRouletteIsItYourTurnProcedure.execute(world, entity)) {
			if (entity.getPersistentData().getBooleanOr("tntrebound", false)) {
				if (entity instanceof ServerPlayer _player)
					_player.sendSystemMessage(Component.literal("\u00A7cYou already have an active Rebound"), true);
			} else {
				entity.getPersistentData().putBoolean("tntrebound", true);
				if (world instanceof Level _level) {
					if (!_level.isClientSide()) {
						_level.playSound(null, BlockPos.containing(x, y, z), BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.tnt.primed")), SoundSource.NEUTRAL, 1, 2);
					} else {
						_level.playLocalSound(x, y, z, BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.tnt.primed")), SoundSource.NEUTRAL, 1, 2, false);
					}
				}
				itemstack.shrink(1);
				if (entity instanceof Player _player)
					_player.getCooldowns().addCooldown(itemstack, 10);
			}
		}
	}
}