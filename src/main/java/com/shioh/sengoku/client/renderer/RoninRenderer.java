package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.RoninModel;
import com.shioh.sengoku.entity.RoninEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;

@OnlyIn(Dist.CLIENT)
public class RoninRenderer extends MobRenderer<RoninEntity, RoninModel> {
    private static final ResourceLocation RONIN_BASE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/ronin.png");
    private static final ResourceLocation RONIN_ELITE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/ronin_elite.png");
    private static final double SENGOKU_ELITE_HEALTH_THRESHOLD = 59.9;

    public RoninRenderer(Context context) {
        super(context, new RoninModel(context.bakeLayer(RoninModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new ItemInHandLayer(this, context.getItemInHandRenderer()));
        this.addLayer(new RoninPlayerAnimLayer(this));
    }

    public ResourceLocation getTextureLocation(RoninEntity entity) {
        return entity.getAttributeValue(Attributes.MAX_HEALTH) >= 59.9 ? RONIN_ELITE : RONIN_BASE;
    }

    public void render(RoninEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        try {
            if (entity.getAttributeValue(Attributes.MAX_HEALTH) >= 59.9) {
                poseStack.scale(1.08F, 1.08F, 1.08F);
            }

            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        } finally {
            poseStack.popPose();
        }
    }
}
