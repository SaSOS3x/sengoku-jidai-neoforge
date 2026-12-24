package com.shioh.sengoku.mixin.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.BossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@OnlyIn(Dist.CLIENT)
@Mixin(BossEvent.class)
public class EndDragonBossEventMixin {
    @Inject(method = "shouldCreateWorldFog", at = @At("HEAD"), cancellable = true)
    private void sengoku$disableBossFog(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "shouldDarkenScreen", at = @At("HEAD"), cancellable = true)
    private void sengoku$disableScreenDarkening(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
