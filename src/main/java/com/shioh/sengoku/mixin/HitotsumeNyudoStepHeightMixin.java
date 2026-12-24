package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.HitotsumeNyudoEntity;
import java.lang.reflect.Field;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HitotsumeNyudoEntity.class)
public abstract class HitotsumeNyudoStepHeightMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void sengoku$setStepHeight(CallbackInfo ci) {
        try {
            Field stepHeightField = Mob.class.getDeclaredField("stepHeight");
            stepHeightField.setAccessible(true);
            stepHeightField.setFloat(this, 2.0F);
        } catch (Exception var3) {
        }
    }
}
