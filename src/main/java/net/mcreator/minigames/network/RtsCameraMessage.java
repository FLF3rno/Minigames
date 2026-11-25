package net.mcreator.minigames.network;

import net.mcreator.minigames.MinigamesMod;
import net.mcreator.minigames.client.RtsCameraController;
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
public record RtsCameraMessage(
		int mode,
		double focusX,
		double focusY,
		double focusZ,
		float yaw,
		float pitch,
		double distance
) implements CustomPacketPayload {
	public static final int MODE_DISABLE = 0;
	public static final int MODE_ROULETTE_GRID = 1;
	public static final int MODE_FIXED_TARGET = 2;
	public static final int MODE_FOLLOW_PLAYER = 3;

	public static final Type<RtsCameraMessage> TYPE = new Type<>(
			Identifier.fromNamespaceAndPath(MinigamesMod.MODID, "rts_camera")
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, RtsCameraMessage> STREAM_CODEC = StreamCodec.of(
			(RegistryFriendlyByteBuf buffer, RtsCameraMessage msg) -> {
				buffer.writeInt(msg.mode());
				buffer.writeDouble(msg.focusX());
				buffer.writeDouble(msg.focusY());
				buffer.writeDouble(msg.focusZ());
				buffer.writeFloat(msg.yaw());
				buffer.writeFloat(msg.pitch());
				buffer.writeDouble(msg.distance());
			},
			(RegistryFriendlyByteBuf buffer) -> new RtsCameraMessage(
					buffer.readInt(),
					buffer.readDouble(),
					buffer.readDouble(),
					buffer.readDouble(),
					buffer.readFloat(),
					buffer.readFloat(),
					buffer.readDouble()
			)
	);

	public RtsCameraMessage(boolean enable) {
		this(
				enable ? MODE_ROULETTE_GRID : MODE_DISABLE,
				0.0, 81.0, 0.0,
				RtsCameraController.DEFAULT_YAW,
				RtsCameraController.DEFAULT_PITCH,
				RtsCameraController.DEFAULT_DISTANCE
		);
	}

	public static RtsCameraMessage enableRouletteGrid() {
		return new RtsCameraMessage(true);
	}

	public static RtsCameraMessage disable() {
		return new RtsCameraMessage(false);
	}

	public static RtsCameraMessage enableAt(double focusX, double focusY, double focusZ, float yaw, float pitch, double distance) {
		return new RtsCameraMessage(MODE_FIXED_TARGET, focusX, focusY, focusZ, yaw, pitch, distance);
	}

	public static RtsCameraMessage enableAbovePlayer(float yaw, float pitch, double distance) {
		return new RtsCameraMessage(MODE_FOLLOW_PLAYER, 0.0, 0.0, 0.0, yaw, pitch, distance);
	}

	@Override
	public Type<RtsCameraMessage> type() {
		return TYPE;
	}

	public static void handleData(final RtsCameraMessage message, final IPayloadContext context) {
		if (context.flow() == PacketFlow.CLIENTBOUND) {
			context.enqueueWork(() -> {
				switch (message.mode()) {
					case MODE_DISABLE -> RtsCameraController.disable();
					case MODE_ROULETTE_GRID -> RtsCameraController.enableForRouletteGrid();
					case MODE_FIXED_TARGET -> RtsCameraController.enableAt(
							message.focusX(), message.focusY(), message.focusZ(),
							message.yaw(), message.pitch(), message.distance()
					);
					case MODE_FOLLOW_PLAYER -> RtsCameraController.enableAbovePlayer(
							message.yaw(), message.pitch(), message.distance()
					);
				}
			}).exceptionally(e -> {
				context.connection().disconnect(Component.literal(e.getMessage()));
				return null;
			});
		}
	}

	@SubscribeEvent
	public static void registerMessage(FMLCommonSetupEvent event) {
		MinigamesMod.addNetworkMessage(
				RtsCameraMessage.TYPE,
				RtsCameraMessage.STREAM_CODEC,
				RtsCameraMessage::handleData
		);
	}
}
