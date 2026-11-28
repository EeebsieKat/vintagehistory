package net.eeebsiekat.vintagehistory.entity.velociraptor;

import net.eeebsiekat.vintagehistory.VintageHistory;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class VelociraptorModel extends GeoModel<Velociraptor> {

    private static final ResourceLocation ADULT_MODEL = ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "geo/entity/velociraptor.geo.json");
    private static final ResourceLocation BABY_MODEL = ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "geo/entity/velociraptor_baby.geo.json");

    private static final ResourceLocation ADULT_TEXTURE = ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "textures/entity/velociraptor.png");
    private static final ResourceLocation BABY_TEXTURE = ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "textures/entity/velociraptor_baby.png");

    private static final ResourceLocation ADULT_ANIMATION = ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "animations/entity/velociraptor.animation.json");
    private static final ResourceLocation BABY_ANIMATION = ResourceLocation.fromNamespaceAndPath(VintageHistory.MOD_ID, "animations/entity/velociraptor_baby.animation.json");

    @Override
    public ResourceLocation getModelResource(Velociraptor animatable) {
        return animatable.isBaby() ? BABY_MODEL : ADULT_MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(Velociraptor animatable) {
        return animatable.isBaby() ? BABY_TEXTURE : ADULT_TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(Velociraptor animatable) {
        return animatable.isBaby() ? BABY_ANIMATION : ADULT_ANIMATION;
    }
}