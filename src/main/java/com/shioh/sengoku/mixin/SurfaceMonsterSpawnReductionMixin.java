package com.shioh.sengoku.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public class SurfaceMonsterSpawnReductionMixin {
    @Inject(method = "checkMobSpawnRules", at = @At("HEAD"), cancellable = true)
    private static void reduceSurfaceMonsterSpawns(
        EntityType<?> entityType, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random, CallbackInfoReturnable<Boolean> cir
    ) {
        if (spawnType == MobSpawnType.NATURAL) {
            if (level instanceof ServerLevel serverLevel && serverLevel.dimensionType().natural()) {
                if (pos.getY() > 50) {
                    if (random.nextFloat() < 0.5F) {
                        cir.setReturnValue(false);
                    }
                }
            }
        }
    }
}
