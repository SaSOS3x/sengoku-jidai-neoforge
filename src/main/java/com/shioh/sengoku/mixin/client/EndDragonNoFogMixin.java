package com.shioh.sengoku.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.FogRenderer.FogMode;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(FogRenderer.class)
public class EndDragonNoFogMixin {
    @Inject(method = "setupFog", at = @At("HEAD"), cancellable = true)
    private static void sengoku$disableEndDragonFog(Camera camera, FogMode fogType, float viewDistance, boolean thickFog, float partialTick, CallbackInfo ci) {
        if (camera != null) {
            if (camera.getEntity().level() instanceof ClientLevel level) {
                ResourceKey<Level> dim = level.dimension();
                if (dim.equals(Level.END)) {
                    AABB big = camera.getEntity().getBoundingBox().inflate(8192.0);
                    boolean dragonAlive = !level.getEntitiesOfClass(EnderDragon.class, big).isEmpty();
                    if (dragonAlive) {
                        RenderSystem.setShaderFogStart(1000000.0F);
                        RenderSystem.setShaderFogEnd(1000100.0F);
                        ci.cancel();
                    }
                }
            }
        }
    }
}
