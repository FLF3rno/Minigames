package net.mcreator.minigames.item;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.chat.Component;

import net.mcreator.minigames.procedures.ShieldRightclickedProcedure;

import java.util.function.Consumer;

public class ShieldTNTRouletteItem extends Item {
	public ShieldTNTRouletteItem(Item.Properties properties) {
		super(properties.rarity(Rarity.EPIC));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.minigames.shield_tnt_roulette.description_0"));
		componentConsumer.accept(Component.translatable("item.minigames.shield_tnt_roulette.description_1"));
		componentConsumer.accept(Component.translatable("item.minigames.shield_tnt_roulette.description_2"));
		componentConsumer.accept(Component.translatable("item.minigames.shield_tnt_roulette.description_3"));
		componentConsumer.accept(Component.translatable("item.minigames.shield_tnt_roulette.description_4"));
		componentConsumer.accept(Component.translatable("item.minigames.shield_tnt_roulette.description_5"));
		componentConsumer.accept(Component.translatable("item.minigames.shield_tnt_roulette.description_6"));
	}

	@Override
	public InteractionResult use(Level world, Player entity, InteractionHand hand) {
		InteractionResult ar = super.use(world, entity, hand);
		ShieldRightclickedProcedure.execute(world, entity.getX(), entity.getY(), entity.getZ(), entity, entity.getItemInHand(hand));
		return ar;
	}

	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
		return slotChanged && !oldStack.equals(newStack);
	}
}