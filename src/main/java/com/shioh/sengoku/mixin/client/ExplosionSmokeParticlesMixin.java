package com.shioh.sengoku.mixin.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(Explosion.class)
public class ExplosionSmokeParticlesMixin {
    @Shadow
    @Final
    private Level level;
    @Shadow
    @Final
    private double x;
    @Shadow
    @Final
    private double y;
    @Shadow
    @Final
    private double z;
    @Shadow
    @Final
    private float radius;

    @Inject(method = "finalizeExplosion", at = @At("TAIL"))
    private void addExplosionSmokeParticles(boolean spawnParticles, CallbackInfo ci) {
        if (spawnParticles && this.level instanceof ClientLevel clientLevel) {
            int var21 = (int)(this.radius * this.radius * 8.0F);
            var21 = Math.min(400, Math.max(40, var21));
            short absoluteCap = 400;
            int spawned = 0;

            for (int denseCloud = 0; denseCloud < var21 && spawned < absoluteCap; denseCloud++) {
                double offsetX = (clientLevel.random.nextDouble() - 0.5) * this.radius * 2.0;
                double offsetY = (clientLevel.random.nextDouble() - 0.5) * this.radius * 2.0;
                double offsetZ = (clientLevel.random.nextDouble() - 0.5) * this.radius * 2.0;
                double velocityX = offsetX * 0.12;
                double velocityY = Math.abs(offsetY) * 0.12 + 0.18;
                double velocityZ = offsetZ * 0.12;
                clientLevel.addParticle(
                    ParticleTypes.LARGE_SMOKE, this.x + offsetX, this.y + offsetY, this.z + offsetZ, velocityX, velocityY, velocityZ
                );
                spawned++;
            }

            int denseCloud = Math.min(absoluteCap / 2, var21 / 2);

            for (int i = 0; i < denseCloud; i++) {
                double offsetX = (clientLevel.random.nextDouble() - 0.5) * this.radius * 0.8;
                double offsetY = (clientLevel.random.nextDouble() - 0.5) * this.radius * 0.6;
                double offsetZ = (clientLevel.random.nextDouble() - 0.5) * this.radius * 0.8;
                double velocityX = (clientLevel.random.nextDouble() - 0.5) * 0.06;
                double velocityY = clientLevel.random.nextDouble() * 0.28 + 0.2;
                double velocityZ = (clientLevel.random.nextDouble() - 0.5) * 0.06;
                clientLevel.addParticle(
                    ParticleTypes.CLOUD, this.x + offsetX, this.y + offsetY, this.z + offsetZ, velocityX, velocityY, velocityZ
                );
            }
        }
    }
}
