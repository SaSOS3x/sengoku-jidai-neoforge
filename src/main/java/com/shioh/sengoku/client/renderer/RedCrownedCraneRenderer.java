package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.RedCrownedCraneModel;
import com.shioh.sengoku.entity.RedCrownedCraneEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class RedCrownedCraneRenderer extends MobRenderer<RedCrownedCraneEntity, RedCrownedCraneModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/red_crowned_crane.png");
    private static final ResourceLocation BABY_TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/red_crowned_crane_baby.png");

    public RedCrownedCraneRenderer(Context context) {
        super(context, new RedCrownedCraneModel(context.bakeLayer(RedCrownedCraneModel.LAYER_LOCATION)), 0.5F);
    }

    public ResourceLocation getTextureLocation(RedCrownedCraneEntity entity) {
        return entity.isBaby() ? BABY_TEXTURE : TEXTURE;
    }

    public void render(RedCrownedCraneEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        try {
            if (entity.isBaby()) {
                float babyScale = 0.6F;
                poseStack.scale(0.6F, 0.6F, 0.6F);
                poseStack.translate(0.0, 0.04799999713897705, 0.0);
            } else {
                float adultScale = 0.75F;
                poseStack.scale(0.75F, 0.75F, 0.75F);
                poseStack.translate(0.0, 0.03, 0.0);
            }

            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        } finally {
            poseStack.popPose();
        }
    }
}
