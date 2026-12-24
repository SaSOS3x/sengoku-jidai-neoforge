package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.MacaqueModel;
import com.shioh.sengoku.entity.MacaqueEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class MacaqueRenderer extends MobRenderer<MacaqueEntity, MacaqueModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/macaque.png");

    public MacaqueRenderer(Context context) {
        super(context, new MacaqueModel(context.bakeLayer(MacaqueModel.LAYER_LOCATION)), 0.4F);
    }

    public ResourceLocation getTextureLocation(MacaqueEntity entity) {
        return TEXTURE;
    }

    public void render(MacaqueEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        try {
            if (entity.isBaby()) {
                float babyScale = 0.6F;
                poseStack.scale(0.6F, 0.6F, 0.6F);
                poseStack.translate(0.0, 0.04799999713897705, 0.0);
            }

            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        } finally {
            poseStack.popPose();
        }
    }
}
