package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shioh.sengoku.client.model.GoryoModel;
import com.shioh.sengoku.entity.GoryoEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;

@OnlyIn(Dist.CLIENT)
public class GoryoTranslucentLayer extends RenderLayer<GoryoEntity, GoryoModel> {
    private static final ResourceLocation GORYO_OUTER_TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/goryo_outer.png");
    private static final ResourceLocation GORYO_OUTER_ELITE_TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/goryo_outer_elite.png");
    private final GoryoModel model;

    public GoryoTranslucentLayer(RenderLayerParent<GoryoEntity, GoryoModel> parent, EntityModelSet modelSet) {
        super(parent);
        this.model = new GoryoModel(modelSet.bakeLayer(GoryoModel.LAYER_LOCATION));
    }

    public void render(
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        GoryoEntity entity,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        if (!entity.isInvisible()) {
            ((GoryoModel)this.getParentModel()).copyPropertiesTo(this.model);
            this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            boolean isElite = entity.getAttributeValue(Attributes.MAX_HEALTH) >= 47.9 || entity.getTags().contains("sengoku_elite");
            ResourceLocation outerTexture = isElite ? GORYO_OUTER_ELITE_TEXTURE : GORYO_OUTER_TEXTURE;
            VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(outerTexture));
            int alpha = 102;
            int red = 255;
            int green = 255;
            int blue = 255;
            int color = alpha << 24 | red << 16 | green << 8 | blue;
            this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, color);
        }
    }
}
