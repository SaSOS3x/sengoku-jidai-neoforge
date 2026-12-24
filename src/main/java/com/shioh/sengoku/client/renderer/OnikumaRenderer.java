package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.client.model.OnikumaModel;
import com.shioh.sengoku.entity.OnikumaEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class OnikumaRenderer extends MobRenderer<OnikumaEntity, OnikumaModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/onikuma.png");

    public OnikumaRenderer(Context context) {
        super(context, new OnikumaModel(context.bakeLayer(OnikumaModel.LAYER_LOCATION)), 0.7F);
    }

    public ResourceLocation getTextureLocation(OnikumaEntity entity) {
        return TEXTURE;
    }
}
