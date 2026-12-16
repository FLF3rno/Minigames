package net.mcreator.minigames.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.UUID;

public class GrapplingHitboxEntity extends Mob {

    public static final EntityDataAccessor<String> DATA_owner =
            SynchedEntityData.defineId(GrapplingHitboxEntity.class, EntityDataSerializers.STRING);

    public GrapplingHitboxEntity(EntityType<GrapplingHitboxEntity> type, Level world) {
        super(type, world);
        setNoAi(true);
        setNoGravity(true);
        setInvisible(true);
        setPersistenceRequired();
        xpReward = 0;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_owner, "");
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putString("GrappleOwner",  entityData.get(DATA_owner));
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput in) {
        super.readAdditionalSaveData(in);
        entityData.set(DATA_owner, in.getStringOr("GrappleOwner", ""));
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if (level().isClientSide()) return;
        if (!(level() instanceof ServerLevel serverLevel)) return;

        String ownerId = entityData.get(DATA_owner);
        if (ownerId.isEmpty()) { discard(); return; }

        Entity ownerEntity = null;
        try {
            ownerEntity = serverLevel.getEntity(UUID.fromString(ownerId));
        } catch (IllegalArgumentException ignored) {}
        if (ownerEntity == null || !ownerEntity.isAlive()) { discard(); return; }

        this.setPos(ownerEntity.getX(), ownerEntity.getY() + 1.0, ownerEntity.getZ());
    }


    @Override
    public boolean removeWhenFarAway(double d) { return false; }

    @Override
    public boolean isPushable() { return false; }

    @Override
    public boolean isAttackable() { return false; }

    @Override
    public ItemStack getPickResult() { return ItemStack.EMPTY; }


    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 1.0).add(Attributes.MOVEMENT_SPEED, 0.0);
    }
}
