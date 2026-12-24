package com.shioh.sengoku.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class IronToolDurabilityMixin {
    private static final float IRON_DURABILITY_MULTIPLIER = 2.0F;

    @Inject(method = "getMaxDamage", at = @At("RETURN"), cancellable = true)
    private void sengoku$boostIronDurability(CallbackInfoReturnable<Integer> cir) {
        Integer original = (Integer)cir.getReturnValue();
        if (original != null) {
            try {
                ItemStack stack = (ItemStack)(Object)this;
                if (stack.getItem() instanceof TieredItem tiered && tiered.getTier() == Tiers.IRON) {
                    int boosted = Math.max(1, Math.round(original.intValue() * 2.0F));
                    cir.setReturnValue(boosted);
                }
            } catch (Throwable var7) {
            }
        }
    }
}
