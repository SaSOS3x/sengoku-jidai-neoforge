package com.shioh.sengoku.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(EntityRenderDispatcher.class)
public class FireballNoFireOverlayMixin {
    @Inject(method = "renderFlame", at = @At("HEAD"), cancellable = true)
    private void sengoku$removeFireOverlayForFireball(
        PoseStack poseStack, MultiBufferSource bufferSource, Entity entity, Quaternionf quaternionf, CallbackInfo ci
    ) {
        if (entity instanceof Fireball fireball && fireball.level() instanceof ClientLevel clientLevel) {
            ci.cancel();
            boolean isNether = fireball.level().dimension() == Level.NETHER;

            for (int i = 0; i < 3; i++) {
                double xOffset = fireball.getX() + (fireball.getRandom().nextDouble() - 0.5) * 0.5;
                double yOffset = fireball.getY() + fireball.getRandom().nextDouble() * 0.5;
                double zOffset = fireball.getZ() + (fireball.getRandom().nextDouble() - 0.5) * 0.5;
                clientLevel.addParticle(isNether ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, xOffset, yOffset, zOffset, 0.0, 0.0, 0.0);
            }
        }
    }
}
