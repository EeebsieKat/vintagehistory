package net.eeebsiekat.vintagehistory.entity.velociraptor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

import javax.annotation.Nullable;

public class VelociraptorRenderer extends GeoEntityRenderer<Velociraptor> {
    private static final String JAW_ITEM_BONE = "jaw_item";
    private static final float ITEM_SCALE = 1.2F;
    private static final float ITEM_YAW = 0.0F;
    private static final float ITEM_PITCH = 90.0F;

    public VelociraptorRenderer(EntityRendererProvider.Context context) {
        super(context, new VelociraptorModel());
        addRenderLayer(new JawItemLayer(this));
    }

    @Override
    protected float getShadowRadius(Velociraptor entity) {
        return entity.getBbWidth() * 0.5F;
    }

    private static class JawItemLayer extends BlockAndItemGeoLayer<Velociraptor> {

        JawItemLayer(GeoRenderer<Velociraptor> renderer) {
            super(renderer);
        }

        @Nullable
        @Override
        protected ItemStack getStackForBone(GeoBone bone, Velociraptor raptor) {
            if (JAW_ITEM_BONE.equals(bone.getName()) && raptor.isCarryingLoot()) {
                return raptor.getStolenItem();
            }
            return null;
        }

        @Override
        protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, Velociraptor raptor) {
            return ItemDisplayContext.GROUND;
        }

        @Override
        protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack,
                                          Velociraptor raptor, MultiBufferSource bufferSource,
                                          float partialTick, int packedLight, int packedOverlay) {
            poseStack.mulPose(Axis.YP.rotationDegrees(ITEM_YAW));
            poseStack.mulPose(Axis.XP.rotationDegrees(ITEM_PITCH));
            poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
            super.renderStackForBone(poseStack, bone, stack, raptor, bufferSource,
                    partialTick, packedLight, packedOverlay);
        }
    }
}