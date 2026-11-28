package net.eeebsiekat.vintagehistory.block;

import net.eeebsiekat.vintagehistory.VintageHistory;
import net.eeebsiekat.vintagehistory.block.custom.VeloEggBlock;
import net.eeebsiekat.vintagehistory.item.ModItems;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(VintageHistory.MOD_ID);

    public static final DeferredBlock<Block> VELO_NEST = BLOCKS.register("velo_nest",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BROWN)
                    .strength(0.8F)
                    .sound(SoundType.GRAVEL)
                    .noOcclusion())); // your model has gaps (feathers, eggs)

    public static final DeferredBlock<VeloEggBlock> VELO_EGG = BLOCKS.register("velo_egg",
            () -> new VeloEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.CROP)
                    .randomTicks()));

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        // block items go through your existing ITEMS register so the creative tab picks them up automatically
        ModItems.ITEMS.registerSimpleBlockItem(VELO_NEST);
        ModItems.ITEMS.registerSimpleBlockItem(VELO_EGG);
    }
}
