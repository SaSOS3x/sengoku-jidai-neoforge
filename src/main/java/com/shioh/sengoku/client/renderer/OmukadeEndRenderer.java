package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.OmukadeEndModel;
import com.shioh.sengoku.entity.OmukadeEndEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class OmukadeEndRenderer extends LivingEntityRenderer<OmukadeEndEntity, OmukadeEndModel> {
    private static final ResourceLocation OMUKADE_END_TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/omukade_end.png");
    private static final float END_SCALE = 1.45F;

    public OmukadeEndRenderer(Context context) {
        super(context, new OmukadeEndModel(context.bakeLayer(OmukadeEndModel.LAYER_LOCATION)), 0.85F);
    }

    protected void scale(OmukadeEndEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.45F, 1.45F, 1.45F);
    }

    public ResourceLocation getTextureLocation(OmukadeEndEntity entity) {
        return OMUKADE_END_TEXTURE;
    }

    protected boolean shouldShowName(OmukadeEndEntity entity) {
        return false;
    }
}
