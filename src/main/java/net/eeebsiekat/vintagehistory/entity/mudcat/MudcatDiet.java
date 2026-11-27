package net.eeebsiekat.vintagehistory.entity.mudcat;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.Map;

public final class MudcatDiet {

    // result: what the block becomes. penalty: added to the distance score, so a mudcat
    // prefers mud and roots, and only goes for dirt when nothing better is close by.
    private record Meal(Block result, int penalty) {}

    private static final Map<Block, Meal> MEALS = Map.of(
            Blocks.MUD, new Meal(Blocks.DIRT, 0),
            Blocks.MUDDY_MANGROVE_ROOTS, new Meal(Blocks.MANGROVE_ROOTS, 0),
            Blocks.DIRT, new Meal(Blocks.COARSE_DIRT, 36)
    );

    private MudcatDiet() {}

    public static boolean isMeal(BlockState state) {
        return MEALS.containsKey(state.getBlock());
    }

    // -1 means inedible.
    public static int getPenalty(BlockState state) {
        Meal meal = MEALS.get(state.getBlock());
        return meal == null ? -1 : meal.penalty();
    }

    @Nullable
    public static BlockState getLeftover(BlockState state) {
        Meal meal = MEALS.get(state.getBlock());
        return meal == null ? null : meal.result().defaultBlockState();
    }
}