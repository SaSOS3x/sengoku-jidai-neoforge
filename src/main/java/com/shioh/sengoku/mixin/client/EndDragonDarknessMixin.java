package com.shioh.sengoku.mixin.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@OnlyIn(Dist.CLIENT)
@Mixin(ClientLevel.class)
public class EndDragonDarknessMixin {
    @Inject(method = "getSkyDarken(F)F", at = @At("RETURN"), cancellable = true)
    private void sengoku$removeEndDragonDarkness(float partialTick, CallbackInfoReturnable<Float> cir) {
        ClientLevel level = (ClientLevel)(Object)this;
        ResourceKey<Level> dim = level.dimension();
        if (dim.equals(Level.END)) {
            AABB searchBox = new AABB(-256.0, -64.0, -256.0, 256.0, 320.0, 256.0);
            boolean dragonAlive = !level.getEntitiesOfClass(EnderDragon.class, searchBox).isEmpty();
            if (dragonAlive) {
                cir.setReturnValue(0.0F);
            }
        }
    }
}
