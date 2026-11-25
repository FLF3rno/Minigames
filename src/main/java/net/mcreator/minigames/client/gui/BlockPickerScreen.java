package net.mcreator.minigames.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.mcreator.minigames.block.RouletteGridBlock;
import net.mcreator.minigames.client.RtsCameraController;
import net.mcreator.minigames.init.MinigamesModBlocks;
import net.mcreator.minigames.network.BlockPickerActionMessage;
import net.mcreator.minigames.network.MinigamesModVariables;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.joml.Vector3fc;

import javax.annotation.Nullable;

public class BlockPickerScreen extends Screen {
	private static final double MAX_PICK_RANGE = 64.0;

	@Nullable
	private static BlockPos hoveredPos = null;

	private final String actionType;

	public BlockPickerScreen(String actionType) {
		super(Component.literal("Block Picker"));
		this.actionType = actionType;
	}

	public static void open(String actionType) {
		if (actionType == null || actionType.isEmpty() || actionType.equalsIgnoreCase("close") || actionType.equalsIgnoreCase("disable")) {
			close();
			return;
		}
		Minecraft.getInstance().gui.setScreen(new BlockPickerScreen(actionType));
	}

	public static void close() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.gui.screen() instanceof BlockPickerScreen screen) {
			screen.onClose();
		}
	}

	@Nullable
	public static BlockPos getHoveredPos() {
		return hoveredPos;
	}

	public String getActionType() {
		return this.actionType;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
		updateHoveredBlock(mouseX, mouseY);

		String hint = RtsCameraController.isActive()
				? "Left-click a block | Right-drag to orbit | Scroll to zoom"
				: "Left-click a block";
		int hintWidth = this.font.width(hint);
		guiGraphics.text(this.font, Component.literal(hint), (this.width - hintWidth) / 2, this.height - 30, 0xFFFFFFAA, true);

		super.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
	}

	private void updateHoveredBlock(double mouseX, double mouseY) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null || mc.gameRenderer == null || this.width <= 0 || this.height <= 0) {
			hoveredPos = null;
			return;
		}

		Camera camera = mc.gameRenderer.mainCamera();
		if (camera == null) {
			hoveredPos = null;
			return;
		}

		double ndcX = (2.0 * mouseX / this.width) - 1.0;
		double ndcY = 1.0 - (2.0 * mouseY / this.height);

		double fovDegrees = mc.options.fov().get();
		double tanHalfFov = Math.tan(Math.toRadians(fovDegrees) / 2.0);
		double aspect = (double) mc.getWindow().getWidth() / (double) mc.getWindow().getHeight();

		Vector3fc forward = camera.forwardVector();
		Vector3fc left = camera.leftVector();
		Vector3fc up = camera.upVector();

		double rightScale = ndcX * tanHalfFov * aspect;
		double upScale = ndcY * tanHalfFov;

		double dirX = forward.x() - left.x() * rightScale + up.x() * upScale;
		double dirY = forward.y() - left.y() * rightScale + up.y() * upScale;
		double dirZ = forward.z() - left.z() * rightScale + up.z() * upScale;

		Vec3 rayDir = new Vec3(dirX, dirY, dirZ).normalize();
		Vec3 start = camera.position();
		Vec3 end = start.add(rayDir.scale(MAX_PICK_RANGE));

		BlockHitResult hit = mc.level.clip(new ClipContext(
				start,
				end,
				ClipContext.Block.OUTLINE,
				ClipContext.Fluid.NONE,
				mc.player
		));

		if (hit.getType() == HitResult.Type.BLOCK && isValidTarget(mc.level, hit.getBlockPos())) {
			hoveredPos = hit.getBlockPos().immutable();
		} else {
			hoveredPos = null;
		}
	}

	public static boolean isValidTarget(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (!MinigamesModVariables.MapVariables.get(level).playingTNTRoulette) {
			return !state.isAir();
		}
		if (!state.is(MinigamesModBlocks.ROULETTE_GRID.get())) {
			return false;
		}
		RouletteGridBlock.GridstateProperty gridstate = state.getValue(RouletteGridBlock.GRIDSTATE);
		boolean alreadyMined = gridstate == RouletteGridBlock.GridstateProperty.MINED_NONE
				|| gridstate == RouletteGridBlock.GridstateProperty.MINED_TNT
				|| gridstate == RouletteGridBlock.GridstateProperty.MINED_POWERUP;
		return !alreadyMined;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
			updateHoveredBlock(event.x(), event.y());
			if (hoveredPos != null) {
				ClientPacketDistributor.sendToServer(new BlockPickerActionMessage(hoveredPos, this.actionType));
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (RtsCameraController.isActive() && event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
			RtsCameraController.rotate((float) (dragX * 0.6), (float) (dragY * 0.4));
			return true;
		}
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (RtsCameraController.isActive() && scrollY != 0) {
			RtsCameraController.zoom(-scrollY * 1.0);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public void onClose() {
		hoveredPos = null;
		super.onClose();
	}

	@Override
	public void removed() {
		hoveredPos = null;
		super.removed();
	}
}
