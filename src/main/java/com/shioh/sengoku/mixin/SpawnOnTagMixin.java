package com.shioh.sengoku.mixin;

import com.shioh.sengoku.SengokuNeoForge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public class SpawnOnTagMixin {
    @Inject(method = "checkMobSpawnRules", at = @At("HEAD"), cancellable = true)
    private static void sengoku$restrictYokaiSpawns(
        EntityType<?> type, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random, CallbackInfoReturnable<Boolean> cir
    ) {
        if (spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION || spawnType == MobSpawnType.STRUCTURE) {
            ResourceLocation eid = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (eid != null) {
                String p = eid.getPath();
                if ("onikuma".equals(p) || "hitotsume_nyudo".equals(p) || "sarugami".equals(p) || "crow".equals(p) || "macaque".equals(p)) {
                    BlockPos groundPos = pos.below();
                    BlockState spaceState = level.getBlockState(pos);
                    BlockState groundState = level.getBlockState(groundPos);
                    com.shioh.sengoku.Constants.LOG.info("[sengoku] SpawnOnTagMixin check for {} at {} spawnType={}", new Object[]{type, pos, spawnType});
                    if (!spaceState.isAir()) {
                        cir.setReturnValue(false);
                    } else if (groundState.isAir()) {
                        cir.setReturnValue(false);
                    } else if (!groundState.getFluidState().isEmpty()) {
                        com.shioh.sengoku.Constants.LOG.debug("[sengoku] Blocked {} spawn: ground fluid present at {}", type, groundPos);
                        cir.setReturnValue(false);
                    } else if (!spaceState.getFluidState().isEmpty()) {
                        com.shioh.sengoku.Constants.LOG.debug("[sengoku] Blocked {} spawn: space fluid present at {}", type, pos);
                        cir.setReturnValue(false);
                    } else if (groundState.getCollisionShape(level, groundPos).isEmpty()) {
                        com.shioh.sengoku.Constants.LOG.debug("[sengoku] Blocked {} spawn: ground collision empty at {}", type, groundPos);
                        cir.setReturnValue(false);
                    }
                }
            }
        }
    }
}
