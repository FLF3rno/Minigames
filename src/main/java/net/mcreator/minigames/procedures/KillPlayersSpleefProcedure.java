package net.mcreator.minigames.procedures;

import net.mcreator.minigames.init.MinigamesModMobEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandSource;

import net.mcreator.minigames.network.MinigamesModVariables;

import java.text.DecimalFormat;
import java.util.ArrayList;

@EventBusSubscriber
public class KillPlayersSpleefProcedure {
	@SubscribeEvent
	public static void onWorldTick(LevelTickEvent.Post event) {
		execute(event.getLevel());
	}
	private static void execute(LevelAccessor world) {
		ResourceKey<Level> spleefDimension = ResourceKey.create(Registries.DIMENSION, Identifier.parse("minigames:spleef_dimension"));
		if (world.isClientSide() || world instanceof Level level && level.dimension() != spleefDimension)
			return;
		if (MinigamesModVariables.MapVariables.get(world).playingSpleef) {
			for (Entity entityiterator : world.getEntities(null, new AABB((-100 + MinigamesModVariables.MapVariables.get(world).spleefMapMiddleX.x()), 0, (-100), (100 + MinigamesModVariables.MapVariables.get(world).spleefMapMiddleX.x()), 85, 100))) {
				if (entityiterator instanceof ServerPlayer serverPlayer && serverPlayer.gameMode() == GameType.SURVIVAL) {
					//any player dies

					EnableSpectativeProcedure.execute(world, entityiterator);
					serverPlayer.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 10));

					entityiterator.level().getServer().getPlayerList().broadcastSystemMessage(entityiterator.getDisplayName().copy().append(Component.literal(" died!").withColor(0xff5555)), false);

					entityiterator.level().getServer().getCommands().performPrefixedCommand(new CommandSourceStack(CommandSource.NULL, entityiterator.position(), entityiterator.getRotationVector(), entityiterator.level() instanceof ServerLevel ? (ServerLevel) entityiterator.level() : null, LevelBasedPermissionSet.OWNER, entityiterator.level().getServer(), entityiterator),
							"execute as @a at @s run playsound minigames:teameliminated master @s ~ ~ ~ 2 1");

					//second player dies
					if (MinigamesModVariables.MapVariables.get(world).spleefAlivePlayers == 2) {

						Component text = Component.literal("You were ").withStyle(ChatFormatting.GOLD)
							.append(Component.literal("2nd").withStyle(ChatFormatting.RED));
						serverPlayer.connection.send(new ClientboundSetSubtitleTextPacket(text));

						MinigamesModVariables.secondSpleef = entityiterator;

					//third player dies
					} else if (MinigamesModVariables.MapVariables.get(world).spleefAlivePlayers == 3) {

						Component text = Component.literal("You were ").withStyle(ChatFormatting.GOLD)
							.append(Component.literal("3rd").withStyle(ChatFormatting.RED));
						serverPlayer.connection.send(new ClientboundSetSubtitleTextPacket(text));
						MinigamesModVariables.thirdSpleef = entityiterator;

					// 4+ player dies
					} else {

						Component text = Component.literal("You were ").withStyle(ChatFormatting.GOLD)
							.append(Component.literal(new DecimalFormat("##").format(MinigamesModVariables.MapVariables.get(world).spleefAlivePlayers) + "th").withStyle(ChatFormatting.RED));
						serverPlayer.connection.send(new ClientboundSetSubtitleTextPacket(text));

					}

					serverPlayer.connection.send(new ClientboundSetTitleTextPacket(Component.literal("You died").withStyle(ChatFormatting.RED).withStyle(ChatFormatting.BOLD)));

					MinigamesModVariables.MapVariables.get(world).spleefAlivePlayers = MinigamesModVariables.MapVariables.get(world).spleefAlivePlayers - 1;
					MinigamesModVariables.MapVariables.get(world).markSyncDirty();
				}
			}

			// if only 1 player remains after death
			if (MinigamesModVariables.MapVariables.get(world).spleefAlivePlayers <= 1) {
				for (Entity entityiterator : new ArrayList<>(world.players())) {
					if (entityiterator instanceof LivingEntity livingEntity) livingEntity.removeAllEffects();

					//if alive
					if (entityiterator instanceof Player player && player.gameMode() == GameType.SURVIVAL) {
						MinigamesModVariables.firstSpleef = entityiterator;

                        player.addEffect(new MobEffectInstance(MinigamesModMobEffects.CROWNED, MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
						if (entityiterator instanceof ServerPlayer serverPlayer) {
							serverPlayer.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 10));
							serverPlayer.connection.send(new ClientboundSetTitleTextPacket(Component.literal("You won!").withStyle(ChatFormatting.GOLD).withStyle(ChatFormatting.BOLD)));
							serverPlayer.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE), SoundSource.PLAYERS, player.getX(), player.getY(), player.getZ(), 0.6F, 1.2F, world.getRandom().nextLong()));
						}
					}

					//if dead
					if (entityiterator instanceof Player player && player.gameMode() == GameType.ADVENTURE) {
						if (entityiterator instanceof ServerPlayer serverPlayer) {
							serverPlayer.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 10));
							serverPlayer.connection.send(new ClientboundSetSubtitleTextPacket(Component.empty()));
							serverPlayer.connection.send(new ClientboundSetTitleTextPacket(Component.literal("You lost").withStyle(ChatFormatting.RED).withStyle(ChatFormatting.BOLD)));
						}
					}
				}
				StopSpleefProcedure.execute(world);
			}
		}
	}
}