package com.shioh.sengoku.mixin.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(Blaze.class)
public abstract class BlazeCombatParticlesMixin {
    @Shadow
    private int attackAnimationTick;

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void sengoku$addSoulFireCombatParticles(CallbackInfo ci) {
        Blaze blaze = (Blaze)(Object)this;
        if (this.attackAnimationTick > 0 && blaze.level() instanceof ClientLevel clientLevel && blaze.level().dimension() == Level.NETHER) {
            for (int i = 0; i < 2; i++) {
                double xOffset = blaze.getX() + (blaze.getRandom().nextDouble() - 0.5) * blaze.getBbWidth();
                double yOffset = blaze.getY() + blaze.getRandom().nextDouble() * blaze.getBbHeight();
                double zOffset = blaze.getZ() + (blaze.getRandom().nextDouble() - 0.5) * blaze.getBbWidth();
                clientLevel.addParticle(ParticleTypes.SOUL_FIRE_FLAME, xOffset, yOffset, zOffset, 0.0, 0.0, 0.0);
            }
        }
    }
}
