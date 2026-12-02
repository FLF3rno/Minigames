package net.mcreator.minigames.command;

import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.commands.Commands;

import com.mojang.brigadier.arguments.BoolArgumentType;

@EventBusSubscriber
public class BattleBoxDebugCommand {
	@SubscribeEvent
	public static void registerCommand(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("battleboxdebug").requires(Commands.hasPermission(Commands.LEVEL_OWNERS)).then(Commands.argument("open", BoolArgumentType.bool())));
	}

}