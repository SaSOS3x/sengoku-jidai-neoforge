package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.WarlordModel;
import com.shioh.sengoku.entity.WarlordEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;

@OnlyIn(Dist.CLIENT)
public class WarlordItemLayer extends ItemInHandLayer<WarlordEntity, WarlordModel> {
    public WarlordItemLayer(RenderLayerParent<WarlordEntity, WarlordModel> parent, ItemInHandRenderer itemRenderer) {
        super(parent, itemRenderer);
    }

    public void render(
        PoseStack matrices,
        MultiBufferSource vertexConsumers,
        int light,
        WarlordEntity entity,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        try {
            if (!entity.isActive()) {
                return;
            }
        } catch (Throwable var12) {
        }

        super.render(matrices, vertexConsumers, light, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
    }
}
