package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.system.MistWeatherSystem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(LevelRenderer.class)
public class MistWeatherSkyMixin {
    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private void sengoku$cancelSkyDuringMist(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && MistWeatherSystem.isMisty(mc.level)) {
            ci.cancel();
        }
    }
}
