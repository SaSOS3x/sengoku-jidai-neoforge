package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.entity.BanditEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class BanditRenderer extends LivingEntityRenderer<BanditEntity, IllagerModel<BanditEntity>> {
    private static final ResourceLocation BANDIT_BASE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/bandit.png");

    public BanditRenderer(Context context) {
        super(context, new IllagerModel(context.bakeLayer(ModelLayers.VINDICATOR)), 0.5F);
        this.addLayer(new ItemInHandLayer(this, context.getItemInHandRenderer()));
    }

    public ResourceLocation getTextureLocation(BanditEntity entity) {
        return BANDIT_BASE;
    }

    protected boolean shouldShowName(BanditEntity entity) {
        return entity.hasCustomName() && this.entityRenderDispatcher.crosshairPickEntity == entity;
    }
}
