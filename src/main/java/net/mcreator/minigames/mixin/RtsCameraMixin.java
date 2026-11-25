package net.mcreator.minigames.mixin;

import net.mcreator.minigames.client.RtsCameraController;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class RtsCameraMixin {
	@Shadow
	private boolean detached;

	@Shadow
	private Vector3f forwards;

	@Shadow
	protected abstract void setPosition(double x, double y, double z);

	@Shadow
	protected abstract void setRotation(float yRot, float xRot, float roll);

	@Inject(method = "alignWithEntity", at = @At("TAIL"))
	private void minigames$applyRtsCamera(float partialTicks, CallbackInfo ci) {
		if (!RtsCameraController.isActive()) {
			return;
		}

		this.detached = true;
		this.setRotation(RtsCameraController.getYaw(), RtsCameraController.getPitch(), 0.0F);

		Vec3 focus = RtsCameraController.getFocusPosition(partialTicks);
		double dist = RtsCameraController.getDistance();

		double camX = focus.x - this.forwards.x() * dist;
		double camY = focus.y - this.forwards.y() * dist;
		double camZ = focus.z - this.forwards.z() * dist;

		this.setPosition(camX, camY, camZ);
	}
}
