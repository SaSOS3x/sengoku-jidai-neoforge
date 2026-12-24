package com.shioh.sengoku.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Blaze;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(EntityRenderDispatcher.class)
public class BlazeNoFireOverlayMixin {
    @Inject(method = "renderFlame", at = @At("HEAD"), cancellable = true)
    private void sengoku$removeFireOverlayForBlaze(PoseStack poseStack, MultiBufferSource bufferSource, Entity entity, Quaternionf quaternionf, CallbackInfo ci) {
        if (entity instanceof Blaze) {
            ci.cancel();
        }
    }
}
