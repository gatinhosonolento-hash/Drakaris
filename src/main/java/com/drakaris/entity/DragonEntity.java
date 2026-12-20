package com.drakaris.entity;

import java.util.EnumSet;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * Dragão domável. Nasce de um ovo (filhote), cresce com o tempo / carne até a fase adulta,
 * pode ser montado (voa na direção em que o jogador olha) e cospe fogo.
 */
public class DragonEntity extends TamableAnimal {
    /** Ticks necessários para virar adulto (24000 = 20 minutos). */
    public static final int MAX_GROWTH = 24000;
    public static final int VARIANTS = 3;

    private static final EntityDataAccessor<Integer> DATA_GROWTH =
            SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_BREATHING =
            SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.BOOLEAN);

    private int fireCooldown;
    private int breathTicks;

    public DragonEntity(EntityType<? extends DragonEntity> type, Level level) {
        super(type, level);
        updateScale();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.FLYING_SPEED, 0.7D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    // ------------------------------------------------------------------ dados

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_GROWTH, 0);
        builder.define(DATA_VARIANT, 0);
        builder.define(DATA_BREATHING, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Growth", getGrowth());
        tag.putInt("Variant", getVariant());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setGrowth(tag.getInt("Growth"));
        setVariant(tag.getInt("Variant"));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_GROWTH.equals(key)) {
            updateScale();
        }
    }

    public int getGrowth() {
        return this.entityData.get(DATA_GROWTH);
    }

    public void setGrowth(int growth) {
        this.entityData.set(DATA_GROWTH, Mth.clamp(growth, 0, MAX_GROWTH));
        updateScale();
    }

    public void addGrowth(int amount) {
        setGrowth(getGrowth() + amount);
    }

    public boolean isAdultDragon() {
        return getGrowth() >= MAX_GROWTH;
    }

    public int getVariant() {
        return Mth.abs(this.entityData.get(DATA_VARIANT)) % VARIANTS;
    }

    public void setVariant(int variant) {
        this.entityData.set(DATA_VARIANT, Mth.abs(variant) % VARIANTS);
    }

    public boolean isBreathing() {
        return this.entityData.get(DATA_BREATHING);
    }

    /** Filhote = 30% do tamanho, adulto = 100%. */
    private void updateScale() {
        float scale = 0.3F + 0.7F * Math.min(1.0F, getGrowth() / (float) MAX_GROWTH);
        AttributeInstance attribute = getAttribute(Attributes.SCALE);
        if (attribute != null && Math.abs(attribute.getBaseValue() - scale) > 0.004D) {
            attribute.setBaseValue(scale);
            refreshDimensions();
        }
    }

    // --------------------------------------------------------------------- IA

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SitGoal(this));
        this.goalSelector.addGoal(3, new FireGoal(this));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.2D, true) {
            @Override
            public boolean canUse() {
                return DragonEntity.this.isAdultDragon() && super.canUse();
            }
        });
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.2D, 8.0F, 3.0F));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
    }

    /** Faz o dragão ficar sentado (parado) quando o dono manda. */
    private static class SitGoal extends Goal {
        private final DragonEntity dragon;

        SitGoal(DragonEntity dragon) {
            this.dragon = dragon;
            this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return dragon.isTame() && dragon.isOrderedToSit() && dragon.onGround();
        }

        @Override
        public boolean canContinueToUse() {
            return dragon.isOrderedToSit();
        }

        @Override
        public void start() {
            dragon.getNavigation().stop();
            dragon.setInSittingPose(true);
        }

        @Override
        public void stop() {
            dragon.setInSittingPose(false);
        }
    }

    /** Dispara rajadas de fogo no alvo quando o dragão adulto está livre (sem cavaleiro). */
    private static class FireGoal extends Goal {
        private final DragonEntity dragon;
        private int cooldown;

        FireGoal(DragonEntity dragon) {
            this.dragon = dragon;
            this.setFlags(EnumSet.of(Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = dragon.getTarget();
            return target != null
                    && target.isAlive()
                    && dragon.isAdultDragon()
                    && dragon.getControllingPassenger() == null
                    && dragon.distanceToSqr(target) > 16.0D
                    && dragon.distanceToSqr(target) < 24.0D * 24.0D
                    && dragon.hasLineOfSight(target);
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            cooldown = 10;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = dragon.getTarget();
            if (target == null) {
                return;
            }
            dragon.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (--cooldown <= 0) {
                Vec3 dir = target.getEyePosition().subtract(dragon.getEyePosition()).normalize();
                dragon.shootFire(dir);
                cooldown = 40;
            }
        }
    }

    // ------------------------------------------------------------- interação

    public static boolean isMeat(ItemStack stack) {
        return stack.is(Items.BEEF) || stack.is(Items.COOKED_BEEF)
                || stack.is(Items.PORKCHOP) || stack.is(Items.COOKED_PORKCHOP)
                || stack.is(Items.MUTTON) || stack.is(Items.COOKED_MUTTON)
                || stack.is(Items.CHICKEN) || stack.is(Items.COOKED_CHICKEN)
                || stack.is(Items.ROTTEN_FLESH);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return isMeat(stack);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (isMeat(stack)) {
            if (this.level().isClientSide) {
                return InteractionResult.SUCCESS;
            }
            if (!isTame()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                if (this.random.nextInt(3) == 0) {
                    tame(player);
                    this.navigation.stop();
                    setTarget(null);
                    setOrderedToSit(false);
                    this.level().broadcastEntityEvent(this, (byte) 7);
                } else {
                    this.level().broadcastEntityEvent(this, (byte) 6);
                }
                return InteractionResult.SUCCESS;
            }
            if (getHealth() < getMaxHealth() || !isAdultDragon()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                heal(8.0F);
                addGrowth(2400);
                this.level().broadcastEntityEvent(this, (byte) 7);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        if (isTame() && isOwnedBy(player)) {
            if (player.isSecondaryUseActive()) {
                if (!this.level().isClientSide) {
                    setOrderedToSit(!isOrderedToSit());
                    this.jumping = false;
                    this.navigation.stop();
                    setTarget(null);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            if (isAdultDragon() && stack.isEmpty() && !isVehicle()) {
                if (!this.level().isClientSide) {
                    setOrderedToSit(false);
                    setInSittingPose(false);
                    player.startRiding(this);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
        }

        return super.mobInteract(player, hand);
    }

    // ---------------------------------------------------------------- montaria

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        if (getFirstPassenger() instanceof Player player && isTame() && isOwnedBy(player) && isAdultDragon()) {
            return player;
        }
        return null;
    }

    @Override
    protected boolean canAddPassenger(net.minecraft.world.entity.Entity passenger) {
        return getPassengers().isEmpty() && isAdultDragon();
    }

    @Override
    public void travel(Vec3 travelVector) {
        LivingEntity rider = getControllingPassenger();
        if (rider != null && isAlive()) {
            setYRot(rider.getYRot());
            this.yRotO = getYRot();
            setXRot(rider.getXRot() * 0.5F);
            setRot(getYRot(), getXRot());
            this.yBodyRot = getYRot();
            this.yHeadRot = this.yBodyRot;

            if (isControlledByLocalInstance()) {
                double speed = getAttributeValue(Attributes.FLYING_SPEED) * 0.8D;
                float forward = rider.zza;
                Vec3 target = Vec3.ZERO;
                if (forward > 0.0F) {
                    target = rider.getLookAngle().scale(speed);
                } else if (forward < 0.0F) {
                    target = rider.getLookAngle().scale(-speed * 0.4D);
                }
                setDeltaMovement(getDeltaMovement().lerp(target, 0.12D));
                move(MoverType.SELF, getDeltaMovement());
            } else {
                setDeltaMovement(Vec3.ZERO);
            }
            calculateEntityAnimation(false);
            return;
        }
        super.travel(travelVector);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    // ------------------------------------------------------------------ fogo

    /** Chamado quando o cavaleiro aperta a tecla de fogo. */
    public void breatheFire() {
        if (this.level().isClientSide || fireCooldown > 0 || !isAdultDragon()) {
            return;
        }
        LivingEntity rider = getControllingPassenger();
        shootFire(rider != null ? rider.getLookAngle() : getLookAngle());
        fireCooldown = 20;
    }

    /** Dispara uma rajada de 3 bolas de fogo na direção dada. */
    public void shootFire(Vec3 direction) {
        if (this.level().isClientSide) {
            return;
        }
        Vec3 origin = getEyePosition().add(direction.scale(2.2D * getScale()));
        for (int i = 0; i < 3; i++) {
            Vec3 spread = direction.add(
                    this.random.nextGaussian() * 0.04D,
                    this.random.nextGaussian() * 0.04D,
                    this.random.nextGaussian() * 0.04D);
            SmallFireball fireball = new SmallFireball(this.level(), this, spread);
            fireball.setPos(origin.x, origin.y, origin.z);
            this.level().addFreshEntity(fireball);
        }
        this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_SHOOT,
                getSoundSource(), 1.5F, 1.0F);
        this.breathTicks = 12;
        this.entityData.set(DATA_BREATHING, true);
    }

    // ------------------------------------------------------------------- tick

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (!isAdultDragon() && this.tickCount % 20 == 0) {
                addGrowth(20);
            }
            if (this.fireCooldown > 0) {
                this.fireCooldown--;
            }
            if (this.breathTicks > 0 && --this.breathTicks == 0) {
                this.entityData.set(DATA_BREATHING, false);
            }
            boolean ridden = getControllingPassenger() != null;
            setNoGravity(ridden);
            if (ridden) {
                getNavigation().stop();
                setTarget(null);
            }
        }
    }

    // --------------------------------------------------------- spawn / outros

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        setVariant(this.random.nextInt(VARIANTS));
        setGrowth(MAX_GROWTH);
        setPersistenceRequired();
        return data;
    }

    @Override
    public boolean isBaby() {
        return false;
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public float getVoicePitch() {
        return isAdultDragon() ? super.getVoicePitch() : super.getVoicePitch() + 0.6F;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return isAdultDragon() ? SoundEvents.ENDER_DRAGON_AMBIENT : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDER_DRAGON_DEATH;
    }
}
