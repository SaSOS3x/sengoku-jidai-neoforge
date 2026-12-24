package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.MaikubiModel;
import com.shioh.sengoku.entity.MaikubiEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

@OnlyIn(Dist.CLIENT)
public class MaikubiRenderer extends MobRenderer<MaikubiEntity, MaikubiModel> {
    private static final ResourceLocation MAIKUBI_TEXTURE = ResourceLocation.fromNamespaceAndPath("sengoku", "textures/entity/maikubi.png");

    public MaikubiRenderer(Context context) {
        super(context, new MaikubiModel(context.bakeLayer(MaikubiModel.LAYER_LOCATION)), 1.0F);
    }

    public ResourceLocation getTextureLocation(MaikubiEntity entity) {
        return MAIKUBI_TEXTURE;
    }

    protected int getBlockLightLevel(MaikubiEntity entity, BlockPos pos) {
        return 15;
    }

    protected void scale(MaikubiEntity entity, PoseStack poseStack, float partialTickTime) {
        float scale = 0.75F;
        poseStack.scale(scale, scale, scale);
    }

    public void render(MaikubiEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, 0.0F, partialTicks, poseStack, bufferSource, packedLight);
    }
}
