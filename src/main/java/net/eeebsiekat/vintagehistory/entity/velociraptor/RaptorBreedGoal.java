package net.eeebsiekat.vintagehistory.entity.velociraptor;

import net.eeebsiekat.vintagehistory.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

public class RaptorBreedGoal extends Goal {
    private static final double PARTNER_RANGE_SQR = 16.0 * 16.0;
    private static final double STOP_DISTANCE_SQR = 2.0 * 2.0;
    private static final int COURTSHIP_TICKS = 60; // 3s "dance" before the egg appears
    private static final int NEST_SEARCH_RADIUS = 16;

    private final Velociraptor raptor;
    private Velociraptor partner;
    private int courtshipTicks;

    public RaptorBreedGoal(Velociraptor raptor) {
        this.raptor = raptor;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!raptor.isInLove() || raptor.isBaby() || raptor.isCarryingLoot()
                || raptor.isAsleep() || raptor.getRaptorState() != RaptorState.IDLE) {
            return false;
        }
        partner = findPartner();
        return partner != null;
    }

    @Override
    public boolean canContinueToUse() {
        return partner != null
                && partner.isAlive()
                && partner.isInLove()
                && raptor.isInLove()
                && courtshipTicks < COURTSHIP_TICKS;
    }

    @Override
    public void start() {
        courtshipTicks = 0;
    }

    @Override
    public void stop() {
        partner = null;
        courtshipTicks = 0;
        raptor.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        raptor.getLookControl().setLookAt(partner);
        if (raptor.distanceToSqr(partner) > STOP_DISTANCE_SQR) {
            raptor.getNavigation().moveTo(partner, 1.0);
            return;
        }
        raptor.getNavigation().stop();
        courtshipTicks++;

        if (courtshipTicks >= COURTSHIP_TICKS) {
            raptor.resetLove();
            partner.resetLove();
            layEgg();
            spawnHearts();
        }
    }

    private Velociraptor findPartner() {
        List<Velociraptor> candidates = raptor.level().getEntitiesOfClass(
                Velociraptor.class,
                raptor.getBoundingBox().inflate(8.0),
                p -> p != raptor
                        && p.isAlive()
                        && p.isInLove()
                        && !p.isBaby()
                        && !p.isCarryingLoot());
        if (candidates.isEmpty()) {
            return null;
        }
        Velociraptor nearest = candidates.get(0);
        for (Velociraptor candidate : candidates) {
            if (raptor.distanceToSqr(candidate) < raptor.distanceToSqr(nearest)) {
                nearest = candidate;
            }
        }
        return nearest;
    }

    private void layEgg() {
        BlockPos eggPos = findNestSpot();
        if (eggPos == null) {
            eggPos = BlockPos.containing(raptor.position()); // no nest nearby: lay where they stand
        }
        BlockState state = raptor.level().getBlockState(eggPos);
        if (state.canBeReplaced() || state.isAir()) {
            raptor.level().setBlock(eggPos, ModBlocks.VELO_EGG.get().defaultBlockState(), 3);
            raptor.playSound(SoundEvents.TURTLE_EGG_BREAK, 1.0F, 0.9F);
        }
    }

    private BlockPos findNestSpot() {
        BlockPos raptorPos = raptor.blockPosition();

        Optional<BlockPos> nest = BlockPos.findClosestMatch(raptorPos, NEST_SEARCH_RADIUS, 4,
                p -> raptor.level().getBlockState(p).is(ModBlocks.VELO_NEST.get()));

        if (nest.isPresent()) {
            BlockPos above = nest.get().above();
            BlockState aboveState = raptor.level().getBlockState(above);
            if (aboveState.isAir() || aboveState.canBeReplaced()) {
                return above;
            }
        }
        return null; // fall back to the raptor's own position in layEgg()
    }

    private void spawnHearts() {
        if (raptor.level() instanceof ServerLevel level) {
            Vec3 mid = raptor.position().add(partner.position()).scale(0.5);
            level.sendParticles(ParticleTypes.HEART, mid.x, mid.y + 1.0, mid.z, 8, 0.5, 0.5, 0.5, 0.0);
        }
    }
}