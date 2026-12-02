package net.mcreator.minigames.client;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public interface EnemyInfoRenderState {
	boolean minigames_showEnemyHp();

	void minigames_setShowEnemyHp(boolean show);

	String minigames_enemyHpText();

	void minigames_setEnemyHpText(String text);

	boolean minigames_showEnemyHotbar();

	void minigames_setShowEnemyHotbar(boolean show);

	int minigames_enemyHotbarSlots();

	void minigames_setEnemyHotbarSlots(int slots);

	int minigames_enemySelectedSlot();

	void minigames_setEnemySelectedSlot(int slot);

	ItemStackRenderState[] minigames_enemyHotbarItems();

	int[] minigames_enemyHotbarCounts();

	@Nullable
	Vec3 minigames_enemyInfoAttachment();

	void minigames_setEnemyInfoAttachment(@Nullable Vec3 attachment);
}
