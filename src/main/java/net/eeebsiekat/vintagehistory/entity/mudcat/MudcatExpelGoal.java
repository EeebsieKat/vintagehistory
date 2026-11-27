package net.eeebsiekat.vintagehistory.entity.mudcat;

import net.eeebsiekat.vintagehistory.sound.ModSounds;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.EnumSet;

public class MudcatExpelGoal extends Goal {
    private static final int EXPEL_TICKS = 30;   // match the length of your "expel" animation
    private static final int DROP_TICK = 18;     // the frame where the fossil pops out

    private final Mudcat mudcat;
    private int elapsed;

    public MudcatExpelGoal(Mudcat mudcat) {
        this.mudcat = mudcat;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return mudcat.isReadyToExpel();
    }

    // Own timer, because the fossil drop resets the entity's digestion state mid-animation.
    @Override
    public boolean canContinueToUse() {
        return elapsed < EXPEL_TICKS;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        elapsed = 0;
        mudcat.getNavigation().stop();
        mudcat.setMudcatState(MudcatState.EXPELLING);
    }

    @Override
    public void stop() {
        if (mudcat.getMudcatState() == MudcatState.EXPELLING) {
            mudcat.setMudcatState(MudcatState.IDLE);
        }
    }

    @Override
    public void tick() {
        elapsed++;
        mudcat.getNavigation().stop();
        if (elapsed == DROP_TICK) {
            expel();
        }
    }

    private void expel() {
        if (!(mudcat.level() instanceof ServerLevel level)) {
            return;
        }

        LootTable table = level.getServer().reloadableRegistries().getLootTable(Mudcat.FOSSIL_LOOT);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, mudcat.position())
                .withParameter(LootContextParams.THIS_ENTITY, mudcat)
                .create(LootContextParamSets.GIFT);

        // Straight out the back. If your model's tail is the other end, negate both.
        double rad = Math.toRadians(mudcat.yBodyRot);
        double backX = Math.sin(rad);
        double backZ = -Math.cos(rad);

        for (ItemStack stack : table.getRandomItems(params)) {
            ItemEntity drop = new ItemEntity(level,
                    mudcat.getX() + backX * 0.7, mudcat.getY() + 0.2, mudcat.getZ() + backZ * 0.7,
                    stack, backX * 0.1, 0.15, backZ * 0.1);
            drop.setDefaultPickUpDelay();
            level.addFreshEntity(drop);
        }

        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()),
                mudcat.getX() + backX * 0.7, mudcat.getY() + 0.2, mudcat.getZ() + backZ * 0.7,
                12, 0.3, 0.1, 0.3, 0.05);
        mudcat.playSound(ModSounds.MUDCAT_EXPEL.get(), 1.0F, 0.9F + mudcat.getRandom().nextFloat() * 0.2F);

        mudcat.onFossilExpelled();
    }
}