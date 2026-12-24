package com.shioh.sengoku.mixin;

import com.shioh.sengoku.system.MistWeatherSystem;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderMan.class)
public class EndermanBurnInDaylightMixin {
    @Inject(method = "aiStep", at = @At("HEAD"))
    private void sengoku$burnInDaylight(CallbackInfo ci) {
        EnderMan enderman = (EnderMan)(Object)this;
        if (!MistWeatherSystem.isMisty(enderman.level())) {
            if (enderman.level().isDay() && !enderman.level().isClientSide && enderman.level().dimension() == Level.OVERWORLD) {
                float brightness = enderman.getLightLevelDependentMagicValue();
                if (brightness > 0.5F && enderman.level().canSeeSky(enderman.blockPosition())) {
                    try {
                        double angle = enderman.getRandom().nextDouble() * Math.PI * 2.0;
                        int distance = 200 + enderman.getRandom().nextInt(200);
                        int tx = enderman.blockPosition().getX() + (int)(Math.cos(angle) * distance);
                        int tz = enderman.blockPosition().getZ() + (int)(Math.sin(angle) * distance);
                        int ty = enderman.level().getHeight(Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
                        enderman.teleportTo(tx + 0.5, ty, tz + 0.5);
                        enderman.discard();
                    } catch (Throwable ignored) {
                        enderman.discard();
                    }
                }
            }
        }
    }
}
