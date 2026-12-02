package net.mcreator.minigames.network;

import net.mcreator.minigames.MinigamesMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber
public class EnemyHotbarSync {
	private static final int HOTBAR_SIZE = 9;
	private static final Map<UUID, HotbarSnapshot> LAST_SENT = new ConcurrentHashMap<>();
	private static final Map<Integer, HotbarSnapshot> CLIENT_HOTBARS = new ConcurrentHashMap<>();

	@SubscribeEvent
	public static void init(FMLCommonSetupEvent event) {
		MinigamesMod.addNetworkMessage(EnemyHotbarSyncMessage.TYPE, EnemyHotbarSyncMessage.STREAM_CODEC, EnemyHotbarSyncMessage::handleData);
	}

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer player)) {
			return;
		}
		HotbarSnapshot current = capture(player);
		HotbarSnapshot previous = LAST_SENT.get(player.getUUID());
		if (previous == null || !snapshotsEqual(previous, current)) {
			LAST_SENT.put(player.getUUID(), current);
			PacketDistributor.sendToPlayersInDimension(player.level(), new EnemyHotbarSyncMessage(player.getId(), current.selectedSlot(), current.items()));
		}
	}

	@SubscribeEvent
	public static void onStartTracking(PlayerEvent.StartTracking event) {
		if (event.getEntity() instanceof ServerPlayer tracker && event.getTarget() instanceof ServerPlayer target) {
			HotbarSnapshot current = capture(target);
			PacketDistributor.sendToPlayer(tracker, new EnemyHotbarSyncMessage(target.getId(), current.selectedSlot(), current.items()));
		}
	}

	@SubscribeEvent
	public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
		LAST_SENT.remove(event.getEntity().getUUID());
	}

	private static HotbarSnapshot capture(ServerPlayer player) {
		Inventory inv = player.getInventory();
		List<ItemStack> items = new ArrayList<>(HOTBAR_SIZE);
		for (int i = 0; i < HOTBAR_SIZE; i++) {
			items.add(inv.getItem(i).copy());
		}
		return new HotbarSnapshot(inv.getSelectedSlot(), items);
	}

	private static boolean snapshotsEqual(HotbarSnapshot a, HotbarSnapshot b) {
		if (a.selectedSlot() != b.selectedSlot() || a.items().size() != b.items().size()) {
			return false;
		}
		for (int i = 0; i < a.items().size(); i++) {
			if (!ItemStack.matches(a.items().get(i), b.items().get(i))) {
				return false;
			}
		}
		return true;
	}

	public static HotbarSnapshot get(Player player) {
		if (player == null) {
			return null;
		}
		return CLIENT_HOTBARS.get(player.getId());
	}

	public record HotbarSnapshot(int selectedSlot, List<ItemStack> items) {
	}

	public record EnemyHotbarSyncMessage(int entityId, int selectedSlot, List<ItemStack> items) implements CustomPacketPayload {
		public static final Type<EnemyHotbarSyncMessage> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MinigamesMod.MODID, "enemy_hotbar_sync"));

		public static final StreamCodec<RegistryFriendlyByteBuf, EnemyHotbarSyncMessage> STREAM_CODEC = StreamCodec.of(
			(RegistryFriendlyByteBuf buffer, EnemyHotbarSyncMessage message) -> {
				buffer.writeInt(message.entityId());
				buffer.writeVarInt(message.selectedSlot());
				buffer.writeVarInt(message.items().size());
				for (ItemStack stack : message.items()) {
					ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, stack);
				}
			},
			(RegistryFriendlyByteBuf buffer) -> {
				int entityId = buffer.readInt();
				int selectedSlot = buffer.readVarInt();
				int size = Math.min(HOTBAR_SIZE, buffer.readVarInt());
				List<ItemStack> items = new ArrayList<>(size);
				for (int i = 0; i < size; i++) {
					items.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer));
				}
				return new EnemyHotbarSyncMessage(entityId, selectedSlot, items);
			}
		);

		@Override
		public Type<EnemyHotbarSyncMessage> type() {
			return TYPE;
		}

		public static void handleData(final EnemyHotbarSyncMessage message, final IPayloadContext context) {
			if (context.flow() == PacketFlow.CLIENTBOUND) {
				context.enqueueWork(() -> CLIENT_HOTBARS.put(message.entityId(), new HotbarSnapshot(message.selectedSlot(), message.items())));
			}
		}
	}
}
