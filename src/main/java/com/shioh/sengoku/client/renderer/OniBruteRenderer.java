package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.client.model.OniBruteModel;
import com.shioh.sengoku.entity.OniBruteEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class OniBruteRenderer extends MobRenderer<OniBruteEntity, OniBruteModel> {
    private static final ResourceLocation TEXTURE = SengokuNeoForge.asId("textures/entity/oni_brute.png");

    public OniBruteRenderer(Context context) {
        super(context, new OniBruteModel(context.bakeLayer(OniBruteModel.LAYER_LOCATION)), 1.6F);
        this.addLayer(new ItemInHandLayer(this, context.getItemInHandRenderer()));
    }

    public ResourceLocation getTextureLocation(OniBruteEntity entity) {
        return TEXTURE;
    }

    protected void scale(OniBruteEntity entity, PoseStack poseStack, float partialTickTime) {
        float scale = 1.8F;
        poseStack.scale(scale, scale, scale);
    }
}
