package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.SengokuNeoForge;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.model.GuardianModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

@OnlyIn(Dist.CLIENT)
public class KamiikeHimeRenderer extends MobRenderer {
    private static final ResourceLocation TEXTURE = SengokuNeoForge.asId("textures/entity/kamiike_hime.png");

    public KamiikeHimeRenderer(Context context) {
        super(context, new GuardianModel(context.bakeLayer(ModelLayers.GUARDIAN)), 0.5F);
    }

    public ResourceLocation getTextureLocation(Entity entity) {
        return TEXTURE;
    }
}
