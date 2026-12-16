package net.mcreator.minigames.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mcreator.minigames.client.EnemyInfoRenderState;
import net.mcreator.minigames.network.EnemyHotbarSync;
import net.mcreator.minigames.network.MinigamesModVariables;
import net.mcreator.minigames.network.TeammateHealthSync;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Locale;

@Mixin(AvatarRenderer.class)
public abstract class EnemyInfoRendererMixin<AvatarlikeEntity extends Avatar & ClientAvatarEntity>
		extends LivingEntityRenderer<AvatarlikeEntity, AvatarRenderState, PlayerModel> {

	protected EnemyInfoRendererMixin(EntityRendererProvider.Context context, PlayerModel model, float shadowRadius) {
		super(context, model, shadowRadius);
	}

	@Unique
	private static final Identifier HEART_CONTAINER_SPRITE = Identifier.withDefaultNamespace("hud/heart/container");
	@Unique
	private static final Identifier HEART_FULL_SPRITE = Identifier.withDefaultNamespace("hud/heart/full");

	@Unique
	private static void minigames$submitSpriteQuad(
			SubmitNodeCollector submitNodeCollector,
			PoseStack poseStack,
			RenderType renderType,
			TextureAtlasSprite sprite,
			float x0,
			float y0,
			float x1,
			float y1,
			float z,
			int light
	) {
		float u0 = sprite.getU0();
		float u1 = sprite.getU1();
		float v0 = sprite.getV0();
		float v1 = sprite.getV1();
		submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
			buffer.addVertex(pose, x0, y0, z).setColor(0xFFFFFFFF).setUv(u0, v0).setLight(light);
			buffer.addVertex(pose, x0, y1, z).setColor(0xFFFFFFFF).setUv(u0, v1).setLight(light);
			buffer.addVertex(pose, x1, y1, z).setColor(0xFFFFFFFF).setUv(u1, v1).setLight(light);
			buffer.addVertex(pose, x1, y0, z).setColor(0xFFFFFFFF).setUv(u1, v0).setLight(light);
		});
	}

	@Unique
	private static boolean minigames$containsPlayer(List<Object> list, Player target) {
		if (list == null || list.isEmpty()) {
			return false;
		}
		String uuidStr = target.getStringUUID();
		for (Object entry : list) {
			if (entry != null && (entry.equals(uuidStr) || entry.equals(target.getUUID()))) {
				return true;
			}
		}
		return false;
	}

	@Unique
	private static String minigames$formatHp(float hp) {
		if (hp < 0.0F) {
			hp = 0.0F;
		}
		int rounded = Math.round(hp);
		if (Math.abs(hp - rounded) < 0.05F) {
			return Integer.toString(rounded);
		}
		return String.format(Locale.ROOT, "%.1f", hp);
	}

	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void minigames$extractEnemyInfo(AvatarlikeEntity entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
		if (!(state instanceof EnemyInfoRenderState infoState)) {
			return;
		}
		infoState.minigames_setShowEnemyHp(false);
		infoState.minigames_setShowEnemyHotbar(false);
		infoState.minigames_setEnemyInfoAttachment(null);

		if (!(entity instanceof Player target)) {
			return;
		}
		Player viewer = Minecraft.getInstance().player;
		if (viewer == null || target == viewer || Minecraft.getInstance().gui.hud.isHidden() || target.isSpectator() || target.getData(MinigamesModVariables.PLAYER_VARIABLES).spectative) {
			return;
		}

		MinigamesModVariables.PlayerVariables viewerVars = viewer.getData(MinigamesModVariables.PLAYER_VARIABLES);
		boolean showHp = minigames$containsPlayer(viewerVars.seeEnemyHP, target);
		boolean showHotbar = minigames$containsPlayer(viewerVars.seeEnemyHotbar, target);

		if (!showHp && !showHotbar) {
			return;
		}

		Vec3 attachment = state.nameTagAttachment;
		if (attachment == null) {
			attachment = entity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, entity.getYRot(partialTicks));
		}
		if (attachment == null) {
			attachment = new Vec3(0.0, entity.getBbHeight(), 0.0);
		}
		infoState.minigames_setEnemyInfoAttachment(attachment);

		if (showHp) {
			float hp = TeammateHealthSync.get(target).map(TeammateHealthSync.HealthSnapshot::health).orElse(target.getHealth());
			infoState.minigames_setShowEnemyHp(true);
			infoState.minigames_setEnemyHpText(minigames$formatHp(hp));
		}

		if (showHotbar) {
			int slotCount = Math.max(0, Math.min(9, (int) target.getData(MinigamesModVariables.PLAYER_VARIABLES).playerSlots));
			infoState.minigames_setShowEnemyHotbar(slotCount > 0);
			infoState.minigames_setEnemyHotbarSlots(slotCount);
			if (slotCount > 0) {
				EnemyHotbarSync.HotbarSnapshot snapshot = EnemyHotbarSync.get(target);
				int selected = snapshot != null ? snapshot.selectedSlot() : target.getInventory().getSelectedSlot();
				infoState.minigames_setEnemySelectedSlot(Math.max(0, Math.min(8, selected)));

				ItemStackRenderState[] itemStates = infoState.minigames_enemyHotbarItems();
				int[] counts = infoState.minigames_enemyHotbarCounts();
				for (int i = 0; i < slotCount; i++) {
					ItemStack stack = (snapshot != null && i < snapshot.items().size())
							? snapshot.items().get(i)
							: target.getInventory().getItem(i);
					itemStates[i].clear();
					counts[i] = 0;
					if (!stack.isEmpty()) {
						this.itemModelResolver.updateForLiving(itemStates[i], stack, ItemDisplayContext.GUI, entity);
						counts[i] = stack.getCount();
					}
				}
			}
		}
	}

	@Inject(
			method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
			at = @At("TAIL")
	)
	private void minigames$submitEnemyInfo(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo ci) {
		if (!(state instanceof EnemyInfoRenderState infoState)) {
			return;
		}
		boolean showHp = infoState.minigames_showEnemyHp();
		boolean showHotbar = infoState.minigames_showEnemyHotbar() && infoState.minigames_enemyHotbarSlots() > 0;
		if (!showHp && !showHotbar) {
			return;
		}
		Vec3 attachment = infoState.minigames_enemyInfoAttachment();
		if (attachment == null) {
			return;
		}

		Minecraft mc = Minecraft.getInstance();
		Font font = mc.font;
		int light = LightCoordsUtil.lightCoordsWithEmission(state.lightCoords, 2);

		poseStack.pushPose();
		poseStack.translate(attachment.x, attachment.y + 0.5, attachment.z);
		poseStack.rotate(camera.orientation);
		poseStack.scale(0.025F, -0.025F, 0.025F);

		float offset = state.showExtraEars ? -10.0F : 0.0F;
		float topOfNameTagY = (state.nameTag != null ? offset - 2.0F : 9.0F) - (state.scoreText != null ? 9.0F * 1.15F : 0.0F);
		float currentBottomY = topOfNameTagY - 2.0F;

		if (showHotbar) {
			int slotCount = infoState.minigames_enemyHotbarSlots();
			int selectedSlot = infoState.minigames_enemySelectedSlot();
			float slotSize = 18.0F;
			float hotbarWidth = slotCount * slotSize;
			float startX = -hotbarWidth / 2.0F;
			float hotbarTopY = currentBottomY - slotSize;

			//background
			submitNodeCollector.submitTextBackground(poseStack, startX, hotbarTopY, startX + hotbarWidth, currentBottomY, 0x66000000, Font.DisplayMode.NORMAL, light);


			poseStack.pushPose();
			poseStack.translate(0.0F, 0.0F, 0.05F);
			ItemStackRenderState[] itemStates = infoState.minigames_enemyHotbarItems();
			int[] counts = infoState.minigames_enemyHotbarCounts();
			for (int i = 0; i < slotCount; i++) {
				float sx = startX + i * slotSize;
				if (i == selectedSlot) {
					submitNodeCollector.submitTextBackground(poseStack, sx + 1.0F, hotbarTopY + 1.0F, sx + slotSize - 1.0F, currentBottomY - 1.0F, 0x44FFFFFF, Font.DisplayMode.NORMAL, light);
					submitNodeCollector.submitTextBackground(poseStack, sx, hotbarTopY, sx + slotSize, hotbarTopY + 1.0F, 0xFFFFFFFF, Font.DisplayMode.NORMAL, light);
					submitNodeCollector.submitTextBackground(poseStack, sx, currentBottomY - 1.0F, sx + slotSize, currentBottomY, 0xFFFFFFFF, Font.DisplayMode.NORMAL, light);
					submitNodeCollector.submitTextBackground(poseStack, sx, hotbarTopY + 1.0F, sx + 1.0F, currentBottomY - 1.0F, 0xFFFFFFFF, Font.DisplayMode.NORMAL, light);
					submitNodeCollector.submitTextBackground(poseStack, sx + slotSize - 1.0F, hotbarTopY + 1.0F, sx + slotSize, currentBottomY - 1.0F, 0xFFFFFFFF, Font.DisplayMode.NORMAL, light);
				} else {
					submitNodeCollector.submitTextBackground(poseStack, sx + 1.0F, hotbarTopY + 1.0F, sx + slotSize - 1.0F, currentBottomY - 1.0F, 0x33000000, Font.DisplayMode.NORMAL, light);
				}

				if (!itemStates[i].isEmpty()) {
					poseStack.pushPose();
					poseStack.translate(sx + 9.0F, hotbarTopY + 9.0F, 1.0F);
					poseStack.scale(16.0F, -16.0F, 0.05F);
					itemStates[i].submit(poseStack, submitNodeCollector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
					poseStack.popPose();


					if (counts[i] > 1) {
						String countStr = Integer.toString(counts[i]);
						FormattedCharSequence countSeq = Component.literal(countStr).getVisualOrderText();
						float countScale = 0.7F;
						poseStack.pushPose();
						poseStack.translate(sx + 16.5F, currentBottomY - 1.5F, 2.0F);
						poseStack.scale(countScale, countScale, 1.0F);
						submitNodeCollector.submitText(poseStack, -font.width(countSeq), -9.0F, countSeq, true, Font.DisplayMode.NORMAL, LightCoordsUtil.FULL_BRIGHT, 0xFFFFFFFF, 0, 0);
						poseStack.popPose();
					}
				}

			}
			poseStack.popPose();

			currentBottomY = hotbarTopY - 2.0F;
		}

		if (showHp) {
			FormattedCharSequence hpSeq = Component.literal(infoState.minigames_enemyHpText()).getVisualOrderText();
			float heartSize = 9.0F;
			float gap = 2.0F;
			float textWidth = font.width(hpSeq);
			float totalWidth = heartSize + gap + textWidth;
			float leftX = -totalWidth / 2.0F;
			float hpY = currentBottomY - 9.0F;

			submitNodeCollector.submitTextBackground(poseStack, leftX - 2.0F, hpY - 1.0F, leftX + totalWidth + 2.0F, hpY + 9.0F, 0x66000000, Font.DisplayMode.NORMAL, light);

			TextureAtlas guiAtlas = mc.getAtlasManager().getAtlasOrThrow(AtlasIds.GUI);
			RenderType guiRenderType = RenderTypes.text(guiAtlas.location());
			TextureAtlasSprite containerSprite = guiAtlas.getSprite(HEART_CONTAINER_SPRITE);
			TextureAtlasSprite fullHeartSprite = guiAtlas.getSprite(HEART_FULL_SPRITE);

			minigames$submitSpriteQuad(submitNodeCollector, poseStack, guiRenderType, containerSprite, leftX, hpY, leftX + heartSize, hpY + heartSize, 0.02F, light);
			minigames$submitSpriteQuad(submitNodeCollector, poseStack, guiRenderType, fullHeartSprite, leftX, hpY, leftX + heartSize, hpY + heartSize, 0.04F, light);

			submitNodeCollector.submitText(poseStack, leftX + heartSize + gap, hpY, hpSeq, true, Font.DisplayMode.NORMAL, light, 0xFFFFFFFF, 0, 0);
		}

		poseStack.popPose();
	}
}
