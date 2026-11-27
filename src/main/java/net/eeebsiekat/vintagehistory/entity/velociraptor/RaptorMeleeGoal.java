package net.eeebsiekat.vintagehistory.entity.velociraptor;

import net.eeebsiekat.vintagehistory.config.RaptorConfig;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

public class RaptorMeleeGoal extends MeleeAttackGoal {
    private final Velociraptor raptor;

    public RaptorMeleeGoal(Velociraptor raptor) {
        super(raptor, RaptorConfig.CHASE_SPEED.get(), true);
        this.raptor = raptor;
    }

    @Override
    public boolean canUse() {
        return raptor.getRaptorState() == RaptorState.HUNTING && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return raptor.getRaptorState() == RaptorState.HUNTING && super.canContinueToUse();
    }
}
