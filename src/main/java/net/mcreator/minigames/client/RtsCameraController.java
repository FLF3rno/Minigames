package net.mcreator.minigames.client;

import net.mcreator.minigames.network.MinigamesModVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class RtsCameraController {
	public static final float DEFAULT_PITCH = 60.0f;
	public static final float DEFAULT_YAW = 180.0f;
	public static final double DEFAULT_DISTANCE = 11.0;

	private static boolean active = false;
	private static boolean followPlayer = false;

	private static double focusX = 0.0;
	private static double focusY = 81.0;
	private static double focusZ = 0.0;

	private static float yaw = DEFAULT_YAW;
	private static float pitch = DEFAULT_PITCH;
	private static double distance = DEFAULT_DISTANCE;

	public static void enableForRouletteGrid() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level != null && MinigamesModVariables.MapVariables.get(mc.level).playingTNTRoulette) {
			MinigamesModVariables.MapVariables vars = MinigamesModVariables.MapVariables.get(mc.level);
			double gridHeight = Math.max(1.0, vars.TNTRouletteGridHeight);
			double gridLength = Math.max(1.0, vars.TNTRouletteGridLength);

			double centerX = gridHeight / 2.0;
			double centerY = 81.0;
			double centerZ = gridLength / 2.0;

			double maxDim = Math.max(gridHeight, gridLength);
			double autoDistance = Math.max(8.0, maxDim * 1.45);

			enableAt(centerX, centerY, centerZ, DEFAULT_YAW, DEFAULT_PITCH, autoDistance);
		} else {
			enableAbovePlayer(
					mc.player != null ? mc.player.getYRot() : DEFAULT_YAW,
					DEFAULT_PITCH,
					DEFAULT_DISTANCE
			);
		}
	}

	public static void enableAt(double targetX, double targetY, double targetZ, float camYaw, float camPitch, double camDist) {
		active = true;
		followPlayer = false;
		focusX = targetX;
		focusY = targetY;
		focusZ = targetZ;
		yaw = camYaw;
		pitch = Mth.clamp(camPitch, 15.0f, 89.0f);
		distance = Mth.clamp(camDist, 3.0, 40.0);
	}

	public static void enableAbovePlayer(float camYaw, float camPitch, double camDist) {
		active = true;
		followPlayer = true;
		yaw = camYaw;
		pitch = Mth.clamp(camPitch, 15.0f, 89.0f);
		distance = Mth.clamp(camDist, 3.0, 40.0);
	}

	public static void disable() {
		active = false;
		followPlayer = false;
	}

	public static void rotate(float deltaYaw, float deltaPitch) {
		yaw = Mth.wrapDegrees(yaw + deltaYaw);
		pitch = Mth.clamp(pitch + deltaPitch, 20.0f, 88.0f);
	}

	public static void zoom(double deltaDistance) {
		distance = Mth.clamp(distance + deltaDistance, 4.0, 35.0);
	}

	public static boolean isActive() {
		return active;
	}

	public static float getYaw() {
		return yaw;
	}

	public static float getPitch() {
		return pitch;
	}

	public static double getDistance() {
		return distance;
	}

	public static Vec3 getFocusPosition(float partialTicks) {
		if (followPlayer) {
			Player player = Minecraft.getInstance().player;
			if (player != null) {
				double px = Mth.lerp(partialTicks, player.xo, player.getX());
				double py = Mth.lerp(partialTicks, player.yo, player.getY()) + 0.5;
				double pz = Mth.lerp(partialTicks, player.zo, player.getZ());
				return new Vec3(px, py, pz);
			}
		}
		return new Vec3(focusX, focusY, focusZ);
	}
}
