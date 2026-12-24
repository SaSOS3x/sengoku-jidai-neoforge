package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.client.model.UmiInuModel;
import com.shioh.sengoku.entity.UmiInuEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@OnlyIn(Dist.CLIENT)
public class UmiInuRenderer extends MobRenderer {
    private static final ResourceLocation TEXTURE = SengokuNeoForge.asId("textures/entity/umi_inu.png");
    private static final ResourceLocation TEXTURE_AGGRO = SengokuNeoForge.asId("textures/entity/umi_inu_aggro.png");

    public UmiInuRenderer(Context context) {
        super(context, new UmiInuModel(context.bakeLayer(UmiInuModel.LAYER_LOCATION)), 0.7F);

        try {
            this.layers.clear();
        } catch (Throwable var3) {
        }
    }

    public ResourceLocation getTextureLocation(Entity entity) {
        try {
            if (entity instanceof UmiInuEntity u && u.getTarget() != null) {
                return TEXTURE_AGGRO;
            }
        } catch (Throwable var3) {
        }

        return TEXTURE;
    }

    protected void scale(LivingEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.5F, 1.5F, 1.5F);
    }
}
