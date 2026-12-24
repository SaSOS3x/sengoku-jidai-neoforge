package com.shioh.sengoku.mixin;

import com.shioh.sengoku.util.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.portal.DimensionTransition.PostDimensionTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class PlayerRespawnFallbackMixin {
    @Unique
    private boolean sengoku$retryingRespawn = false;

    @Inject(method = "findRespawnPositionAndUseSpawnBlock", at = @At("RETURN"), cancellable = true)
    private void sengoku$fallbackToRegularBed(
        boolean keepInventory, PostDimensionTransition postDimensionTransition, CallbackInfoReturnable<DimensionTransition> cir
    ) {
        if (!this.sengoku$retryingRespawn) {
            DimensionTransition result = (DimensionTransition)cir.getReturnValue();
            if (result.missingRespawnBlock() && ModAttachments.FALLBACK_SPAWN != null) {
                ServerPlayer self = (ServerPlayer)(Object)this;
                GlobalPos fallback = (GlobalPos)self.getExistingDataOrNull(ModAttachments.FALLBACK_SPAWN);
                if (fallback != null) {
                    BlockPos failedPos = self.getRespawnPosition();
                    ResourceKey<Level> failedDim = self.getRespawnDimension();
                    if (failedPos == null || !fallback.pos().equals(failedPos) || fallback.dimension() != failedDim) {
                        ResourceKey<Level> origDim = self.getRespawnDimension();
                        BlockPos origPos = self.getRespawnPosition();
                        float origAngle = self.getRespawnAngle();
                        boolean origForced = self.isRespawnForced();
                        self.setRespawnPosition(fallback.dimension(), fallback.pos(), 0.0F, false, false);
                        this.sengoku$retryingRespawn = true;

                        DimensionTransition retryResult;
                        try {
                            retryResult = self.findRespawnPositionAndUseSpawnBlock(keepInventory, postDimensionTransition);
                        } finally {
                            this.sengoku$retryingRespawn = false;
                        }

                        if (!retryResult.missingRespawnBlock()) {
                            cir.setReturnValue(retryResult);
                        } else {
                            self.setRespawnPosition(origDim, origPos, origAngle, origForced, false);
                        }
                    }
                }
            }
        }
    }
}
