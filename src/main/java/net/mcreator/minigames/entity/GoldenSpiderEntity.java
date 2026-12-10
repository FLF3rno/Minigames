package net.mcreator.minigames.entity;

import javax.annotation.Nullable;
import net.mcreator.minigames.procedures.AddCrownToKillerProcedure;
import net.mcreator.minigames.procedures.ApplyGlowingProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;




























public class GoldenSpiderEntity extends Spider  {






	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(GoldenSpiderEntity.class, EntityDataSerializers.STRING);

	public static final EntityDataAccessor<Integer> ANIM = SynchedEntityData.defineId(GoldenSpiderEntity.class, EntityDataSerializers.INT);











	private final ServerBossEvent bossInfo = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(),

		ServerBossEvent.BossBarColor.YELLOW, ServerBossEvent.BossBarOverlay.PROGRESS);







	public GoldenSpiderEntity(EntityType<GoldenSpiderEntity> type, Level world) {

		super(type, world);

		xpReward = 0;

		setNoAi(false);




			setCustomName(Component.literal("King Spider"));

			setCustomNameVisible(true);





			setPersistenceRequired();
















	}






	@Override protected void defineSynchedData(SynchedEntityData.Builder builder) {

		super.defineSynchedData(builder);

		builder.define(TEXTURE, "spider");

		builder.define(ANIM, 0);


	}



	public void setTexture(String texture) {

		this.entityData.set(TEXTURE, texture);

	}



	public String getTexture() {

		return this.entityData.get(TEXTURE);

	}










	@Override protected void registerGoals() {

		super.registerGoals();







			this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, false) {

	@Override protected boolean canPerformAttack(LivingEntity entity) {
		return this.isTimeToAttack() && this.mob.distanceToSqr(entity) < (this.mob.getBbWidth() * this.mob.getBbWidth() + entity.getBbWidth())
			&& this.mob.getSensing().hasLineOfSight(entity);
	}


});this.goalSelector.addGoal(2, new RandomStrollGoal(this, 1));this.targetSelector.addGoal(3, new HurtByTargetGoal(this)
		);this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));this.goalSelector.addGoal(5, new FloatGoal(this));





	}




	




	@Override public boolean removeWhenFarAway(double distanceToClosestPlayer) {

		return false;

	}














	@Override public SoundEvent getAmbientSound() {

		return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.spider.ambient"));

	}





	@Override public void playStepSound(BlockPos pos, BlockState blockIn) {

		this.playSound(BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.spider.step")), 0.15f, 1);

	}





	@Override public SoundEvent getHurtSound(DamageSource ds) {

		return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.spider.hurt"));

	}





	@Override public SoundEvent getDeathSound() {

		return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.spider.death"));

	}














	@Override public boolean hurtServer(ServerLevel level, DamageSource damagesource, float amount) {



			if (damagesource.is(DamageTypes.IN_FIRE))

				return false;



			if (damagesource.getDirectEntity() instanceof AbstractArrow)

				return false;




			if (damagesource.getDirectEntity() instanceof AbstractThrownPotion || damagesource.getDirectEntity() instanceof AreaEffectCloud

					|| damagesource.typeHolder().is(NeoForgeMod.POISON_DAMAGE))

				return false;



			if (damagesource.is(DamageTypes.FALL))

				return false;



			if (damagesource.is(DamageTypes.CACTUS))

				return false;



			if (damagesource.is(DamageTypes.DROWN))

				return false;



			if (damagesource.is(DamageTypes.LIGHTNING_BOLT))

				return false;



			if (damagesource.is(DamageTypes.EXPLOSION) || damagesource.is(DamageTypes.PLAYER_EXPLOSION))

				return false;



			if (damagesource.is(DamageTypes.TRIDENT))

				return false;



			if (damagesource.is(DamageTypes.FALLING_ANVIL))

				return false;



			if (damagesource.is(DamageTypes.DRAGON_BREATH))

				return false;



			if (damagesource.is(DamageTypes.WITHER) || damagesource.is(DamageTypes.WITHER_SKULL))

				return false;


		return super.hurtServer(level, damagesource, amount);

	}





	@Override public boolean ignoreExplosion(Explosion explosion) {

		return true;

	}





	@Override public void die(DamageSource source) {

		super.die(source);

    AddCrownToKillerProcedure.execute(this.level(),this.getX(),this.getY(),this.getZ(),source.getEntity()
);

	}





	@Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData livingdata) {

		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata);

    ApplyGlowingProcedure.execute(this
);

		return retval;

	}







	@Override public void addAdditionalSaveData(ValueOutput valueOutput) {

		super.addAdditionalSaveData(valueOutput);

		valueOutput.putString("Texture", this.getTexture());




	}



	@Override public void readAdditionalSaveData(ValueInput valueInput) {

		super.readAdditionalSaveData(valueInput);

		this.setTexture(valueInput.getStringOr("Texture", "spider"));




	}











































	@Override public void startSeenByPlayer(ServerPlayer player) {

		super.startSeenByPlayer(player);

		this.bossInfo.addPlayer(player);

	}



	@Override public void stopSeenByPlayer(ServerPlayer player) {

		super.stopSeenByPlayer(player);

		this.bossInfo.removePlayer(player);

	}



	@Override public void customServerAiStep(ServerLevel serverLevel) {

		super.customServerAiStep(serverLevel);

		this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());

	}
















	public static void init(RegisterSpawnPlacementsEvent event) {


	}






	public static AttributeSupplier.Builder createAttributes() {

		AttributeSupplier.Builder builder = Mob.createMobAttributes();

		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.33);

		builder = builder.add(Attributes.MAX_HEALTH, 25);

		builder = builder.add(Attributes.ARMOR, 0);

		builder = builder.add(Attributes.ATTACK_DAMAGE, 4);

		builder = builder.add(Attributes.FOLLOW_RANGE, 16);



		builder = builder.add(Attributes.STEP_HEIGHT, 0.6);




		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1);





















		return builder;

	}






}

