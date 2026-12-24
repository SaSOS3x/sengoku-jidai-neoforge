package com.shioh.sengoku.mixin;

import com.shioh.sengoku.util.PlayerNoiseTracker;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemFinishUsingNoiseMixin {
    @Inject(method = "finishUsingItem", at = @At("RETURN"))
    private void sengoku$addConsumeNoise(ItemStack stack, Level level, LivingEntity entity, CallbackInfoReturnable<ItemStack> cir) {
        if (!level.isClientSide) {
            if (entity instanceof Player player) {
                try {
                    Item self = (Item)(Object)this;
                    UseAnim anim = stack.getUseAnimation();
                    if (anim == UseAnim.EAT || anim == UseAnim.DRINK) {
                        PlayerNoiseTracker.getInstance().addNoise(player, 0.8F);
                    }
                } catch (Throwable var8) {
                }
            }
        }
    }
}
