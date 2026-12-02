package net.mcreator.minigames.mixin;

import net.mcreator.minigames.client.EnemyInfoRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public abstract class AvatarRenderStateMixin implements EnemyInfoRenderState {
	@Unique
	private boolean minigames_showEnemyHp;
	@Unique
	private String minigames_enemyHpText = "";
	@Unique
	private boolean minigames_showEnemyHotbar;
	@Unique
	private int minigames_enemyHotbarSlots;
	@Unique
	private int minigames_enemySelectedSlot;
	@Unique
	private final ItemStackRenderState[] minigames_enemyHotbarItems = createItemStates();
	@Unique
	private final int[] minigames_enemyHotbarCounts = new int[9];
	@Unique
	@Nullable
	private Vec3 minigames_enemyInfoAttachment;

	@Unique
	private static ItemStackRenderState[] createItemStates() {
		ItemStackRenderState[] states = new ItemStackRenderState[9];
		for (int i = 0; i < states.length; i++) {
			states[i] = new ItemStackRenderState();
		}
		return states;
	}

	@Override
	public boolean minigames_showEnemyHp() {
		return this.minigames_showEnemyHp;
	}

	@Override
	public void minigames_setShowEnemyHp(boolean show) {
		this.minigames_showEnemyHp = show;
	}

	@Override
	public String minigames_enemyHpText() {
		return this.minigames_enemyHpText;
	}

	@Override
	public void minigames_setEnemyHpText(String text) {
		this.minigames_enemyHpText = text;
	}

	@Override
	public boolean minigames_showEnemyHotbar() {
		return this.minigames_showEnemyHotbar;
	}

	@Override
	public void minigames_setShowEnemyHotbar(boolean show) {
		this.minigames_showEnemyHotbar = show;
	}

	@Override
	public int minigames_enemyHotbarSlots() {
		return this.minigames_enemyHotbarSlots;
	}

	@Override
	public void minigames_setEnemyHotbarSlots(int slots) {
		this.minigames_enemyHotbarSlots = slots;
	}

	@Override
	public int minigames_enemySelectedSlot() {
		return this.minigames_enemySelectedSlot;
	}

	@Override
	public void minigames_setEnemySelectedSlot(int slot) {
		this.minigames_enemySelectedSlot = slot;
	}

	@Override
	public ItemStackRenderState[] minigames_enemyHotbarItems() {
		return this.minigames_enemyHotbarItems;
	}

	@Override
	public int[] minigames_enemyHotbarCounts() {
		return this.minigames_enemyHotbarCounts;
	}

	@Override
	@Nullable
	public Vec3 minigames_enemyInfoAttachment() {
		return this.minigames_enemyInfoAttachment;
	}

	@Override
	public void minigames_setEnemyInfoAttachment(@Nullable Vec3 attachment) {
		this.minigames_enemyInfoAttachment = attachment;
	}
}
