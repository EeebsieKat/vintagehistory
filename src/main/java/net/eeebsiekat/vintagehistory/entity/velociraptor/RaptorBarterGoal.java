package net.eeebsiekat.vintagehistory.entity.velociraptor;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;

public class RaptorBarterGoal extends Goal {
    private static final double BARTER_RANGE = 12.0;
    private static final double STOP_DISTANCE_SQR = 2.0 * 2.0;
    private static final double APPROACH_SPEED = 1.0;
    private static final int REPATH_TICKS = 10;

    private final Velociraptor raptor;
    @Nullable
    private Player customer;
    private int repathTicks;

    public RaptorBarterGoal(Velociraptor raptor) {
        this.raptor = raptor;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!raptor.isCarryingLoot() || raptor.getLastHurtByMob() != null) {
            return false;
        }
        customer = findCustomer();
        return customer != null;
    }

    @Override
    public boolean canContinueToUse() {
        return raptor.isCarryingLoot()
                && raptor.getLastHurtByMob() == null
                && customer != null
                && customer.isAlive()
                && !customer.isSpectator()
                && raptor.isOfferedBribe(customer)
                && raptor.distanceToSqr(customer) <= (BARTER_RANGE + 4.0) * (BARTER_RANGE + 4.0);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        repathTicks = 0;
        raptor.setRaptorState(RaptorState.BARTERING);
    }

    @Override
    public void stop() {
        customer = null;
        raptor.getNavigation().stop();
        if (raptor.getRaptorState() == RaptorState.BARTERING) {
            raptor.setRaptorState(raptor.isCarryingLoot() ? RaptorState.FLEEING : RaptorState.IDLE);
        }
    }

    @Override
    public void tick() {
        if (customer == null) {
            return;
        }
        raptor.getLookControl().setLookAt(customer, 30.0F, 30.0F);

        if (raptor.distanceToSqr(customer) > STOP_DISTANCE_SQR) {
            repathTicks--;
            if (repathTicks <= 0) {
                repathTicks = REPATH_TICKS;
                raptor.getNavigation().moveTo(customer, APPROACH_SPEED);
            }
        } else {
            raptor.getNavigation().stop();
        }
    }

    @Nullable
    private Player findCustomer() {
        List<Player> players = raptor.level().getEntitiesOfClass(
                Player.class,
                raptor.getBoundingBox().inflate(BARTER_RANGE),
                this::canTradeWith);

        Player closest = null;
        double best = Double.MAX_VALUE;
        for (Player player : players) {
            double distance = raptor.distanceToSqr(player);
            if (distance < best) {
                best = distance;
                closest = player;
            }
        }
        return closest;
    }

    private boolean canTradeWith(Player player) {
        return !player.isSpectator() && raptor.isOfferedBribe(player) && raptor.hasLineOfSight(player);
    }
}
