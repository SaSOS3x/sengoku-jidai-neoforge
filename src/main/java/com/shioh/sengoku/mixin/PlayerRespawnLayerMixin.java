package com.shioh.sengoku.mixin;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Unit;
import com.shioh.sengoku.block.GrassBedBlock;
import com.shioh.sengoku.util.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Player.BedSleepingProblem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerRespawnLayerMixin {
    @Unique
    private boolean sengoku$sleptInGrassBed = false;

    @Inject(method = "startSleepInBed", at = @At("HEAD"))
    private void sengoku$captureBedType(BlockPos pos, CallbackInfoReturnable<Either<BedSleepingProblem, Unit>> cir) {
        if (!((Object)this instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer self = (ServerPlayer)(Object)this;
        this.sengoku$sleptInGrassBed = self.level().getBlockState(pos).getBlock() instanceof GrassBedBlock;
    }

    @Inject(method = "startSleepInBed", at = @At("RETURN"))
    private void sengoku$layerRespawn(BlockPos pos, CallbackInfoReturnable<Either<BedSleepingProblem, Unit>> cir) {
        if (!((Object)this instanceof ServerPlayer) || ModAttachments.FALLBACK_SPAWN == null) {
            return;
        }
        ServerPlayer self = (ServerPlayer)(Object)this;
        if (!((Either)cir.getReturnValue()).left().isPresent()) {
            BlockPos respawnPos = self.getRespawnPosition();
            if (respawnPos != null) {
                if (!this.sengoku$sleptInGrassBed) {
                    GlobalPos fallback = GlobalPos.of(self.getRespawnDimension(), respawnPos);
                    self.setData(ModAttachments.FALLBACK_SPAWN, fallback);
                }
            }
        }
    }
}
