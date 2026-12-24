package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.IkuchiPartModel;
import com.shioh.sengoku.entity.IkuchiPartEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class IkuchiPartRenderer extends LivingEntityRenderer<IkuchiPartEntity, IkuchiPartModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/ikuchi_part.png");

    public IkuchiPartRenderer(Context context) {
        super(context, new IkuchiPartModel(context.bakeLayer(IkuchiPartModel.LAYER_LOCATION)), 0.8F);
    }

    protected void scale(IkuchiPartEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(3.3F, 3.3F, 3.3F);
    }

    public ResourceLocation getTextureLocation(IkuchiPartEntity entity) {
        return TEXTURE;
    }

    protected boolean shouldShowName(IkuchiPartEntity entity) {
        return false;
    }
}
