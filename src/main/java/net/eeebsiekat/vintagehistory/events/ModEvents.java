package net.eeebsiekat.vintagehistory.events;

import net.eeebsiekat.vintagehistory.VintageHistory;
import net.eeebsiekat.vintagehistory.entity.ModEntities;
import net.eeebsiekat.vintagehistory.entity.mudcat.Mudcat;
import net.eeebsiekat.vintagehistory.entity.velociraptor.Velociraptor;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

@EventBusSubscriber(modid = VintageHistory.MOD_ID)
public class ModEvents {
    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.VELOCIRAPTOR.get(), Velociraptor.createAttributes().build());
        event.put(ModEntities.MUDCAT.get(), Mudcat.createAttributes().build());
    }

    @SubscribeEvent
    public static void onSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntities.VELOCIRAPTOR.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Velociraptor::checkRaptorSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MUDCAT.get(),
                SpawnPlacementTypes.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mudcat::checkMudcatSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
