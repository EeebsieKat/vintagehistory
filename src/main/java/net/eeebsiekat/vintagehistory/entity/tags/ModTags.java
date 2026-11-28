package net.eeebsiekat.vintagehistory.entity.tags;

import net.eeebsiekat.vintagehistory.VintageHistory;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

public class ModTags {
    public static final TagKey<Item> RAPTOR_UNSTEALABLE = TagKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "raptor_unstealable"));

    public static final TagKey<Item> RAPTOR_BRIBES = TagKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "raptor_bribes"));

    public static final TagKey<EntityType<?>> RAPTOR_IGNORES = TagKey.create(
            Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "raptor_ignores"));

    public static final TagKey<Item> RAPTOR_FOOD = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "raptor_food"));
}
