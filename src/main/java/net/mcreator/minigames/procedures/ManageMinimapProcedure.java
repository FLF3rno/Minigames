package net.mcreator.minigames.procedures;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.Event;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import net.mcreator.minigames.network.MinigamesModVariables;

import javax.annotation.Nullable;

@EventBusSubscriber
public class ManageMinimapProcedure {
	private static final Identifier NO_MINIMAP_ID = Identifier.parse("xaerominimap:no_minimap");
	private static final Identifier NO_WORLD_MAP_ID = Identifier.parse("xaeroworldmap:no_world_map");

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event) {
		execute(event, event.getEntity().level(), event.getEntity());
	}

	public static void execute(LevelAccessor world, Entity entity) {
		execute(null, world, entity);
	}

	private static void execute(@Nullable Event event, LevelAccessor world, Entity entity) {
		if (!(entity instanceof LivingEntity living) || living.level().isClientSide())
			return;
		boolean allowMinimap = MinigamesModVariables.MapVariables.get(world).minimap;
		syncEffect(living, NO_MINIMAP_ID, !allowMinimap);
		syncEffect(living, NO_WORLD_MAP_ID, !allowMinimap);
	}

	private static void syncEffect(LivingEntity living, Identifier effectId, boolean shouldHave) {
		Holder<MobEffect> holder = BuiltInRegistries.MOB_EFFECT.get(effectId).orElse(null);
		if (holder == null)
			return;
		boolean has = living.hasEffect(holder);
		if (shouldHave && !has) {
			living.addEffect(new MobEffectInstance(holder, MobEffectInstance.INFINITE_DURATION, 1, false, false, false));
		} else if (!shouldHave && has) {
			living.removeEffect(holder);
		}
	}
}