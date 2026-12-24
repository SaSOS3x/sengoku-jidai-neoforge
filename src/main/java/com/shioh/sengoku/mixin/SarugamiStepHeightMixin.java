package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.SarugamiEntity;
import java.lang.reflect.Field;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SarugamiEntity.class)
public abstract class SarugamiStepHeightMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void sengoku$setStepHeight(CallbackInfo ci) {
        try {
            Field stepHeightField = Mob.class.getDeclaredField("stepHeight");
            stepHeightField.setAccessible(true);
            stepHeightField.setFloat(this, 1.2F);
        } catch (Exception var3) {
        }
    }
}
