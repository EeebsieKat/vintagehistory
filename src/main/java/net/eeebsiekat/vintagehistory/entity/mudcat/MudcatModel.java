package net.eeebsiekat.vintagehistory.entity.mudcat;

import net.eeebsiekat.vintagehistory.VintageHistory;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class MudcatModel extends DefaultedEntityGeoModel<Mudcat> {
    public MudcatModel() {
        super(ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "mudcat"));
    }
}