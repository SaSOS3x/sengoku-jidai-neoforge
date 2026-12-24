package com.shioh.sengoku.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.shioh.sengoku.client.MistFogState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(FogRenderer.class)
public class MistFogColorMixin {
    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void sengoku$mistColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, CallbackInfo ci) {
        if (MistFogState.mistStrength > 0.001F) {
            long dayTime = level.getDayTime() % 24000L;
            float angle = (float)(dayTime - 6000L) / 24000.0F * (float) (Math.PI * 2);
            float brightness = (Mth.cos(angle) + 1.0F) / 2.0F;
            float dayR = 0.85F;
            float dayG = 0.87F;
            float dayB = 0.87F;
            float nightR = 0.25F;
            float nightG = 0.28F;
            float nightB = 0.35F;
            float mistR = Mth.lerp(brightness, nightR, dayR);
            float mistG = Mth.lerp(brightness, nightG, dayG);
            float mistB = Mth.lerp(brightness, nightB, dayB);
            float strength = MistFogState.mistStrength;
            float r = Mth.lerp(strength, 1.0F, mistR);
            float g = Mth.lerp(strength, 1.0F, mistG);
            float b = Mth.lerp(strength, 1.0F, mistB);
            RenderSystem.setShaderFogColor(r, g, b);
            RenderSystem.clearColor(r, g, b, 0.0F);
        }
    }
}
