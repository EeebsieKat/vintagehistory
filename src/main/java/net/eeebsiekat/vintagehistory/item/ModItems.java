package net.eeebsiekat.vintagehistory.item;

import net.eeebsiekat.vintagehistory.VintageHistory;
import net.eeebsiekat.vintagehistory.entity.ModEntities;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(VintageHistory.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, VintageHistory.MOD_ID);

    public static final DeferredItem<Item> FLYER_FOSSIL = ITEMS.registerSimpleItem("flyer_fossil");
    public static final DeferredItem<Item> CARNIVORE_FOSSIL = ITEMS.registerSimpleItem("carnivore_fossil");
    public static final DeferredItem<Item> HERBIVORE_FOSSIL = ITEMS.registerSimpleItem("herbivore_fossil");
    public static final DeferredItem<Item> AQUATIC_FOSSIL = ITEMS.registerSimpleItem("aquatic_fossil");
    public static final DeferredItem<Item> INSECT_FOSSIL = ITEMS.registerSimpleItem("insect_fossil");

    public static final DeferredItem<Item> MUDCAT_SPAWN_EGG = ITEMS.register("mudcat_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MUDCAT, 0x3D2B3A, 0x8A5D6E, new Item.Properties()));
    public static final DeferredItem<Item> VELOCIRAPTOR_SPAWN_EGG = ITEMS.register("velociraptor_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.VELOCIRAPTOR, 0x1A2036, 0xC9B88A, new Item.Properties()));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.vintagehistory"))
                    .icon(() -> new ItemStack(HERBIVORE_FOSSIL.get()))
                    .displayItems((parameters, output) ->
                            ITEMS.getEntries().forEach(entry -> output.accept(entry.get())))
                    .build());

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
    }
}