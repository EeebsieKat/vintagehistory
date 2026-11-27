package net.eeebsiekat.vintagehistory.entity.velociraptor;

import net.eeebsiekat.vintagehistory.sound.ModSounds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class RaptorAlertGoal extends Goal {
    private static final int HISS_TICKS = 20;
    private static final int HISS_STAGGER = 8;
    private static final int HISS_SOUND_DELAY = 4;

    private final Velociraptor raptor;
    private int ticksLeft;
    private int soundAtTick;

    public RaptorAlertGoal(Velociraptor raptor) {
        this.raptor = raptor;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return raptor.getRaptorState() == RaptorState.ALERT;
    }

    @Override
    public boolean canContinueToUse() {
        return raptor.getRaptorState() == RaptorState.ALERT;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        ticksLeft = HISS_TICKS + raptor.getRandom().nextInt(HISS_STAGGER);
        soundAtTick = ticksLeft - HISS_SOUND_DELAY;
        raptor.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = raptor.getTarget();
        if (target == null || !target.isAlive()) {
            raptor.setRaptorState(RaptorState.IDLE);
            return;
        }

        raptor.getNavigation().stop();
        raptor.getLookControl().setLookAt(target, 30.0F, 30.0F);

        ticksLeft--;
        if (ticksLeft == soundAtTick) {
            raptor.playSound(ModSounds.RAPTOR_HISS.get(), 1.0F, 0.9F + raptor.getRandom().nextFloat() * 0.2F);
        }
        if (ticksLeft <= 0) {
            raptor.setRaptorState(RaptorState.HUNTING);
        }
    }
}
