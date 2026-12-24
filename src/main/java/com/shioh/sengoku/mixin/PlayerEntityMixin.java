package com.shioh.sengoku.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.shioh.sengoku.item.SweeplessItem;
import com.shioh.sengoku.mixinutil.PlayerEntityAccessor;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerEntityMixin implements PlayerEntityAccessor {
    @Unique
    protected float basic_weapons$attackCooldownProgress = 0.0F;

    @Shadow
    public abstract float getAttackStrengthScale(float var1);

    @Override
    public float bw$getCooldown(float baseTime) {
        return this.basic_weapons$attackCooldownProgress;
    }

    @Inject(method = "attack", at = @At("HEAD"))
    private void retrieveCooldownEarly(Entity target, CallbackInfo ci) {
        this.basic_weapons$attackCooldownProgress = this.getAttackStrengthScale(0.5F);
    }

    @WrapOperation(method = "attack", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;walkDist:F"))
    private float alterHorizontalSpeedToSneakilyPreventSweeping(Player instance, Operation<Float> original) {
        return !instance.getMainHandItem().is(ItemTags.SWORDS) && instance.getMainHandItem().getItem() instanceof SweeplessItem
            ? 10.0F
            : (Float)original.call(new Object[]{instance});
    }

    @WrapOperation(method = "attack", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;walkDistO:F"))
    private float alterPreviousHorizontalSpeedToSneakilyPreventSweeping(Player instance, Operation<Float> original) {
        return !instance.getMainHandItem().is(ItemTags.SWORDS) && instance.getMainHandItem().getItem() instanceof SweeplessItem
            ? 0.0F
            : (Float)original.call(new Object[]{instance});
    }
}
