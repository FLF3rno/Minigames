package net.mcreator.minigames.procedures;

import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.minigames.network.RtsCameraMessage;
import net.mcreator.minigames.network.OpenBlockPickerMessage;

public class MetalDetectorRightclickedProcedure {
	public static void execute(LevelAccessor world, Entity entity, ItemStack itemstack) {
		if (entity == null)
			return;
		if (TNTRouletteIsItYourTurnProcedure.execute(world, entity)) {
			if (entity instanceof ServerPlayer serverPlayer) {
				PacketDistributor.sendToPlayer(serverPlayer, new OpenBlockPickerMessage("metal_detector"));
				PacketDistributor.sendToPlayer(serverPlayer, new RtsCameraMessage(true));
			}
			UsePowerupTNTRouletteProcedure.execute(entity, itemstack);
		}
	}
}