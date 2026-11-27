package net.eeebsiekat.vintagehistory.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class RaptorConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue STEAL_CHANCE = BUILDER
            .comment("Chance (0-1) that a landed bite steals an item. 0 disables theft.")
            .defineInRange("stealChance", 0.35, 0.0, 1.0);

    public static final ModConfigSpec.IntValue PLAYER_THEFT_COOLDOWN = BUILDER
            .comment("Ticks before the same player can be robbed again (20 ticks = 1 second).")
            .defineInRange("playerTheftCooldown", 200, 0, 72000);

    public static final ModConfigSpec.BooleanValue STEAL_FROM_MOBS = BUILDER
            .comment("Whether raptors steal held items and armor from mobs they bite.")
            .define("stealFromMobs", true);

    public static final ModConfigSpec.BooleanValue ATTACK_MOBS = BUILDER
            .comment("Whether raptors attack non-player mobs. Players are always targeted.")
            .define("attackMobs", true);

    public static final ModConfigSpec.IntValue TRUCE_TICKS = BUILDER
            .comment("Ticks a raptor leaves players alone after a successful bribe.")
            .defineInRange("truceTicks", 6000, 0, 1728000);

    public static final ModConfigSpec.DoubleValue CHASE_SPEED = BUILDER
            .comment("Speed multiplier while chasing (vanilla zombies use 1.0).")
            .defineInRange("chaseSpeed", 1.3, 0.5, 3.0);

    public static final ModConfigSpec.IntValue PACK_SCALING_CAP = BUILDER
            .comment("Maximum number of packmates that add to a raptor's stats.")
            .defineInRange("packScalingCap", 8, 0, 32);

    public static final ModConfigSpec.DoubleValue PACK_DAMAGE_PER_MATE = BUILDER
            .comment("Bonus damage multiplier per packmate (0.10 = +10%).")
            .defineInRange("packDamagePerMate", 0.10, 0.0, 2.0);

    public static final ModConfigSpec.DoubleValue PACK_ARMOR_PER_MATE = BUILDER
            .comment("Bonus armor points per packmate.")
            .defineInRange("packArmorPerMate", 0.5, 0.0, 10.0);

    public static final ModConfigSpec SPEC = BUILDER.build();
}