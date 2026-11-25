package net.mcreator.minigames.procedures;

import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.Event;

import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;

import net.mcreator.minigames.network.MinigamesModVariables;
import net.mcreator.minigames.init.MinigamesModItems;
import net.mcreator.minigames.init.MinigamesModBlocks;

import javax.annotation.Nullable;

@EventBusSubscriber
public class RouletteGridDestroyedProcedure {
	@SubscribeEvent
	public static void onBlockBreak(BreakBlockEvent event) {
		execute(event, event.getLevel(), event.getPos().getX(), event.getPos().getY(), event.getPos().getZ(), event.getState(), event.getPlayer());
	}

	public static void execute(LevelAccessor world, double x, double y, double z, BlockState blockstate, Entity entity) {
		execute(null, world, x, y, z, blockstate, entity);
	}

	private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, BlockState blockstate, Entity entity) {
		if (entity == null)
			return;
		if (MinigamesModVariables.MapVariables.get(world).playingTNTRoulette) {
			if (blockstate.getBlock() == MinigamesModBlocks.ROULETTE_GRID.get()) {
				if (TNTRouletteIsItYourTurnProcedure.execute(world, entity)) {
					if ((getPropertyByName(blockstate, "gridstate") instanceof EnumProperty _getep3 ? blockstate.getValue(_getep3).toString() : "").equals("none")) {
						world.setBlock(BlockPos.containing(x, y, z), MinigamesModBlocks.ROULETTE_GRID.get().defaultBlockState(), 3);
						{
							String _value = "mined_none";
							BlockPos _pos = BlockPos.containing(x, y, z);
							BlockState _bs = world.getBlockState(_pos);
							if (_bs.getBlock().getStateDefinition().getProperty("gridstate") instanceof EnumProperty _enumProp && _enumProp.getValue(_value).isPresent())
								world.setBlock(_pos, _bs.setValue(_enumProp, (Enum) _enumProp.getValue(_value).get()), 3);
						}
						if (!world.isClientSide()) {
							if (world instanceof Level _level) {
								if (!_level.isClientSide()) {
									_level.playSound(null, BlockPos.containing(x, y, z), BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("block.note_block.pling")), SoundSource.BLOCKS, (float) 0.8, 1);
								} else {
									_level.playLocalSound(x, y, z, BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("block.note_block.pling")), SoundSource.BLOCKS, (float) 0.8, 1, false);
								}
							}
						}
						GivePowerupTNTRouletteProcedure.execute(world, entity, 1);
						if (entity.getPersistentData().getBooleanOr("tntrebound", false)) {
							entity.getPersistentData().putBoolean("tntrebound", false);
							{
								Entity _ent = entity;
								if (_ent.level() instanceof ServerLevel _serverLevel) {
									_ent.hurtServer(_serverLevel, new DamageSource(world.holderOrThrow(DamageTypes.GENERIC)), 2);
								}
							}
						}
						if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == MinigamesModItems.MINESWEEPER.get()) {
							MinesweeperMinesProcedure.execute(world, x, y, z, blockstate, entity);
						}
					} else if ((getPropertyByName(blockstate, "gridstate") instanceof EnumProperty _getep15 ? blockstate.getValue(_getep15).toString() : "").equals("tnt")) {
						world.setBlock(BlockPos.containing(x, y, z), MinigamesModBlocks.ROULETTE_GRID.get().defaultBlockState(), 3);
						{
							String _value = "mined_tnt";
							BlockPos _pos = BlockPos.containing(x, y, z);
							BlockState _bs = world.getBlockState(_pos);
							if (_bs.getBlock().getStateDefinition().getProperty("gridstate") instanceof EnumProperty _enumProp && _enumProp.getValue(_value).isPresent())
								world.setBlock(_pos, _bs.setValue(_enumProp, (Enum) _enumProp.getValue(_value).get()), 3);
						}
						if (!world.isClientSide()) {
							if (world instanceof Level _level) {
								if (!_level.isClientSide()) {
									_level.playSound(null, BlockPos.containing(x, y, z), BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.generic.explode")), SoundSource.BLOCKS, (float) 0.8, 2);
								} else {
									_level.playLocalSound(x, y, z, BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.generic.explode")), SoundSource.BLOCKS, (float) 0.8, 2, false);
								}
							}
						}
						if (entity.getPersistentData().getBooleanOr("tntrebound", false)) {
							entity.getPersistentData().putBoolean("tntrebound", false);
							if (((java.util.function.Function<Entity, Entity>) _excluded -> {
								java.util.List<? extends net.minecraft.world.entity.player.Player> _players = (world.getServer() != null ? world.getServer().getPlayerList().getPlayers() : world.players()).stream().filter(_p -> _p != _excluded)
										.toList();
								return _players.isEmpty() ? null : (Entity) _players.get(world.getRandom().nextInt(_players.size()));
							}).apply(entity) != null) {
								{
									Entity _ent = ((java.util.function.Function<Entity, Entity>) _excluded -> {
										java.util.List<? extends net.minecraft.world.entity.player.Player> _players = (world.getServer() != null ? world.getServer().getPlayerList().getPlayers() : world.players()).stream()
												.filter(_p -> _p != _excluded).toList();
										return _players.isEmpty() ? null : (Entity) _players.get(world.getRandom().nextInt(_players.size()));
									}).apply(entity);
									if (_ent.level() instanceof ServerLevel _serverLevel) {
										_ent.hurtServer(_serverLevel, new DamageSource(world.holderOrThrow(DamageTypes.GENERIC)), 2);
									}
								}
							}
						} else {
							{
								Entity _ent = entity;
								if (_ent.level() instanceof ServerLevel _serverLevel) {
									_ent.hurtServer(_serverLevel, new DamageSource(world.holderOrThrow(DamageTypes.GENERIC)), 2);
								}
							}
						}
						MinigamesModVariables.MapVariables.get(world).FoundTNT = 1 + MinigamesModVariables.MapVariables.get(world).FoundTNT;
						MinigamesModVariables.MapVariables.get(world).markSyncDirty();
					} else if ((getPropertyByName(blockstate, "gridstate") instanceof EnumProperty _getep29 ? blockstate.getValue(_getep29).toString() : "").equals("powerup")) {
						world.setBlock(BlockPos.containing(x, y, z), MinigamesModBlocks.ROULETTE_GRID.get().defaultBlockState(), 3);
						{
							String _value = "mined_powerup";
							BlockPos _pos = BlockPos.containing(x, y, z);
							BlockState _bs = world.getBlockState(_pos);
							if (_bs.getBlock().getStateDefinition().getProperty("gridstate") instanceof EnumProperty _enumProp && _enumProp.getValue(_value).isPresent())
								world.setBlock(_pos, _bs.setValue(_enumProp, (Enum) _enumProp.getValue(_value).get()), 3);
						}
						if (!world.isClientSide()) {
							if (world instanceof Level _level) {
								if (!_level.isClientSide()) {
									_level.playSound(null, BlockPos.containing(x, y, z), BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("block.amethyst_block.chime")), SoundSource.BLOCKS, (float) 0.8, 1);
								} else {
									_level.playLocalSound(x, y, z, BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("block.amethyst_block.chime")), SoundSource.BLOCKS, (float) 0.8, 1, false);
								}
							}
						}
						GivePowerupTNTRouletteProcedure.execute(world, entity, MinigamesModVariables.MapVariables.get(world).TNTRoulettePowerupRequiredProgress);
						if (entity.getPersistentData().getBooleanOr("tntrebound", false)) {
							entity.getPersistentData().putBoolean("tntrebound", false);
							{
								Entity _ent = entity;
								if (_ent.level() instanceof ServerLevel _serverLevel) {
									_ent.hurtServer(_serverLevel, new DamageSource(world.holderOrThrow(DamageTypes.GENERIC)), 2);
								}
							}
						}
						if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == MinigamesModItems.MINESWEEPER.get()) {
							MinesweeperMinesProcedure.execute(world, x, y, z, blockstate, entity);
						}
					}
					if (MinigamesModVariables.MapVariables.get(world).FoundTNT == MinigamesModVariables.MapVariables.get(world).TNTamountTNTRoulette) {
						PlaceTNTRouletteGridProcedure.execute(world);
					}
					NextTurnTNTRouletteProcedure.execute(world);
				} else {
					if (event instanceof ICancellableEvent _cancellable) {
						_cancellable.setCanceled(true);
					}
				}
			}
		}
	}

	private static Property<?> getPropertyByName(BlockState state, String name) {
		for (Property<?> property : state.getProperties()) {
			if (property.getName().equals(name)) {
				return property;
			}
		}
		return null;
	}
}