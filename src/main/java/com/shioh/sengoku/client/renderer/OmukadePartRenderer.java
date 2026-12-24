package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.OmukadePartModel;
import com.shioh.sengoku.entity.OmukadePartEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class OmukadePartRenderer extends LivingEntityRenderer<OmukadePartEntity, OmukadePartModel> {
    private static final ResourceLocation OMUKADE_PART_TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/omukade_part.png");
    private static final float PART_SCALE = 1.45F;

    public OmukadePartRenderer(Context context) {
        super(context, new OmukadePartModel(context.bakeLayer(OmukadePartModel.LAYER_LOCATION)), 0.85F);
    }

    protected void scale(OmukadePartEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.45F, 1.45F, 1.45F);
    }

    public ResourceLocation getTextureLocation(OmukadePartEntity entity) {
        return OMUKADE_PART_TEXTURE;
    }

    protected boolean shouldShowName(OmukadePartEntity entity) {
        return false;
    }
}
