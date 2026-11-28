package net.eeebsiekat.vintagehistory.entity.velociraptor;

import net.eeebsiekat.vintagehistory.VintageHistory;
import net.eeebsiekat.vintagehistory.config.RaptorConfig;
import net.eeebsiekat.vintagehistory.entity.tags.ModTags;
import net.eeebsiekat.vintagehistory.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class Velociraptor extends Monster implements GeoEntity {

    // Tuning
    private static final double PACK_RADIUS = 16.0;
    private static final double PACK_ALERT_RADIUS = 16.0;
    private static final String THEFT_STAMP_KEY = "vintagehistory_last_theft";

    private static final ResourceLocation PACK_DAMAGE_ID =
            ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "pack_damage");
    private static final ResourceLocation PACK_ARMOR_ID =
            ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "pack_armor");

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(Velociraptor.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> DATA_LOOT =
            SynchedEntityData.defineId(Velociraptor.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Boolean> DATA_BABY =
            SynchedEntityData.defineId(Velociraptor.class, EntityDataSerializers.BOOLEAN);

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation ANIM_RUN = RawAnimation.begin().thenLoop("run");
    private static final RawAnimation ANIM_SLEEP = RawAnimation.begin().thenLoop("sleep");
    private static final RawAnimation ANIM_HISS = RawAnimation.begin().thenPlayAndHold("hissing");
    private static final RawAnimation ANIM_BITE = RawAnimation.begin().then("bite", Animation.LoopType.PLAY_ONCE);

    private static final int BABY_AGE_MIN = 20 * 60 * 10;  // 10 minutes
    private static final int BABY_AGE_MAX = 20 * 60 * 15;  // 15 minutes
    private static final int LOVE_DURATION = 20 * 60; // 60s

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int sleepCooldown = 0;
    private int packMates = 0;
    private int truceTicks = 0;

    private int babyAgeTicks;
    private int loveTicks;

    public Velociraptor(EntityType<? extends Velociraptor> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 7.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    // Synched state

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, RaptorState.IDLE.ordinal());
        builder.define(DATA_LOOT, ItemStack.EMPTY);
        builder.define(DATA_BABY, false);
    }

    public RaptorState getRaptorState() {
        return RaptorState.byId(this.entityData.get(DATA_STATE));
    }

    public void setRaptorState(RaptorState state) {
        this.entityData.set(DATA_STATE, state.ordinal());
    }

    public boolean isAsleep() {
        return getRaptorState() == RaptorState.SLEEPING;
    }

    public boolean isBaby() {
        return this.entityData.get(DATA_BABY);
    }

    public boolean isInLove() {
        return loveTicks > 0;
    }

    public void resetLove() {
        loveTicks = 0;
    }

    public void setBaby(boolean baby) {
        this.entityData.set(DATA_BABY, baby);
        if (!this.level().isClientSide) {
            this.babyAgeTicks = baby
                    ? this.random.nextInt(BABY_AGE_MAX - BABY_AGE_MIN) + BABY_AGE_MIN
                    : 0;
            refreshDimensions();
        }
    }

    public int getSleepCooldown() {
        return sleepCooldown;
    }

    public void setSleepCooldown(int ticks) {
        this.sleepCooldown = ticks;
    }

    // Loot

    // Synched, so the client can render the item in the jaws. Never mutate the returned stack.
    public ItemStack getStolenItem() {
        return this.entityData.get(DATA_LOOT);
    }

    private void setStolenItem(ItemStack stack) {
        this.entityData.set(DATA_LOOT, stack.copy());
    }

    public boolean isCarryingLoot() {
        return !getStolenItem().isEmpty();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (isCarryingLoot()) {
            tag.put("StolenItem", getStolenItem().save(this.registryAccess()));
        }
        tag.putInt("Truce", truceTicks);
        tag.putBoolean("IsBaby", isBaby());
        if (isBaby()) {
            tag.putInt("BabyAge", babyAgeTicks);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        truceTicks = tag.getInt("Truce");
        if (tag.contains("StolenItem", Tag.TAG_COMPOUND)) {
            setStolenItem(ItemStack.parse(this.registryAccess(), tag.getCompound("StolenItem"))
                    .orElse(ItemStack.EMPTY));
            if (isCarryingLoot()) {
                setRaptorState(RaptorState.FLEEING);
            }
        }
        this.entityData.set(DATA_BABY, tag.getBoolean("IsBaby"));
        babyAgeTicks = tag.getInt("BabyAge");
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (isCarryingLoot()) {
            this.spawnAtLocation(getStolenItem().copy());
            setStolenItem(ItemStack.EMPTY);
        }
    }

    // Trading

    public boolean hasTruce() {
        return truceTicks > 0;
    }

    public boolean isBribe(ItemStack stack) {
        return stack.is(ModTags.RAPTOR_BRIBES);
    }

    public boolean isOfferedBribe(Player player) {
        return isBribe(player.getMainHandItem()) || isBribe(player.getOffhandItem());
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (isCarryingLoot() && isBribe(held)) {
            if (!this.level().isClientSide) {
                acceptBribe(player, held);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (!isBaby() && isFood(held)) {
            if (!this.level().isClientSide) {
                held.consume(1, player);
                this.loveTicks = LOVE_DURATION;
                setRaptorState(RaptorState.IDLE);
                this.playSound(SoundEvents.GENERIC_EAT, 1.0F, 0.8F);
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HEART,
                            this.getX(), this.getEyeY() + 0.3, this.getZ(), 6, 0.4, 0.4, 0.4, 0.0);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    public boolean isFood(ItemStack stack) {
        return stack.is(ModTags.RAPTOR_FOOD);
    }

    private void acceptBribe(Player player, ItemStack offered) {
        ItemStack loot = getStolenItem().copy();
        ItemStack eaten = offered.copyWithCount(1);
        offered.consume(1, player); // creative players keep their stack

        setStolenItem(ItemStack.EMPTY);
        setRaptorState(RaptorState.IDLE);
        this.truceTicks = RaptorConfig.TRUCE_TICKS.get();
        this.getNavigation().stop();

        ItemEntity drop = new ItemEntity(this.level(), this.getX(), this.getY() + 0.5, this.getZ(), loot);
        Vec3 toss = player.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize().scale(0.25);
        drop.setDeltaMovement(toss.x, 0.2, toss.z);
        drop.setDefaultPickUpDelay();
        this.level().addFreshEntity(drop);

        this.playSound(SoundEvents.GENERIC_EAT, 1.0F, 0.9F);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, eaten),
                    this.getX(), this.getEyeY(), this.getZ(), 8, 0.2, 0.2, 0.2, 0.05);
        }
    }

    // Hitting a raptor breaks the truce.
    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean wasHurt = super.hurt(source, amount);
        if (wasHurt && truceTicks > 0 && !this.level().isClientSide) {
            truceTicks = 0;
        }
        return wasHurt;
    }

    // Server tick

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (sleepCooldown > 0) {
            sleepCooldown--;
        }
        if (truceTicks > 0) {
            truceTicks--;
        }
        if ((this.tickCount + this.getId()) % 20 == 0) {
            refreshPack();
        }
        if (isBaby() && --babyAgeTicks <= 0) {
            setBaby(false);
            this.playSound(SoundEvents.GENERIC_EAT, 1.0F, 0.5F);
        }
        if (loveTicks > 0) loveTicks--;
    }

    // Targeting + pack sharing

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && isCarryingLoot()) {
            return; // a raptor with loot wants out, not a fight
        }
        boolean isNewTarget = target != null && target != this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide) {
            return;
        }
        updateStateForTarget(target);
        if (isNewTarget) {
            alertPack(target);
        }
    }

    private void updateStateForTarget(@Nullable LivingEntity target) {
        RaptorState state = getRaptorState();
        if (target != null) {
            if (state == RaptorState.IDLE || state == RaptorState.SLEEPING) {
                boolean hiss = target instanceof Player && getLastHurtByMob() == null;
                setRaptorState(hiss ? RaptorState.ALERT : RaptorState.HUNTING);
            }
        } else if (state == RaptorState.HUNTING || state == RaptorState.ALERT) {
            setRaptorState(RaptorState.IDLE);
        }
    }

    private void alertPack(LivingEntity target) {
        if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(target)) {
            return;
        }
        boolean wakesSleepers = target instanceof Player;
        List<Velociraptor> mates = this.level().getEntitiesOfClass(
                Velociraptor.class,
                this.getBoundingBox().inflate(PACK_ALERT_RADIUS),
                mate -> mate != this
                        && mate.isAlive()
                        && mate.canJoinPackHunt()
                        && (wakesSleepers || !mate.isAsleep()));
        for (Velociraptor mate : mates) {
            mate.receivePackTarget(target);
        }
    }

    private boolean canJoinPackHunt() {
        RaptorState state = getRaptorState();
        return getTarget() == null
                && !isBaby()
                && !isCarryingLoot()
                && !hasTruce()
                && state != RaptorState.FLEEING
                && state != RaptorState.HIDING
                && state != RaptorState.BARTERING;
    }

    private void receivePackTarget(LivingEntity target) {
        super.setTarget(target);
        updateStateForTarget(target);
    }

    // Pack scaling

    private void refreshPack() {
        List<Velociraptor> mates = this.level().getEntitiesOfClass(
                Velociraptor.class,
                this.getBoundingBox().inflate(PACK_RADIUS),
                mate -> mate != this && mate.isAlive());
        int count = Math.min(mates.size(), RaptorConfig.PACK_SCALING_CAP.get());
        if (count == packMates) {
            return;
        }
        packMates = count;
        applyPackModifier(Attributes.ATTACK_DAMAGE, PACK_DAMAGE_ID,
                count * RaptorConfig.PACK_DAMAGE_PER_MATE.get(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        applyPackModifier(Attributes.ARMOR, PACK_ARMOR_ID,
                count * RaptorConfig.PACK_ARMOR_PER_MATE.get(), AttributeModifier.Operation.ADD_VALUE);
    }

    private void applyPackModifier(Holder<Attribute> attribute, ResourceLocation id,
                                   double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = this.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        if (amount <= 0.0) {
            instance.removeModifier(id);
        } else {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, operation));
        }
    }

    // Combat + theft

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!this.level().isClientSide) {
            triggerAnim("attack", "bite");
            this.playSound(ModSounds.RAPTOR_BITE.get(), 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
        }
        boolean hit = super.doHurtTarget(target);
        if (hit && !this.level().isClientSide) {
            if (target instanceof ServerPlayer player) {
                tryStealFrom(player);
            } else if (target instanceof LivingEntity victim) {
                tryStealFromMob(victim);
            }
        }
        return hit;
    }

    private void tryStealFrom(ServerPlayer player) {
        if (isBaby() || isCarryingLoot() || player.isCreative() || player.isSpectator() || player.isBlocking()) {
            return;
        }
        if (this.random.nextFloat() >= RaptorConfig.STEAL_CHANCE.get()) {
            return;
        }

        long now = this.level().getGameTime();
        CompoundTag data = player.getPersistentData();
        if (data.contains(THEFT_STAMP_KEY) && now - data.getLong(THEFT_STAMP_KEY) < RaptorConfig.PLAYER_THEFT_COOLDOWN.get()) {
            return;
        }

        int slot = pickStealSlot(player);
        if (slot < 0) {
            return;
        }

        Inventory inventory = player.getInventory();
        ItemStack loot = inventory.getItem(slot).copy();
        inventory.setItem(slot, ItemStack.EMPTY);
        data.putLong(THEFT_STAMP_KEY, now);

        takeLoot(loot);
        player.displayClientMessage(
                Component.translatable("message.vintagehistory.raptor_theft", loot.getHoverName()), true);
    }

    private void tryStealFromMob(LivingEntity victim) {
        if (isBaby() || isCarryingLoot() || victim instanceof Player || !RaptorConfig.STEAL_FROM_MOBS.get()) {
            return;
        }
        if (this.random.nextFloat() >= RaptorConfig.STEAL_CHANCE.get()) {
            return;
        }
        EquipmentSlot slot = pickMobSlot(victim);
        if (slot == null) {
            return;
        }
        ItemStack loot = victim.getItemBySlot(slot).copy();
        victim.setItemSlot(slot, ItemStack.EMPTY);
        takeLoot(loot);
    }

    private void takeLoot(ItemStack loot) {
        setStolenItem(loot);
        this.setTarget(null);
        this.getNavigation().stop();
        this.setRaptorState(RaptorState.FLEEING);
        this.setPersistenceRequired();
        this.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 0.6F);
    }

    @Nullable
    private EquipmentSlot pickMobSlot(LivingEntity victim) {
        List<EquipmentSlot> hands = new ArrayList<>();
        List<EquipmentSlot> armor = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = victim.getItemBySlot(slot);
            if (stack.isEmpty() || stack.is(ModTags.RAPTOR_UNSTEALABLE)) {
                continue;
            }
            if (slot.getType() == EquipmentSlot.Type.HAND) {
                hands.add(slot);
            } else {
                armor.add(slot);
            }
        }
        List<EquipmentSlot> pool = hands.isEmpty() ? armor : hands;
        return pool.isEmpty() ? null : pool.get(this.random.nextInt(pool.size()));
    }

    private int pickStealSlot(Player player) {
        Inventory inventory = player.getInventory();
        List<Integer> candidates = new ArrayList<>();
        for (int i = 0; i < inventory.items.size(); i++) {
            if (i == inventory.selected) {
                continue;
            }
            ItemStack stack = inventory.items.get(i);
            if (!stack.isEmpty() && !stack.is(ModTags.RAPTOR_UNSTEALABLE)) {
                candidates.add(i);
            }
        }
        if (candidates.isEmpty()) {
            return -1;
        }
        return candidates.get(this.random.nextInt(candidates.size()));
    }

    // Goals

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(0, new RaptorBarterGoal(this)); // priority 0 so it can interrupt fleeing
        this.goalSelector.addGoal(1, new RaptorBreedGoal(this));
        this.goalSelector.addGoal(1, new RaptorSleepGoal(this));
        this.goalSelector.addGoal(1, new RaptorAlertGoal(this));
        this.goalSelector.addGoal(1, new RaptorFleeGoal(this));
        this.goalSelector.addGoal(2, new RaptorMeleeGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new RaptorTargetPlayerGoal(this));
        this.targetSelector.addGoal(3, new RaptorTargetMobGoal(this));
    }

    // GeckoLib

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, this::handleMainAnimation));
        controllers.add(new AnimationController<Velociraptor>(this, "attack", 0, this::handleAttackAnimation)
                .triggerableAnim("bite", ANIM_BITE));
    }

    private PlayState handleMainAnimation(AnimationState<Velociraptor> state) {
        Velociraptor raptor = state.getAnimatable();

        if (raptor.isBaby()) {
            // baby model only has idle / walk / run / sleep
            switch (raptor.getRaptorState()) {
                case SLEEPING:
                    return state.setAndContinue(ANIM_SLEEP);
                case HUNTING:
                case FLEEING:
                    return state.setAndContinue(state.isMoving() ? ANIM_RUN : ANIM_IDLE);
                default:
                    return state.setAndContinue(state.isMoving() ? ANIM_WALK : ANIM_IDLE);
            }
        }

        // adult path (your existing switch, unchanged)
        switch (getRaptorState()) {
            case SLEEPING:
                return state.setAndContinue(ANIM_SLEEP);
            case ALERT:
                return state.setAndContinue(ANIM_HISS);
            case HUNTING:
            case FLEEING:
                return state.setAndContinue(state.isMoving() ? ANIM_RUN : ANIM_IDLE);
            default:
                return state.setAndContinue(state.isMoving() ? ANIM_WALK : ANIM_IDLE);
        }
    }

    private PlayState handleAttackAnimation(AnimationState<Velociraptor> state) {
        return PlayState.STOP;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public static boolean checkRaptorSpawnRules(EntityType<Velociraptor> type, ServerLevelAccessor level,
                                                MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (level.canSeeSky(pos)) {
            return Mob.checkMobSpawnRules(type, level, spawnType, pos, random);
        }
        return Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return isAsleep() ? null : ModSounds.RAPTOR_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.RAPTOR_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.RAPTOR_DEATH.get();
    }
}