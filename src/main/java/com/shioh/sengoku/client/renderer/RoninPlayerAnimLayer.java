package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.RoninModel;
import com.shioh.sengoku.entity.RoninEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

@OnlyIn(Dist.CLIENT)
public class RoninPlayerAnimLayer extends RenderLayer<RoninEntity, RoninModel> {
    public RoninPlayerAnimLayer(RenderLayerParent<RoninEntity, RoninModel> parent) {
        super(parent);
    }

    public void render(
        PoseStack poseStack,
        MultiBufferSource buffers,
        int packedLight,
        RoninEntity entity,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
    }
}
