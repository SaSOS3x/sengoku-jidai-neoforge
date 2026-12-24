package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.UmiBozuModel;
import com.shioh.sengoku.entity.UmiBozuEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class UmiBozuRenderer extends LivingEntityRenderer<UmiBozuEntity, UmiBozuModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/umi_bozu.png");

    public UmiBozuRenderer(Context context) {
        super(context, new UmiBozuModel(context.bakeLayer(UmiBozuModel.LAYER_LOCATION)), 2.5F);
    }

    protected void scale(UmiBozuEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(4.5F, 4.5F, 4.5F);
    }

    public ResourceLocation getTextureLocation(UmiBozuEntity entity) {
        return TEXTURE;
    }

    protected boolean shouldShowName(UmiBozuEntity entity) {
        return false;
    }
}
