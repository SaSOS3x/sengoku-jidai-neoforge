package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.client.model.YukiOnnaModel;
import com.shioh.sengoku.entity.YukiOnnaEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class YukiOnnaRenderer extends MobRenderer<YukiOnnaEntity, YukiOnnaModel> {
    private static final ResourceLocation YUKI_ONNA_TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/yuki_onna.png");
    private static final ResourceLocation YUKI_ONNA_AGGRO_TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/yuki_onna_aggro.png");

    public YukiOnnaRenderer(Context context) {
        super(context, new YukiOnnaModel(context.bakeLayer(YukiOnnaModel.LAYER_LOCATION)), 0.5F);
    }

    public ResourceLocation getTextureLocation(YukiOnnaEntity entity) {
        return !entity.isAggressive() && entity.getTarget() == null ? YUKI_ONNA_TEXTURE : YUKI_ONNA_AGGRO_TEXTURE;
    }
}
