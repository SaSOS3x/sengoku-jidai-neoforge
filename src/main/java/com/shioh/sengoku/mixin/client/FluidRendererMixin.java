package com.shioh.sengoku.mixin.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shioh.sengoku.sengokuClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@OnlyIn(Dist.CLIENT)
@Mixin(LiquidBlockRenderer.class)
public class FluidRendererMixin {
    @ModifyVariable(method = "tesselate(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)V", at = @At("STORE"), ordinal = 0)
    private int modifyWaterColor(int originalColor, BlockAndTintGetter level, BlockPos pos, VertexConsumer buffer, BlockState blockState, FluidState fluidState) {
        if (level instanceof Level realLevel && sengokuClient.isWarmWaterAt(realLevel, pos)) {
            int alpha = originalColor >> 24 & 0xFF;
            int r = 141;
            int g = 230;
            int b = 230;
            return alpha << 24 | r << 16 | g << 8 | b;
        } else {
            return originalColor;
        }
    }
}
