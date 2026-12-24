package com.shioh.sengoku.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.shioh.sengoku.registry.ModEffects;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@OnlyIn(Dist.CLIENT)
@Mixin(targets = "com/seibel/distanthorizons/common/commonMixins/MixinVanillaFogCommon")
public class DistantHorizonsMistFogMixin {
    @ModifyExpressionValue(method = "cancelFog", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/world/effect/MobEffect;)Z"))
    private static boolean sengoku$alsoTriggerOnMist(boolean original, Entity entity) {
        return original ? true : entity instanceof LivingEntity living && living.hasEffect(ModEffects.MIST);
    }
}
