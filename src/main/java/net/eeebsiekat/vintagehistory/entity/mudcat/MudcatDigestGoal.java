package net.eeebsiekat.vintagehistory.entity.mudcat;

import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class MudcatDigestGoal extends Goal {
    private final Mudcat mudcat;

    public MudcatDigestGoal(Mudcat mudcat) {
        this.mudcat = mudcat;
        // MOVE only, so it can still turn to watch you while it sits there.
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return mudcat.isDigesting();
    }

    @Override
    public boolean canContinueToUse() {
        return mudcat.isDigesting();
    }

    @Override
    public void start() {
        mudcat.getNavigation().stop();
        mudcat.setMudcatState(MudcatState.DIGESTING);
    }

    @Override
    public void stop() {
        if (mudcat.getMudcatState() == MudcatState.DIGESTING) {
            mudcat.setMudcatState(MudcatState.IDLE);
        }
    }
}