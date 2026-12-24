package com.shioh.sengoku.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@OnlyIn(Dist.CLIENT)
@Mixin(LocalPlayer.class)
public class PlayerBlindnessCombatMixin {
    @ModifyExpressionValue(method = "canStartSprinting", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/core/Holder;)Z"))
    private boolean sengoku$removeBlindnessSprintLock(boolean original) {
        return false;
    }
}
