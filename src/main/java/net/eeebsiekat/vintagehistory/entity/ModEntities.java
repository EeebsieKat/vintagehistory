package net.eeebsiekat.vintagehistory.entity;

import net.eeebsiekat.vintagehistory.VintageHistory;
import net.eeebsiekat.vintagehistory.entity.mudcat.Mudcat;
import net.eeebsiekat.vintagehistory.entity.velociraptor.Velociraptor;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, VintageHistory.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<Velociraptor>> VELOCIRAPTOR =
            ENTITIES.register("velociraptor", () -> EntityType.Builder
                    .of(Velociraptor::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.0F)
                    .clientTrackingRange(8)
                    .build("velociraptor"));

    public static final DeferredHolder<EntityType<?>, EntityType<Mudcat>> MUDCAT =
            ENTITIES.register("mudcat", () -> EntityType.Builder
                    .of(Mudcat::new, MobCategory.CREATURE)
                    .sized(1.1F, 0.2F)
                    .eyeHeight(0.3F)
                    .clientTrackingRange(8)
                    .build("mudcat"));

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
    }
}
