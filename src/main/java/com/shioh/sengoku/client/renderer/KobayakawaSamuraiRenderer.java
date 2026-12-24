package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.SamuraiModel;
import com.shioh.sengoku.entity.KobayakawaSamuraiEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;

@OnlyIn(Dist.CLIENT)
public class KobayakawaSamuraiRenderer extends MobRenderer<KobayakawaSamuraiEntity, SamuraiModel<KobayakawaSamuraiEntity>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/kobayakawa_samurai.png");
    private static final ResourceLocation ELITE_TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/kobayakawa_samurai_elite.png");
    private static final double SENGOKU_ELITE_HEALTH_THRESHOLD = 47.9;

    public KobayakawaSamuraiRenderer(Context context) {
        super(context, new SamuraiModel(context.bakeLayer(SamuraiModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new ItemInHandLayer(this, context.getItemInHandRenderer()));
    }

    public ResourceLocation getTextureLocation(KobayakawaSamuraiEntity entity) {
        return entity.getAttributeValue(Attributes.MAX_HEALTH) >= 47.9 ? ELITE_TEXTURE : TEXTURE;
    }

    public void render(KobayakawaSamuraiEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        if (entity.getAttributeValue(Attributes.MAX_HEALTH) >= 47.9) {
            poseStack.scale(1.08F, 1.08F, 1.08F);
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        poseStack.popPose();
    }
}
