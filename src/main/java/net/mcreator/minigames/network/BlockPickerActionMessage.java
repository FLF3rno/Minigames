package net.mcreator.minigames.network;

import net.mcreator.minigames.MinigamesMod;
import net.mcreator.minigames.block.RouletteGridBlock;
import net.mcreator.minigames.init.MinigamesModBlocks;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber
public record BlockPickerActionMessage(BlockPos pos, String actionType) implements CustomPacketPayload {
	public static final Type<BlockPickerActionMessage> TYPE = new Type<>(
			Identifier.fromNamespaceAndPath(MinigamesMod.MODID, "block_picker_action")
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, BlockPickerActionMessage> STREAM_CODEC = StreamCodec.of(
			(RegistryFriendlyByteBuf buffer, BlockPickerActionMessage message) -> {
				buffer.writeBlockPos(message.pos());
				buffer.writeUtf(message.actionType());
			},
			(RegistryFriendlyByteBuf buffer) -> new BlockPickerActionMessage(
					buffer.readBlockPos(),
					buffer.readUtf()
			)
	);

	@Override
	public Type<BlockPickerActionMessage> type() {
		return TYPE;
	}

	public static void handleData(final BlockPickerActionMessage message, final IPayloadContext context) {
		if (context.flow() == PacketFlow.SERVERBOUND) {
			context.enqueueWork(() -> {
				if (!(context.player() instanceof ServerPlayer player)) {
					return;
				}
				ServerLevel level = player.level();
				BlockPos pos = message.pos();

				if (!level.isLoaded(pos)) {
					return;
				}
				BlockState state = level.getBlockState(pos);
				if (MinigamesModVariables.MapVariables.get(level).playingTNTRoulette) {
					if (!state.is(MinigamesModBlocks.ROULETTE_GRID.get())) {
						return;
					}
					RouletteGridBlock.GridstateProperty gridstate = state.getValue(RouletteGridBlock.GRIDSTATE);
					boolean alreadyMined = gridstate == RouletteGridBlock.GridstateProperty.MINED_NONE
							|| gridstate == RouletteGridBlock.GridstateProperty.MINED_TNT
							|| gridstate == RouletteGridBlock.GridstateProperty.MINED_POWERUP;
					if (alreadyMined) {
						return;
					}
				}

				switch (message.actionType()) {
					case "placetnt" -> {
						if (state.is(MinigamesModBlocks.ROULETTE_GRID.get())) {
							level.setBlock(pos, state.setValue(RouletteGridBlock.GRIDSTATE, RouletteGridBlock.GridstateProperty.TNT), 3);
							PacketDistributor.sendToPlayer(player, new DisplayBlockOverlayMessage(pos, "tnt"));
							RouletteGridBlock.GridstateProperty gridstate = state.getValue(RouletteGridBlock.GRIDSTATE);
							if (gridstate != RouletteGridBlock.GridstateProperty.TNT) {
								level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("An extra TNT has been placed!").withColor(0xff0000), false);
								MinigamesModVariables.MapVariables.get(level).FoundTNT --;
							}
							else {
								level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("An extra TNT has been placed over an existing TNT!").withColor(0xffa0a0), false);
							}
						}

						PacketDistributor.sendToPlayer(player, new RtsCameraMessage(false));
						PacketDistributor.sendToPlayer(player, new OpenBlockPickerMessage("close"));

						for (ServerPlayer serverPlayer : level.getServer().getPlayerList().getPlayers()) {
							playSoundToPlayer(serverPlayer, serverPlayer.blockPosition(), "entity.tnt.primed", 0.5f, 2.0f);
						}					}
					case "jammer" -> {
						if (state.is(MinigamesModBlocks.ROULETTE_GRID.get())) {
							level.setBlock(pos, state.setValue(RouletteGridBlock.MISINFORMATION, true), 3);
						}

						PacketDistributor.sendToPlayer(player, new DisplayBlockOverlayMessage(pos, "misinformation"));
						PacketDistributor.sendToPlayer(player, new RtsCameraMessage(false));
						PacketDistributor.sendToPlayer(player, new OpenBlockPickerMessage("close"));

						level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("A block is now displaying misinformation").withColor(0xcc66ff), false);
						for (ServerPlayer serverPlayer : level.getServer().getPlayerList().getPlayers()) {
							playSoundToPlayer(serverPlayer, serverPlayer.blockPosition(), "item.mace.smash_air", 0.5f, 2.0f);
						}
					}
					case "metal_detector" -> {
						if (state.is(MinigamesModBlocks.ROULETTE_GRID.get())) {
							boolean isTnt = state.getValue(RouletteGridBlock.GRIDSTATE) == RouletteGridBlock.GridstateProperty.TNT;
							boolean misinfo = state.getValue(RouletteGridBlock.MISINFORMATION);
							if (isTnt ^ misinfo) {
								PacketDistributor.sendToPlayer(player, new DisplayBlockOverlayMessage(pos, "tnt"));
								playSoundToPlayer(player, pos, "block.note_block.bell", 0.6f, 2.0f);
							} else {
								PacketDistributor.sendToPlayer(player, new DisplayBlockOverlayMessage(pos, "confirmed"));
								playSoundToPlayer(player, pos, "block.note_block.bell", 0.6f, 0.6f);
							}
						}
						PacketDistributor.sendToPlayer(player, new RtsCameraMessage(false));
						PacketDistributor.sendToPlayer(player, new OpenBlockPickerMessage("close"));
					}
					default -> MinigamesMod.LOGGER.warn("Unknown BlockPickerActionMessage actionType: {}", message.actionType());
				}
			}).exceptionally(e -> {
				context.connection().disconnect(Component.literal(e.getMessage()));
				return null;
			});
		}
	}

	private static void playSoundToPlayer(ServerPlayer player, BlockPos pos, String soundId, float volume, float pitch) {
		var sound = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(soundId));
		if (sound != null) {
			player.connection.send(new ClientboundSoundPacket(
					BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
					SoundSource.NEUTRAL,
					pos.getX() + 0.5,
					pos.getY() + 0.5,
					pos.getZ() + 0.5,
					volume,
					pitch,
					player.level().getRandom().nextLong()
			));
		}
	}

	@SubscribeEvent
	public static void registerMessage(FMLCommonSetupEvent event) {
		MinigamesMod.addNetworkMessage(
				BlockPickerActionMessage.TYPE,
				BlockPickerActionMessage.STREAM_CODEC,
				BlockPickerActionMessage::handleData
		);
	}
}
