package net.eeebsiekat.vintagehistory.entity.velociraptor;

import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

public class RaptorTargetPlayerGoal extends NearestAttackableTargetGoal<Player> {
    private final Velociraptor raptor;

    public RaptorTargetPlayerGoal(Velociraptor raptor) {
        super(raptor, Player.class, true);
        this.raptor = raptor;
    }

    @Override
    public boolean canUse() {
        return !raptor.isAsleep()
                && !raptor.isBaby()
                && !raptor.isCarryingLoot()
                && !raptor.hasTruce()
                && super.canUse();
    }
}
