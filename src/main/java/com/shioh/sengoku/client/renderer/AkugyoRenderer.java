package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.client.model.AkugyoModel;
import com.shioh.sengoku.entity.AkugyoEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@OnlyIn(Dist.CLIENT)
public class AkugyoRenderer extends MobRenderer {
    private static final ResourceLocation TEXTURE = SengokuNeoForge.asId("textures/entity/akugyo.png");
    private static final ResourceLocation TEXTURE_AGGRO = SengokuNeoForge.asId("textures/entity/akugyo_aggro.png");

    public AkugyoRenderer(Context context) {
        super(context, new AkugyoModel(context.bakeLayer(AkugyoModel.LAYER_LOCATION)), 2.5F);

        try {
            this.layers.clear();
        } catch (Throwable var3) {
        }
    }

    public ResourceLocation getTextureLocation(Entity entity) {
        try {
            if (entity instanceof AkugyoEntity ak && ak.getTarget() != null && !ak.isReturningToCenter()) {
                return TEXTURE_AGGRO;
            }
        } catch (Throwable var3) {
        }

        return TEXTURE;
    }

    protected void scale(LivingEntity entity, PoseStack poseStack, float partialTickTime) {
        float scale = 2.6F;
        poseStack.scale(scale, scale, scale);
    }
}
