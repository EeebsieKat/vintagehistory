package net.eeebsiekat.vintagehistory.block.custom;

import net.eeebsiekat.vintagehistory.entity.ModEntities;
import net.eeebsiekat.vintagehistory.entity.velociraptor.Velociraptor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class VeloEggBlock extends Block {

    public VeloEggBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) != 0) {
            return;
        }
        level.removeBlock(pos, false);
        level.playSound(null, pos, SoundEvents.TURTLE_EGG_CRACK, SoundSource.BLOCKS, 1.0F, 0.8F);

        Velociraptor baby = ModEntities.VELOCIRAPTOR.get().create(level);
        if (baby != null) {
            baby.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
            baby.setPersistenceRequired();
            baby.setBaby(true);
            level.addFreshEntity(baby);
            level.sendParticles(ParticleTypes.HEART,
                    pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 5, 0.3, 0.3, 0.3, 0.0);
        }
    }
}
