package net.eeebsiekat.vintagehistory.entity.velociraptor;

import net.eeebsiekat.vintagehistory.VintageHistory;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class VelociraptorModel extends DefaultedEntityGeoModel<Velociraptor> {
    public VelociraptorModel() {
        super(ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "velociraptor"));
    }
}
