package net.mcreator.minigames.procedures;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;

import net.mcreator.minigames.network.MinigamesModVariables;

import java.util.Optional;
import java.util.ArrayList;

public class StartTNTRouletteProcedure {
	public static void execute(LevelAccessor world) {
		double tnts = 0;
		double GridHeight = 0;
		double GridLenght = 0;
		double specials = 0;
		double powerup = 0;
		double rng = 0;
		double placed = 0;
		double row = 0;
		double column = 0;
		double currentID = 0;
		if (world instanceof ServerLevel _origLevel) {
			LevelAccessor _switchworld3 = _origLevel.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse("minigames:tnt_roulette_dimension")));
			if (_switchworld3 != null) {
				worldSwitch3(_switchworld3);
			}
		}
		MinigamesModVariables.MapVariables.get(world).TNTRouletteTurnOrder.clear();
		MinigamesModVariables.MapVariables.get(world).removeEffects = true;
		MinigamesModVariables.MapVariables.get(world).markSyncDirty();
		if (!world.isClientSide() && world.getServer() != null) {
			for (Entity entityiterator : new ArrayList<>(world.getServer().getPlayerList().getPlayers())) {
				{
					MinigamesModVariables.PlayerVariables _vars = entityiterator.getData(MinigamesModVariables.PLAYER_VARIABLES);
					_vars.disableF3 = true;
					_vars.showOnlyHearts = true;
					_vars.markSyncDirty();
				}
				MinigamesModVariables.MapVariables.get(world).TNTRouletteTurnOrder.add((entityiterator.getStringUUID()));
				MinigamesModVariables.MapVariables.get(world).markSyncDirty();
				AddEveryPlayerToSeeHPProcedure.execute(world, entityiterator);
				if (entityiterator instanceof Player _player)
					_player.getInventory().clearContent();
				if (entityiterator instanceof ServerPlayer _player)
					_player.setGameMode(GameType.ADVENTURE);
				if (entityiterator instanceof LivingEntity _livingEntity9 && _livingEntity9.getAttributes().hasAttribute(Attributes.MAX_HEALTH))
					_livingEntity9.getAttribute(Attributes.MAX_HEALTH).setBaseValue((MinigamesModVariables.MapVariables.get(world).TNTRouletteHearts * 2));
				{
					MinigamesModVariables.PlayerVariables _vars = entityiterator.getData(MinigamesModVariables.PLAYER_VARIABLES);
					_vars.playerSlots = 1;
					_vars.markSyncDirty();
				}
				if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
					_entity.addEffect(new MobEffectInstance(MobEffects.SATURATION, 6666, 5, false, false));
				if (entityiterator instanceof LivingEntity _entity) {
					AttributeModifier modifier = new AttributeModifier(Identifier.parse("minigames:tntroulette"), (-1), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
					if (!_entity.getAttribute(Attributes.ENTITY_INTERACTION_RANGE).hasModifier(modifier.id())) {
						_entity.getAttribute(Attributes.ENTITY_INTERACTION_RANGE).addPermanentModifier(modifier);
					}
				}
				if (entityiterator instanceof LivingEntity living)
					living.heal(10);
			}
		}
		java.util.Collections.shuffle(MinigamesModVariables.MapVariables.get(world).TNTRouletteTurnOrder);
		MinigamesModVariables.MapVariables.get(world).minimap = false;
		MinigamesModVariables.MapVariables.get(world).waypoints = false;
		MinigamesModVariables.MapVariables.get(world).markSyncDirty();
		MinigamesModVariables.MapVariables.get(world).TNTRouletteGrid.clear();
		if (world instanceof ServerLevel _serverLevel)
			_serverLevel.getGameRules().set(GameRules.PVP, false, world.getServer());
		if (world instanceof ServerLevel _serverLevel)
			_serverLevel.getGameRules().set(GameRules.NATURAL_HEALTH_REGENERATION, false, world.getServer());
		if (world instanceof ServerLevel _serverLevel)
			_serverLevel.getGameRules().set(GameRules.FALL_DAMAGE, false, world.getServer());
		if (world instanceof ServerLevel _serverLevel)
			_serverLevel.getGameRules().set(GameRules.ADVANCE_TIME, false, world.getServer());
		MinigamesModVariables.MapVariables.get(world).playingTNTRoulette = true;
		MinigamesModVariables.MapVariables.get(world).TNTRouletteTurn = 0;
		MinigamesModVariables.MapVariables.get(world).markSyncDirty();
		TeleportToTNTRouletteProcedure.execute(world);
		GrantTNTRoulettePickaxeProcedure.execute(world);
		if (world instanceof ServerLevel _level) {
			ServerClockManager _clockManager = _level.getServer().clockManager();
			Optional<Holder<WorldClock>> _clock = _level.dimensionType().defaultClock();
			if (_clock.isPresent())
				_clockManager.setTotalTicks(_clock.get(), 6000);
		}
	}

	private static void worldSwitch3(LevelAccessor world) {
		if (!((world.getBlockState(new BlockPos(6, 64, -3))).getBlock() == Blocks.STONE)) {
			if (world instanceof ServerLevel _serverworld) {
				StructureTemplate template = _serverworld.getStructureTemplateManager().getOrCreate(Identifier.fromNamespaceAndPath("minigames", "tnt_roulette_cave"));
				if (template != null) {
					template.placeInWorld(_serverworld, new BlockPos(-47, 53, -54), new BlockPos(-47, 53, -54), new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setIgnoreEntities(false), _serverworld.getRandom(), 3);
				}
			}
		}
	}
}