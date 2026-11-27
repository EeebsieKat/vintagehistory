package net.eeebsiekat.vintagehistory.entity.mudcat;

import net.eeebsiekat.vintagehistory.config.MudcatConfig;
import net.eeebsiekat.vintagehistory.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.EnumSet;

public class MudcatEatBlockGoal extends Goal {
    private static final int SEARCH_RADIUS = 8;
    private static final int SEARCH_HEIGHT = 3;
    private static final double TRAVEL_SPEED = 1.0;
    private static final int EAT_TICKS = 40;
    private static final int GIVE_UP_TICKS = 300;
    private static final int FAILED_COOLDOWN = 100;
    private static final double REACH_SQR = 1.0;
    private static final double KEEP_EATING_SQR = 2.25;

    private final Mudcat mudcat;
    @Nullable
    private BlockPos target;
    private int runningTicks;
    private int eatTimer;
    private boolean ate;

    public MudcatEatBlockGoal(Mudcat mudcat) {
        this.mudcat = mudcat;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!mudcat.isHungry()) {
            return false;
        }
        if (mudcat.getRandom().nextInt(reducedTickDelay(20)) != 0) {
            return false;
        }
        target = findMeal();
        return target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return target != null
                && runningTicks < GIVE_UP_TICKS
                && MudcatDiet.isMeal(mudcat.level().getBlockState(target));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        runningTicks = 0;
        eatTimer = 0;
        ate = false;
        walkToMeal();
    }

    @Override
    public void stop() {
        if (mudcat.getMudcatState() == MudcatState.EATING) {
            mudcat.setMudcatState(MudcatState.IDLE);
        }
        mudcat.getNavigation().stop();
        if (!ate) {
            mudcat.setEatCooldown(Math.max(mudcat.getEatCooldown(), FAILED_COOLDOWN));
        }
        target = null;
        eatTimer = 0;
    }

    @Override
    public void tick() {
        if (target == null) {
            return;
        }
        runningTicks++;
        mudcat.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);

        if (eatTimer > 0) {
            if (distanceSqrToMeal() > KEEP_EATING_SQR) {
                target = null;
                return;
            }
            eatTimer--;
            if (eatTimer % 8 == 0) {
                spawnCrumbs();
            }
            if (eatTimer == 0) {
                finishMeal();
            }
            return;
        }

        if (distanceSqrToMeal() <= REACH_SQR) {
            mudcat.getNavigation().stop();
            mudcat.setMudcatState(MudcatState.EATING);
            mudcat.playSound(ModSounds.MUDCAT_EAT.get(), 0.8F, 0.9F + mudcat.getRandom().nextFloat() * 0.2F);
            eatTimer = EAT_TICKS;
        } else if (mudcat.getNavigation().isDone() && runningTicks % 20 == 0) {
            walkToMeal(); // path ended short of the block, try again
        }
    }

    // Helpers

    private void walkToMeal() {
        if (target == null) {
            return;
        }
        boolean pathFound = mudcat.getNavigation().moveTo(
                target.getX() + 0.5, target.getY() + 1.0, target.getZ() + 0.5, TRAVEL_SPEED);
        if (!pathFound) {
            target = null;
        }
    }

    private double distanceSqrToMeal() {
        double dx = mudcat.getX() - (target.getX() + 0.5);
        double dz = mudcat.getZ() - (target.getZ() + 0.5);
        double dy = Math.abs(mudcat.getY() - (target.getY() + 1.0));
        return dy > 1.5 ? Double.MAX_VALUE : dx * dx + dz * dz;
    }

    private void spawnCrumbs() {
        if (mudcat.level() instanceof ServerLevel serverLevel && target != null) {
            BlockState state = serverLevel.getBlockState(target);
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                    target.getX() + 0.5, target.getY() + 1.0, target.getZ() + 0.5,
                    4, 0.2, 0.05, 0.2, 0.05);
        }
    }

    private void finishMeal() {
        Level level = mudcat.level();
        BlockState state = level.getBlockState(target);
        BlockState leftover = MudcatDiet.getLeftover(state);
        if (leftover == null) {
            return; // someone changed the block while it was eating
        }
        // The meal always counts. The block only changes if the config and mobGriefing allow it.
        boolean canGrief = MudcatConfig.EAT_BLOCKS.get()
                && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        if (canGrief) {
            level.levelEvent(2001, target, Block.getId(state)); // break sound + particles
            level.setBlock(target, leftover, Block.UPDATE_ALL);
        }
        mudcat.onMealEaten();
        ate = true;
        target = null; // ends the goal
    }

    @Nullable
    private BlockPos findMeal() {
        Level level = mudcat.level();
        BlockPos origin = mudcat.blockPosition();
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;

        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-SEARCH_RADIUS, -SEARCH_HEIGHT, -SEARCH_RADIUS),
                origin.offset(SEARCH_RADIUS, SEARCH_HEIGHT, SEARCH_RADIUS))) {
            int penalty = MudcatDiet.getPenalty(level.getBlockState(pos));
            if (penalty < 0) {
                continue;
            }
            BlockPos above = pos.above();
            if (!level.getBlockState(above).getCollisionShape(level, above).isEmpty()) {
                continue;
            }
            double score = pos.distSqr(origin) + penalty;
            if (score < bestScore) {
                bestScore = score;
                best = pos.immutable();
            }
        }
        return best;
    }
}