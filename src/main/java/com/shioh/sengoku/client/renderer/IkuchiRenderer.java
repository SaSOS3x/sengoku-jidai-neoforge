package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.IkuchiModel;
import com.shioh.sengoku.entity.IkuchiEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class IkuchiRenderer extends LivingEntityRenderer<IkuchiEntity, IkuchiModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/ikuchi.png");

    public IkuchiRenderer(Context context) {
        super(context, new IkuchiModel(context.bakeLayer(IkuchiModel.LAYER_LOCATION)), 1.0F);
    }

    protected void scale(IkuchiEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(3.5F, 3.5F, 3.5F);
    }

    public ResourceLocation getTextureLocation(IkuchiEntity entity) {
        return TEXTURE;
    }

    protected boolean shouldShowName(IkuchiEntity entity) {
        return false;
    }
}
