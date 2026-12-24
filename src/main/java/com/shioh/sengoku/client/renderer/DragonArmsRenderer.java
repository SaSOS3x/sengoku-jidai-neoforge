package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.DragonArmsModel;
import com.shioh.sengoku.entity.DragonArmsEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class DragonArmsRenderer extends LivingEntityRenderer<DragonArmsEntity, DragonArmsModel> {
    private static final ResourceLocation DRAGON_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon.png");

    public DragonArmsRenderer(Context context) {
        super(context, new DragonArmsModel(context.bakeLayer(DragonArmsModel.LAYER_LOCATION)), 0.9F);
    }

    protected void scale(DragonArmsEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.5F, 1.5F, 1.5F);
    }

    public ResourceLocation getTextureLocation(DragonArmsEntity entity) {
        return DRAGON_TEXTURE;
    }

    protected boolean shouldShowName(DragonArmsEntity entity) {
        return false;
    }
}
