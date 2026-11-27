package net.eeebsiekat.vintagehistory.entity.mudcat;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MudcatRenderer extends GeoEntityRenderer<Mudcat> {
    public MudcatRenderer(EntityRendererProvider.Context context) {
        super(context, new MudcatModel());
        this.shadowRadius = 0.6F;
    }
}