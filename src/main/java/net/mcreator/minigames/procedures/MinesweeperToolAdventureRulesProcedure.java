package net.mcreator.minigames.procedures;

import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.capabilities.Capabilities;

import net.minecraft.advancements.predicates.BlockPredicate;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.AdventureModePredicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.mcreator.minigames.init.MinigamesModItems;
import net.mcreator.minigames.init.MinigamesModBlocks;
import net.mcreator.minigames.block.RouletteGridBlock;

import java.util.List;
import java.util.ArrayList;

public class MinesweeperToolAdventureRulesProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
		if (entity == null)
			return;
        if (!itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBooleanOr("adventurelogic", false)) {
            {
                final String _tagName = "adventurelogic";
                final boolean _tagValue = true;
                CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean(_tagName, _tagValue));
            }
            if (!world.isClientSide() && world.getServer() != null) {
                BlockPredicate nonePred = BlockPredicate.Builder.block().of(world.registryAccess().lookupOrThrow(Registries.BLOCK), MinigamesModBlocks.ROULETTE_GRID.get())
                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(RouletteGridBlock.GRIDSTATE, "none")).build();
                BlockPredicate tntPred = BlockPredicate.Builder.block().of(world.registryAccess().lookupOrThrow(Registries.BLOCK), MinigamesModBlocks.ROULETTE_GRID.get())
                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(RouletteGridBlock.GRIDSTATE, "tnt")).build();
                BlockPredicate powerupPred = BlockPredicate.Builder.block().of(world.registryAccess().lookupOrThrow(Registries.BLOCK), MinigamesModBlocks.ROULETTE_GRID.get())
                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(RouletteGridBlock.GRIDSTATE, "powerup")).build();
                AdventureModePredicate adventureModePredicate = new AdventureModePredicate(List.of(nonePred, tntPred, powerupPred));
				itemstack.set(DataComponents.CAN_BREAK, adventureModePredicate);
				itemstack.set(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.CAN_BREAK, true));

            }
        }
    }
}