package net.eeebsiekat.vintagehistory.entity.mudcat;

import net.eeebsiekat.vintagehistory.VintageHistory;
import net.eeebsiekat.vintagehistory.config.MudcatConfig;
import net.eeebsiekat.vintagehistory.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.loot.LootTable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;

public class Mudcat extends PathfinderMob implements GeoEntity {

    public static final ResourceKey<LootTable> FOSSIL_LOOT = ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "gameplay/mudcat_fossil"));

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(Mudcat.class, EntityDataSerializers.INT);

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("swim"); // point at a land animation if you add one
    private static final RawAnimation ANIM_SWIM = RawAnimation.begin().thenLoop("swim");
    private static final RawAnimation ANIM_EAT = RawAnimation.begin().thenLoop("eatting");
    private static final RawAnimation ANIM_DIGEST = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ANIM_EXPEL = RawAnimation.begin().thenPlay("expel");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int eatCooldown = 0;   // starts hungry, so a fresh mudcat eats right away
    private int meals = 0;         // meals in the stomach, reset when a fossil comes out
    private int digestTicks = 0;   // counts down once the stomach is full

    public Mudcat(EntityType<? extends Mudcat> type, Level level) {
        super(type, level);
        // Same setup vanilla frogs use. In-water modifier 0.1, on-land modifier 0.2.
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.1F, 0.2F, true);
        this.lookControl = new SmoothSwimmingLookControl(this, 20);
        this.setPathfindingMalus(PathType.WATER, 0.0F); // water is a normal place to walk, not something to avoid
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                // 1.0 instead of 0.2: the smooth swim control scales swim speed by this attribute.
                // The 0.2 on-land modifier above brings walking back to the old speed.
                .add(Attributes.MOVEMENT_SPEED, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.0);   // the smooth control doesn't jump, so let it climb 1-block mud banks
    }

    // Dirt-type ground in the open, either dry or underwater. Used with SpawnPlacementTypes.NO_RESTRICTIONS,
    // so this rule has to do all the checking itself.
    public static boolean checkMudcatSpawnRules(EntityType<Mudcat> type, ServerLevelAccessor level,
                                                MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (!level.getBlockState(pos.below()).is(BlockTags.DIRT)) {
            return false;
        }
        if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
            return false; // needs open space: air or water
        }
        if (level.getFluidState(pos).is(FluidTags.WATER)) {
            return level.canSeeSkyFromBelowWater(pos); // submerged mud in the open, not flooded caves
        }
        return level.canSeeSky(pos) && level.getRawBrightness(pos, 0) > 8;
    }

    // Swimming

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    // Sounds

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return getMudcatState() == MudcatState.IDLE ? ModSounds.MUDCAT_AMBIENT.get() : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.MUDCAT_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MUDCAT_DEATH.get();
    }

    // Synched state

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, MudcatState.IDLE.ordinal());
    }

    public MudcatState getMudcatState() {
        return MudcatState.byId(this.entityData.get(DATA_STATE));
    }

    public void setMudcatState(MudcatState state) {
        this.entityData.set(DATA_STATE, state.ordinal());
    }

    // Appetite and digestion

    public boolean isHungry() {
        return meals < MudcatConfig.MEALS_TO_FILL.get() && eatCooldown <= 0;
    }

    public boolean isDigesting() {
        return meals >= MudcatConfig.MEALS_TO_FILL.get() && digestTicks > 0;
    }

    public boolean isReadyToExpel() {
        return meals >= MudcatConfig.MEALS_TO_FILL.get() && digestTicks <= 0;
    }

    public int getEatCooldown() {
        return eatCooldown;
    }

    public void setEatCooldown(int ticks) {
        this.eatCooldown = ticks;
    }

    public int getMeals() {
        return meals;
    }

    public void onMealEaten() {
        meals++;
        if (meals >= MudcatConfig.MEALS_TO_FILL.get()) {
            digestTicks = ticksBetween(MudcatConfig.DIGEST_MIN.get(), MudcatConfig.DIGEST_MAX.get());
        } else {
            eatCooldown = ticksBetween(MudcatConfig.MEAL_COOLDOWN_MIN.get(), MudcatConfig.MEAL_COOLDOWN_MAX.get());
        }
    }

    public void onFossilExpelled() {
        meals = 0;
        digestTicks = 0;
        eatCooldown = MudcatConfig.REST_AFTER_FOSSIL.get() * 20;
    }

    // Random tick count between two second values. Tolerates min > max in the config.
    private int ticksBetween(int minSeconds, int maxSeconds) {
        int low = Math.min(minSeconds, maxSeconds) * 20;
        int high = Math.max(minSeconds, maxSeconds) * 20;
        return low + this.random.nextInt(high - low + 1);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (eatCooldown > 0) {
            eatCooldown--;
        }
        if (meals >= MudcatConfig.MEALS_TO_FILL.get() && digestTicks > 0) {
            digestTicks--;
        }
    }

    // The state enum itself isn't saved: EATING, DIGESTING and EXPELLING are transient and recomputed by the goals.
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Meals", meals);
        tag.putInt("EatCooldown", eatCooldown);
        tag.putInt("DigestTicks", digestTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        meals = tag.getInt("Meals");
        eatCooldown = tag.getInt("EatCooldown");
        digestTicks = tag.getInt("DigestTicks");
    }

    // Goals

    @Override
    protected void registerGoals() {
        // No FloatGoal: it would keep hauling a swimmer up to the surface, and it can't drown anyway.
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        this.goalSelector.addGoal(2, new MudcatExpelGoal(this));
        this.goalSelector.addGoal(2, new MudcatDigestGoal(this));
        this.goalSelector.addGoal(3, new MudcatEatBlockGoal(this));
        this.goalSelector.addGoal(5, new LandWanderGoal(this, 0.8));
        this.goalSelector.addGoal(5, new SwimWanderGoal(this, 1.0, 40));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    // Only wanders on land while it is on land...
    private static class LandWanderGoal extends RandomStrollGoal {
        private final Mudcat mudcat;

        LandWanderGoal(Mudcat mudcat, double speed) {
            super(mudcat, speed);
            this.mudcat = mudcat;
        }

        @Override
        public boolean canUse() {
            return !mudcat.isInWater() && super.canUse();
        }
    }

    // ...and picks swimming spots while it is in water.
    private static class SwimWanderGoal extends RandomSwimmingGoal {
        private final Mudcat mudcat;

        SwimWanderGoal(Mudcat mudcat, double speed, int interval) {
            super(mudcat, speed, interval);
            this.mudcat = mudcat;
        }

        @Override
        public boolean canUse() {
            return mudcat.isInWater() && super.canUse();
        }
    }

    // The stroll goal samples random spots and picks the highest value, so this keeps them near mud.
    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState ground = level.getBlockState(pos.below());
        if (ground.is(Blocks.MUD) || ground.is(Blocks.MUDDY_MANGROVE_ROOTS)) {
            return 10.0F;
        }
        return super.getWalkTargetValue(pos, level);
    }

    // GeckoLib

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, this::handleMainAnimation));
    }

    private PlayState handleMainAnimation(AnimationState<Mudcat> state) {
        switch (getMudcatState()) {
            case EATING:
                return state.setAndContinue(ANIM_EAT);
            case DIGESTING:
                return state.setAndContinue(ANIM_DIGEST);
            case EXPELLING:
                return state.setAndContinue(ANIM_EXPEL);
            default:
                if (state.isMoving()) {
                    return state.setAndContinue(isInWater() ? ANIM_SWIM : ANIM_WALK);
                }
                return state.setAndContinue(ANIM_IDLE);
        }
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}