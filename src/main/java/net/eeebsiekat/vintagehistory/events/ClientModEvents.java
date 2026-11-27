package net.eeebsiekat.vintagehistory.events;

import net.eeebsiekat.vintagehistory.VintageHistory;
import net.eeebsiekat.vintagehistory.entity.ModEntities;
import net.eeebsiekat.vintagehistory.entity.mudcat.MudcatRenderer;
import net.eeebsiekat.vintagehistory.entity.velociraptor.VelociraptorRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = VintageHistory.MOD_ID, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.VELOCIRAPTOR.get(), VelociraptorRenderer::new);
        event.registerEntityRenderer(ModEntities.MUDCAT.get(), MudcatRenderer::new);
    }
}
