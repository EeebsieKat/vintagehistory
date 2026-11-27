package net.eeebsiekat.vintagehistory.entity.velociraptor;

import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;
import java.util.List;

public class RaptorSleepGoal extends Goal {
    private static final double WAKE_RANGE = 7.0;
    private static final double WAKE_RANGE_SNEAKING = 3.0;

    private final Velociraptor raptor;

    public RaptorSleepGoal(Velociraptor raptor) {
        this.raptor = raptor;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return raptor.getRaptorState() == RaptorState.IDLE
                && raptor.getSleepCooldown() <= 0
                && raptor.getRandom().nextInt(40) == 0   // stagger so packs don't doze off in the same tick
                && shouldBeAsleep();
    }

    @Override
    public boolean canContinueToUse() {
        return shouldBeAsleep();
    }

    @Override
    public void start() {
        raptor.getNavigation().stop();
        raptor.setRaptorState(RaptorState.SLEEPING);
    }

    @Override
    public void stop() {
        // Only revert if nothing else (e.g. setTarget -> HUNTING) already changed the state.
        if (raptor.getRaptorState() == RaptorState.SLEEPING) {
            raptor.setRaptorState(RaptorState.IDLE);
        }
        raptor.setSleepCooldown(200); // don't instantly fall back asleep after being woken
    }

    private boolean shouldBeAsleep() {
        return raptor.level().isDay()
                && raptor.getTarget() == null
                && raptor.getLastHurtByMob() == null
                && raptor.onGround()
                && !raptor.isInWaterOrBubble()
                && !playerDisturbing();
    }

    private boolean playerDisturbing() {
        List<Player> players = raptor.level().getEntitiesOfClass(
                Player.class,
                raptor.getBoundingBox().inflate(WAKE_RANGE),
                EntitySelector.NO_CREATIVE_OR_SPECTATOR);

        for (Player player : players) {
            double range = player.isCrouching() ? WAKE_RANGE_SNEAKING : WAKE_RANGE;
            if (player.distanceToSqr(raptor) <= range * range) {
                return true;
            }
        }
        return false;
    }
}
