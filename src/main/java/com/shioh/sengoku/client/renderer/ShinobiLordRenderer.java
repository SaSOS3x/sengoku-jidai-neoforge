package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.entity.ShinobiLordEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class ShinobiLordRenderer extends IllagerRenderer<ShinobiLordEntity> {
    private static final ResourceLocation SHINOBI_LORD_TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/shinobi_lord.png");
    private static final ResourceLocation SHINOBI_LORD_ENRAGED_TEXTURE = ResourceLocation.fromNamespaceAndPath(
        "sengoku", "textures/entity/shinobi_lord_enraged.png"
    );

    public ShinobiLordRenderer(Context context) {
        super(context, new IllagerModel(context.bakeLayer(ModelLayers.VINDICATOR)), 0.5F);
        this.addLayer(new ItemInHandLayer(this, context.getItemInHandRenderer()));
    }

    protected void scale(ShinobiLordEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.2F, 1.2F, 1.2F);
    }

    public ResourceLocation getTextureLocation(ShinobiLordEntity entity) {
        try {
            if (entity.isPhaseTwo()) {
                return SHINOBI_LORD_ENRAGED_TEXTURE;
            }
        } catch (Throwable var3) {
        }

        return SHINOBI_LORD_TEXTURE;
    }
}
