package net.eeebsiekat.vintagehistory.entity.velociraptor;

import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.player.Player;

public class RaptorFleeGoal extends AvoidEntityGoal<Player> {
    private static final float FLEE_RANGE = 20.0F;
    private static final double WALK_SPEED = 1.3;
    private static final double SPRINT_SPEED = 1.6;

    private final Velociraptor raptor;

    public RaptorFleeGoal(Velociraptor raptor) {
        super(raptor, Player.class, EntitySelector.NO_CREATIVE_OR_SPECTATOR::test,
                FLEE_RANGE, WALK_SPEED, SPRINT_SPEED, EntitySelector.NO_SPECTATORS::test);
        this.raptor = raptor;
    }

    @Override
    public boolean canUse() {
        return raptor.isCarryingLoot() && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return raptor.isCarryingLoot() && super.canContinueToUse();
    }
}
