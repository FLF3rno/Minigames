package net.mcreator.minigames.entity;

import net.mcreator.minigames.client.model.animations.flavio_clock_cannonAnimation;
import net.mcreator.minigames.procedures.ClockCannonTickProcedure;
import net.mcreator.minigames.procedures.FlavioClockCollidesProcedure;
import net.mcreator.minigames.procedures.FlavioMachineDamagedProcedure;
import net.mcreator.minigames.procedures.FlavioMachineDestroyedProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;




























public class FlavioClockCannonEntity extends Monster  {






	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(FlavioClockCannonEntity.class, EntityDataSerializers.STRING);

	public static final EntityDataAccessor<Integer> ANIM = SynchedEntityData.defineId(FlavioClockCannonEntity.class, EntityDataSerializers.INT);









		public final AnimationState animationState0 = new AnimationState();












	public FlavioClockCannonEntity(EntityType<FlavioClockCannonEntity> type, Level world) {

		super(type, world);

		xpReward = 0;

		setNoAi(true);







			setPersistenceRequired();













		this.moveControl = new FlyingMoveControl(this, 10, true);





	}




	@Override

	public void onSyncedDataUpdated(EntityDataAccessor<?> data) {

		if (ANIM.equals(data)) {

			switch (this.entityData.get(ANIM)) {



					case -1:

						this.animationState0.stop();

						break;





						case 0:

						this.animationState0.start(this.tickCount);

						break;



			}

		}

		super.onSyncedDataUpdated(data);

	}




	@Override protected void defineSynchedData(SynchedEntityData.Builder builder) {

		super.defineSynchedData(builder);

		builder.define(TEXTURE, "clock_cannon");

		builder.define(ANIM, 0);


	}



	public void setTexture(String texture) {

		this.entityData.set(TEXTURE, texture);

	}



	public String getTexture() {

		return this.entityData.get(TEXTURE);

	}




	@Override protected PathNavigation createNavigation(Level world) {

		return new FlyingPathNavigation(this, world);

	}










	




	@Override public boolean removeWhenFarAway(double distanceToClosestPlayer) {

		return false;

	}




















	@Override public SoundEvent getHurtSound(DamageSource ds) {

		return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("block.iron.hit"));

	}














	@Override public boolean causeFallDamage(double l, float d, DamageSource source) {





			return false;


	}





	@Override public boolean hurtServer(ServerLevel level, DamageSource damagesource, float amount) {


			double x = this.getX();

			double y = this.getY();

			double z = this.getZ();

			Level world = this.level();

			Entity entity = this;

			Entity sourceentity = damagesource.getEntity();

			Entity immediatesourceentity = damagesource.getDirectEntity();


    

    FlavioMachineDamagedProcedure.execute(world,x,y,z,entity,amount)
;








			if (damagesource.is(DamageTypes.FALL))

				return false;










		return super.hurtServer(level, damagesource, amount);

	}








	@Override public void die(DamageSource source) {

		super.die(source);

    FlavioMachineDestroyedProcedure.execute(this.level(),this.getX(),this.getY(),this.getZ(),this
);

	}










	@Override public void addAdditionalSaveData(ValueOutput valueOutput) {

		super.addAdditionalSaveData(valueOutput);

		valueOutput.putString("Texture", this.getTexture());




	}



	@Override public void readAdditionalSaveData(ValueInput valueInput) {

		super.readAdditionalSaveData(valueInput);

		this.setTexture(valueInput.getStringOr("Texture", "clock_cannon"));




	}













	@Override public void tick() {

		super.tick();







		if (this.level().isClientSide()) {




					if (this.animationState0.isStarted()) {

						float elapsedSeconds = this.animationState0.getTimeInMillis(this.tickCount) / 1000.0F;

						if (elapsedSeconds >= flavio_clock_cannonAnimation.shoot.lengthInSeconds()) {

							if (!flavio_clock_cannonAnimation.shoot.looping())

								this.animationState0.stop();

							else

								this.animationState0.start(this.tickCount);

						}

					}




		}


	}





	@Override public void baseTick() {

		super.baseTick();


    ClockCannonTickProcedure.execute(this.level(),this.getX(),this.getY(),this.getZ(),this
);



	}





	@Override public void playerTouch(Player sourceentity) {

		super.playerTouch(sourceentity);

    FlavioClockCollidesProcedure.execute(this.level(),this,sourceentity
);

	}























	@Override

	public boolean canCollideWith(Entity entity) {

		return true;

	}



	@Override

	public boolean canBeCollidedWith(Entity sourceentity) {


		return         true
;

	}














	@Override protected void checkFallDamage(double y, boolean onGroundIn, BlockState state, BlockPos pos) {

	}



	@Override public void setNoGravity(boolean ignored) {

		super.setNoGravity(true);

	}



	@Override public void aiStep() {

		super.aiStep();

		this.setNoGravity(true);

	}



	@Override protected float getFlyingSpeed() {

		return (float) this.getAttributeValue(Attributes.FLYING_SPEED);

	}







	public static void init(RegisterSpawnPlacementsEvent event) {


	}






	public static AttributeSupplier.Builder createAttributes() {

		AttributeSupplier.Builder builder = Mob.createMobAttributes();

		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);

		builder = builder.add(Attributes.MAX_HEALTH, 90);

		builder = builder.add(Attributes.ARMOR, 0);

		builder = builder.add(Attributes.ATTACK_DAMAGE, 3);

		builder = builder.add(Attributes.FOLLOW_RANGE, 16);



		builder = builder.add(Attributes.STEP_HEIGHT, 0.6);




		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 100);








		builder = builder.add(Attributes.FLYING_SPEED, 0.3);















		return builder;

	}






}

