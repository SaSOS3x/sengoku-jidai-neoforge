package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shioh.sengoku.client.model.KunaiModel;
import com.shioh.sengoku.entity.KunaiEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

@OnlyIn(Dist.CLIENT)
public class KunaiRenderer extends EntityRenderer<KunaiEntity> {
    private static final ResourceLocation KUNAI_TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/projectiles/kunai.png");
    private final KunaiModel model;

    public KunaiRenderer(Context context) {
        super(context);
        this.model = new KunaiModel(context.bakeLayer(KunaiModel.LAYER_LOCATION));
    }

    public void render(KunaiEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        try {
            poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot())));
            poseStack.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
            poseStack.translate(0.0F, -1.25F, 0.0F);
            poseStack.scale(1.0F, 1.0F, 1.0F);
            RenderType renderType = RenderType.entityCutoutNoCull(KUNAI_TEXTURE);
            this.model.renderToBuffer(poseStack, buffer.getBuffer(renderType), packedLight, OverlayTexture.NO_OVERLAY, -1);
        } finally {
            poseStack.popPose();
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    public ResourceLocation getTextureLocation(KunaiEntity entity) {
        return KUNAI_TEXTURE;
    }
}
