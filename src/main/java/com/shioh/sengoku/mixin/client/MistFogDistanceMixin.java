package com.shioh.sengoku.mixin.client;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.shioh.sengoku.client.MistFogState;
import com.shioh.sengoku.config.SengokuConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.FogRenderer.FogMode;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(FogRenderer.class)
public class MistFogDistanceMixin {
    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void sengoku$mistFog(Camera camera, FogMode fogMode, float viewDistance, boolean thickFog, float tickDelta, CallbackInfo ci) {
        boolean active = SengokuConfig.getInstance().mistDistantHorizonsMode
            && camera.getEntity() instanceof LivingEntity living
            && living.hasEffect(MobEffects.BLINDNESS);
        if (active) {
            MistFogState.mistStrength = Math.min(1.0F, MistFogState.mistStrength + 0.03F);
        } else {
            MistFogState.mistStrength = Math.max(0.0F, MistFogState.mistStrength - 0.03F);
        }

        if (MistFogState.mistStrength > 0.001F) {
            float fogStart = Mth.lerp(MistFogState.mistStrength, viewDistance, 16.0F);
            float fogEnd = Mth.lerp(MistFogState.mistStrength, viewDistance * 0.95F, 35.0F);
            RenderSystem.setShaderFogStart(fogStart);
            RenderSystem.setShaderFogEnd(fogEnd);
            RenderSystem.setShaderFogShape(FogShape.SPHERE);
        }
    }
}
