package com.shioh.sengoku.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class HorseDeathMixin {
    @Inject(method = "die", at = @At("HEAD"))
    private void sengoku$spawnZombieHorseOnDeath(DamageSource damageSource, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity)(Object)this;
        if (entity instanceof Horse horse && !horse.level().isClientSide && horse.level() instanceof ServerLevel level && horse.getRandom().nextFloat() < 0.3F) {
            ZombieHorse zombieHorse = (ZombieHorse)EntityType.ZOMBIE_HORSE.create(level);
            if (zombieHorse != null) {
                zombieHorse.moveTo(horse.getX(), horse.getY(), horse.getZ(), horse.getYRot(), horse.getXRot());
                zombieHorse.setTamed(true);
                level.addFreshEntity(zombieHorse);
            }
        }
    }
}
