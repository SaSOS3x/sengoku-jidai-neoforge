package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.GoryoModel;
import com.shioh.sengoku.entity.GoryoEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;

@OnlyIn(Dist.CLIENT)
public class GoryoRenderer extends MobRenderer<GoryoEntity, GoryoModel> {
    private static final ResourceLocation GORYO_TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/goryo.png");
    private static final ResourceLocation GORYO_ELITE_TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/goryo_elite.png");
    private static final double SENGOKU_ELITE_HEALTH_THRESHOLD = 49.9;

    public GoryoRenderer(Context context) {
        super(context, new GoryoModel(context.bakeLayer(GoryoModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new ItemInHandLayer(this, context.getItemInHandRenderer()));
        this.addLayer(new GoryoTranslucentLayer(this, context.getModelSet()));
    }

    public ResourceLocation getTextureLocation(GoryoEntity entity) {
        return entity.getAttributeValue(Attributes.MAX_HEALTH) >= 49.9 ? GORYO_ELITE_TEXTURE : GORYO_TEXTURE;
    }

    public void render(GoryoEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        try {
            if (entity.getAttributeValue(Attributes.MAX_HEALTH) >= 49.9) {
                poseStack.scale(1.08F, 1.08F, 1.08F);
            }

            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        } finally {
            poseStack.popPose();
        }
    }

    protected RenderType getRenderType(GoryoEntity entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        ResourceLocation texture = this.getTextureLocation(entity);
        return RenderType.entityTranslucent(texture);
    }
}
