package net.mcreator.minigames.procedures;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;

import java.util.Comparator;

public class ReturnHoveredTeammateProcedure {
	public static Entity execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return null;
		double range = 100.0D;
		Vec3 start = entity.getEyePosition(1f);
		Vec3 look = entity.getViewVector(1f);
		Vec3 end = start.add(look.scale(range));
		BlockHitResult blockHit = entity.level().clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, entity));
		boolean hasBlockHit = blockHit.getType() != HitResult.Type.MISS;
		double maxDistSqr = hasBlockHit ? blockHit.getLocation().distanceToSqr(start) : range * range;
		Vec3 entityEnd = hasBlockHit ? blockHit.getLocation() : end;
		AABB searchBox = entity.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0D);
		EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
				entity,
				start,
				entityEnd,
				searchBox,
				e -> e instanceof Player && e != entity && e.isPickable(),
				maxDistSqr
		);
		if (entityHit != null) {
			return entityHit.getEntity();
		}
		BlockPos pos = blockHit.getBlockPos();
		return findEntityInWorldRange(world, Player.class, pos.getX(), pos.getY(), pos.getZ(), 4);
	}

	private static Entity findEntityInWorldRange(LevelAccessor world, Class<? extends Entity> clazz, double x, double y, double z, double range) {
		return (Entity) world.getEntitiesOfClass(clazz, AABB.ofSize(new Vec3(x, y, z), range, range, range), e -> true).stream().sorted(Comparator.comparingDouble(e -> e.distanceToSqr(x, y, z))).findFirst().orElse(null);
	}
}