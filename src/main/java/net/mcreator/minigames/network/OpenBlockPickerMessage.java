package net.mcreator.minigames.network;

import net.mcreator.minigames.MinigamesMod;
import net.mcreator.minigames.client.gui.BlockPickerScreen;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber
public record OpenBlockPickerMessage(String actionType) implements CustomPacketPayload {
	public static final Type<OpenBlockPickerMessage> TYPE = new Type<>(
			Identifier.fromNamespaceAndPath(MinigamesMod.MODID, "open_block_picker")
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, OpenBlockPickerMessage> STREAM_CODEC = StreamCodec.of(
			(RegistryFriendlyByteBuf buffer, OpenBlockPickerMessage message) -> buffer.writeUtf(message.actionType()),
			(RegistryFriendlyByteBuf buffer) -> new OpenBlockPickerMessage(buffer.readUtf())
	);

	public static OpenBlockPickerMessage close() {
		return new OpenBlockPickerMessage("close");
	}

	@Override
	public Type<OpenBlockPickerMessage> type() {
		return TYPE;
	}

	public static void handleData(final OpenBlockPickerMessage message, final IPayloadContext context) {
		if (context.flow() == PacketFlow.CLIENTBOUND) {
			context.enqueueWork(() -> BlockPickerScreen.open(message.actionType()))
					.exceptionally(e -> {
						context.connection().disconnect(Component.literal(e.getMessage()));
						return null;
					});
		}
	}

	@SubscribeEvent
	public static void registerMessage(FMLCommonSetupEvent event) {
		MinigamesMod.addNetworkMessage(
				OpenBlockPickerMessage.TYPE,
				OpenBlockPickerMessage.STREAM_CODEC,
				OpenBlockPickerMessage::handleData
		);
	}
}
