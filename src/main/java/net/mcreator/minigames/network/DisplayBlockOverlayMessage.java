package net.mcreator.minigames.network;

import net.mcreator.minigames.procedures.DisplayBlockOverlayClientProcedure;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;

import net.mcreator.minigames.procedures.GrantTNTRoulettePickaxeProcedure;
import net.mcreator.minigames.MinigamesMod;

@EventBusSubscriber
public record DisplayBlockOverlayMessage(BlockPos pos, String overlayType) implements CustomPacketPayload {
	public static final Type<DisplayBlockOverlayMessage> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MinigamesMod.MODID, "display_block_overlay"));
	public static final StreamCodec<RegistryFriendlyByteBuf, DisplayBlockOverlayMessage> STREAM_CODEC = StreamCodec.of((RegistryFriendlyByteBuf buffer, DisplayBlockOverlayMessage message) -> {
		buffer.writeBlockPos(message.pos()); buffer.writeUtf(message.overlayType());
	}, (RegistryFriendlyByteBuf buffer) -> new DisplayBlockOverlayMessage(buffer.readBlockPos(), buffer.readUtf()));

	@Override
	public Type<DisplayBlockOverlayMessage> type() {
		return TYPE;
	}

	public static void handleData(final DisplayBlockOverlayMessage message, final IPayloadContext context) {
		if (context.flow() == PacketFlow.CLIENTBOUND) {
			context.enqueueWork(() -> {

                String overlayType = message.overlayType;

				DisplayBlockOverlayClientProcedure.execute(message.pos, overlayType);
			}).exceptionally(e -> {
				context.connection().disconnect(Component.literal(e.getMessage()));
				return null;
			});
		}
	}

	@SubscribeEvent
	public static void registerMessage(FMLCommonSetupEvent event) {
		MinigamesMod.addNetworkMessage(DisplayBlockOverlayMessage.TYPE, DisplayBlockOverlayMessage.STREAM_CODEC, DisplayBlockOverlayMessage::handleData);
	}
}