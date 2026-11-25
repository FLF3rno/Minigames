package net.mcreator.minigames.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mcreator.minigames.client.gui.BlockPickerScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = "minigames", value = Dist.CLIENT)
public class BlockPickerHighlightRenderer {
	private static final int HIGHLIGHT_R = 255;
	private static final int HIGHLIGHT_G = 255;
	private static final int HIGHLIGHT_B = 0;
	private static final int HIGHLIGHT_A = 120;
	private static final float EXPAND = 0.005f;

	@SubscribeEvent
	public static void onRenderLevel(SubmitCustomGeometryEvent event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null || mc.gameRenderer == null || mc.gameRenderer.mainCamera() == null) {
			return;
		}
		if (!(mc.gui.screen() instanceof BlockPickerScreen)) {
			return;
		}

		BlockPos hoveredPos = BlockPickerScreen.getHoveredPos();
		if (hoveredPos == null) {
			return;
		}

		PoseStack poseStack = event.getPoseStack();
		Vec3 cameraPos = mc.gameRenderer.mainCamera().position();

		float minX = (float) (hoveredPos.getX() - cameraPos.x) - EXPAND;
		float minY = (float) (hoveredPos.getY() - cameraPos.y) - EXPAND;
		float minZ = (float) (hoveredPos.getZ() - cameraPos.z) - EXPAND;
		float maxX = minX + 1.0f + EXPAND * 2.0f;
		float maxY = minY + 1.0f + EXPAND * 2.0f;
		float maxZ = minZ + 1.0f + EXPAND * 2.0f;

		event.getSubmitNodeCollector().submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, buffer) -> {
			Matrix4f matrix = pose.pose();
			drawTranslucentBox(buffer, matrix, minX, minY, minZ, maxX, maxY, maxZ, HIGHLIGHT_R, HIGHLIGHT_G, HIGHLIGHT_B, HIGHLIGHT_A);
		});
	}

	private static void drawTranslucentBox(
			VertexConsumer buffer, Matrix4f matrix,
			float minX, float minY, float minZ,
			float maxX, float maxY, float maxZ,
			int r, int g, int b, int a
	) {
		quad(buffer, matrix, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, r, g, b, a);
		quad(buffer, matrix, minX, minY, maxZ, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
		quad(buffer, matrix, maxX, minY, minZ, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
		quad(buffer, matrix, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
		quad(buffer, matrix, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);
		quad(buffer, matrix, maxX, minY, maxZ, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
	}

	private static void quad(
			VertexConsumer buffer, Matrix4f matrix,
			float x0, float y0, float z0,
			float x1, float y1, float z1,
			float x2, float y2, float z2,
			float x3, float y3, float z3,
			int r, int g, int b, int a
	) {
		buffer.addVertex(matrix, x0, y0, z0).setColor(r, g, b, a);
		buffer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a);
		buffer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, a);
		buffer.addVertex(matrix, x3, y3, z3).setColor(r, g, b, a);
	}
}
