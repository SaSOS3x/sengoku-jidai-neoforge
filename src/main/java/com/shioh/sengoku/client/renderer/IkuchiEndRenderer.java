package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.IkuchiEndModel;
import com.shioh.sengoku.entity.IkuchiEndEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class IkuchiEndRenderer extends LivingEntityRenderer<IkuchiEndEntity, IkuchiEndModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/ikuchi_end.png");

    public IkuchiEndRenderer(Context context) {
        super(context, new IkuchiEndModel(context.bakeLayer(IkuchiEndModel.LAYER_LOCATION)), 0.8F);
    }

    protected void scale(IkuchiEndEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(3.1F, 3.1F, 3.1F);
    }

    public ResourceLocation getTextureLocation(IkuchiEndEntity entity) {
        return TEXTURE;
    }

    protected boolean shouldShowName(IkuchiEndEntity entity) {
        return false;
    }
}
