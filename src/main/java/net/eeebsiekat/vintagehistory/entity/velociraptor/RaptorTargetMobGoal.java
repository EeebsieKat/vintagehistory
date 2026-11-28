package net.eeebsiekat.vintagehistory.entity.velociraptor;

import net.eeebsiekat.vintagehistory.config.RaptorConfig;
import net.eeebsiekat.vintagehistory.entity.tags.ModTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

public class RaptorTargetMobGoal extends NearestAttackableTargetGoal<LivingEntity> {
    private final Velociraptor raptor;

    public RaptorTargetMobGoal(Velociraptor raptor) {
        // randomInterval 10, mustSee true, mustReach true (skips fish and anything it can't path to)
        super(raptor, LivingEntity.class, 10, true, true, RaptorTargetMobGoal::isPrey);
        this.raptor = raptor;
    }

    private static boolean isPrey(LivingEntity target) {
        return !(target instanceof Player)
                && !(target instanceof Velociraptor)
                && !target.getType().is(ModTags.RAPTOR_IGNORES);
    }

    @Override
    public boolean canUse() {
        return RaptorConfig.ATTACK_MOBS.get() && !raptor.isBaby() && !raptor.isAsleep() && !raptor.isCarryingLoot() && super.canUse();
    }
}
