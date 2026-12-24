package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.client.model.NingyoModel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

@OnlyIn(Dist.CLIENT)
public class NingyoRenderer extends MobRenderer {
    private static final ResourceLocation TEXTURE = SengokuNeoForge.asId("textures/entity/ningyo.png");

    public NingyoRenderer(Context context) {
        super(context, new NingyoModel(context.bakeLayer(NingyoModel.LAYER_LOCATION)), 0.5F);
    }

    public ResourceLocation getTextureLocation(Entity entity) {
        return TEXTURE;
    }
}
