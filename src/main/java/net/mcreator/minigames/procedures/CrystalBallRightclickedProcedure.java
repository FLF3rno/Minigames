package net.mcreator.minigames.procedures;

import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;

import net.mcreator.minigames.network.MinigamesModVariables;
import net.mcreator.minigames.network.DisplayBlockOverlayMessage;

import java.util.ArrayList;

public class CrystalBallRightclickedProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
		if (entity == null)
			return;
		ArrayList<Object> blocks = new ArrayList<>();
		ArrayList<Object> blockstnt = new ArrayList<>();
		ArrayList<Object> blockspowerup = new ArrayList<>();
		Vec3 block = Vec3.ZERO;
		Vec3 blocktnt = Vec3.ZERO;
		Vec3 blockpowerup = Vec3.ZERO;
		if (TNTRouletteIsItYourTurnProcedure.execute(world, entity)) {
			for (int index = 0; index < (int) ((MinigamesModVariables.MapVariables.get(world).TNTRouletteGridHeight * MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength)); index++) {
				if ((getPropertyByName(
						(world.getBlockState(BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength))),
						"gridstate") instanceof EnumProperty _getep3
								? (world.getBlockState(BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength)))
										.getValue(_getep3).toString()
								: "")
						.equals("none")
						|| getPropertyByName(
								(world.getBlockState(BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength))),
								"misinformation") instanceof BooleanProperty _getbp7
								&& (world.getBlockState(BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength)))
										.getValue(_getbp7)) {
					blocks.add((new Vec3(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, (index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength))));
				}
				if ((getPropertyByName(
						(world.getBlockState(BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength))),
						"gridstate") instanceof EnumProperty _getep15
								? (world.getBlockState(BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength)))
										.getValue(_getep15).toString()
								: "")
						.equals("tnt")
						|| getPropertyByName(
								(world.getBlockState(BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength))),
								"misinformation") instanceof BooleanProperty _getbp19
								&& (world.getBlockState(BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength)))
										.getValue(_getbp19)) {
					blockstnt.add((new Vec3(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, (index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength))));
				}
				if ((getPropertyByName(
						(world.getBlockState(BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength))),
						"gridstate") instanceof EnumProperty _getep27
								? (world.getBlockState(BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength)))
										.getValue(_getep27).toString()
								: "")
						.equals("powerup")
						|| getPropertyByName(
								(world.getBlockState(BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength))),
								"misinformation") instanceof BooleanProperty _getbp31
								&& (world.getBlockState(BlockPos.containing(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength)))
										.getValue(_getbp31)) {
					blockspowerup.add((new Vec3(Math.floor(index / MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength), 80, (index % MinigamesModVariables.MapVariables.get(world).TNTRouletteGridLength))));
				}
			}
			if (!blocks.isEmpty()) {
				block = blocks.get(Mth.nextInt(RandomSource.create(), 0, (int) (blocks.size() - 1))) instanceof Vec3 _vector40 ? _vector40 : Vec3.ZERO;
			}
			if (!blockstnt.isEmpty()) {
				blocktnt = blockstnt.get(Mth.nextInt(RandomSource.create(), 0, (int) (blockstnt.size() - 1))) instanceof Vec3 _vector44 ? _vector44 : Vec3.ZERO;
			}
			if (!blockspowerup.isEmpty()) {
				blockpowerup = blockspowerup.get(Mth.nextInt(RandomSource.create(), 0, (int) (blockspowerup.size() - 1))) instanceof Vec3 _vector48 ? _vector48 : Vec3.ZERO;
			}
			if (entity instanceof ServerPlayer player) {
				PacketDistributor.sendToPlayer(player, new DisplayBlockOverlayMessage(BlockPos.containing(block), "crystal_ball"));
				PacketDistributor.sendToPlayer(player, new DisplayBlockOverlayMessage(BlockPos.containing(blocktnt), "crystal_ball"));
				PacketDistributor.sendToPlayer(player, new DisplayBlockOverlayMessage(BlockPos.containing(blockpowerup), "crystal_ball"));
			}
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.villager.work_cleric")), SoundSource.NEUTRAL, 1, 2);
				} else {
					_level.playLocalSound(x, y, z, BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.villager.work_cleric")), SoundSource.NEUTRAL, 1, 2, false);
				}
			}
			UsePowerupTNTRouletteProcedure.execute(entity, itemstack);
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