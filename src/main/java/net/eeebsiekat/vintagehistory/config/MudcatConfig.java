package net.eeebsiekat.vintagehistory.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class MudcatConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue EAT_BLOCKS = BUILDER
            .comment("If false, mudcats still graze and make fossils, but the mud and dirt they eat stays in place.")
            .define("eatBlocks", true);

    public static final ModConfigSpec.IntValue MEALS_TO_FILL = BUILDER
            .comment("Meals a mudcat eats before it settles down to digest.")
            .defineInRange("mealsToFill", 3, 1, 32);

    public static final ModConfigSpec.IntValue MEAL_COOLDOWN_MIN = BUILDER
            .comment("Shortest wait between meals, in seconds.")
            .defineInRange("mealCooldownMinSeconds", 30, 0, 3600);

    public static final ModConfigSpec.IntValue MEAL_COOLDOWN_MAX = BUILDER
            .comment("Longest wait between meals, in seconds.")
            .defineInRange("mealCooldownMaxSeconds", 90, 0, 3600);

    public static final ModConfigSpec.IntValue DIGEST_MIN = BUILDER
            .comment("Shortest digestion time once full, in seconds.")
            .defineInRange("digestMinSeconds", 30, 0, 3600);

    public static final ModConfigSpec.IntValue DIGEST_MAX = BUILDER
            .comment("Longest digestion time once full, in seconds.")
            .defineInRange("digestMaxSeconds", 60, 0, 3600);

    public static final ModConfigSpec.IntValue REST_AFTER_FOSSIL = BUILDER
            .comment("Seconds a mudcat rests after expelling a fossil before it gets hungry again.")
            .defineInRange("restAfterFossilSeconds", 30, 0, 3600);

    public static final ModConfigSpec SPEC = BUILDER.build();
}