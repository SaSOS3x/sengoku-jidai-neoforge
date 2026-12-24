package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.client.model.WarlordModel;
import com.shioh.sengoku.entity.WarlordEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class WarlordRenderer extends MobRenderer<WarlordEntity, WarlordModel> {
    private static final ResourceLocation WARLORD_BASE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/warlord.png");
    private static final ResourceLocation WARLORD_ENRAGED = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/warlord_enraged.png");

    public WarlordRenderer(Context context) {
        super(context, new WarlordModel(context.bakeLayer(WarlordModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new WarlordItemLayer(this, context.getItemInHandRenderer()));
    }

    public ResourceLocation getTextureLocation(WarlordEntity entity) {
        try {
            if (entity.isPhaseTwo()) {
                return WARLORD_ENRAGED;
            }
        } catch (Throwable var3) {
        }

        return WARLORD_BASE;
    }
}
