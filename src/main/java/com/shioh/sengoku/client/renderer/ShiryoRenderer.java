package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.entity.ShiryoEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class ShiryoRenderer extends MobRenderer<ShiryoEntity, VillagerModel<ShiryoEntity>> {
    private static final ResourceLocation TEXTURE = SengokuNeoForge.asId("textures/entity/shiryo.png");

    public ShiryoRenderer(Context context) {
        super(context, new VillagerModel(context.bakeLayer(ModelLayers.VILLAGER)), 0.5F);
    }

    public ResourceLocation getTextureLocation(ShiryoEntity entity) {
        return TEXTURE;
    }

    protected RenderType getRenderType(ShiryoEntity entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        return RenderType.entityTranslucent(TEXTURE);
    }
}
