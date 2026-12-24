package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.client.model.HitotsumeNyudoModel;
import com.shioh.sengoku.entity.HitotsumeNyudoEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class HitotsumeNyudoRenderer extends MobRenderer<HitotsumeNyudoEntity, HitotsumeNyudoModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/hitotsume_nyudo.png");

    public HitotsumeNyudoRenderer(Context context) {
        super(context, new HitotsumeNyudoModel(context.bakeLayer(HitotsumeNyudoModel.LAYER_LOCATION)), 1.0F);
    }

    public ResourceLocation getTextureLocation(HitotsumeNyudoEntity entity) {
        return TEXTURE;
    }
}
