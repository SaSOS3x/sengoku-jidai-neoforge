package com.shioh.sengoku.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Doubles the durability of iron-tier tools/weapons (same intent as the original Fabric mod).
 *
 * <p>1.21.1 + NeoForge call chain:
 * <ul>
 *   <li>{@code ItemStack#getMaxDamage()} delegates to {@code Item#getMaxDamage(ItemStack)}, the
 *       {@link IItemExtension} default that reads the base {@code MAX_DAMAGE} component.</li>
 *   <li>{@code Item#getBarWidth}' and {@code Item#getBarColor} call that same item-level getter
 *       ({@code this.getMaxDamage(stack)}) directly, bypassing {@code ItemStack#getMaxDamage()}.</li>
 * </ul>
 *
 * <p>The original fork patch boosted only {@code ItemStack#getMaxDamage()}. As a result iron items really
 * broke at the doubled value (e.g. 500) and {@code set_damage} loot functions wrote damage against 500,
 * while the durability bar width/colour still divided by the unboosted base value (250): the bar was empty
 * and red at half durability. Boosting the single source of truth - the
 * {@code IItemExtension#getMaxDamage(ItemStack)} default - keeps stack durability, damage clamping,
 * {@code set_damage} loot output, the breaking threshold and the durability bar/colour consistent at 2x.
 */
@Mixin(IItemExtension.class)
public interface IronToolDurabilityMixin {
    @Inject(method = "getMaxDamage", at = @At("RETURN"), cancellable = true)
    private void sengoku$boostIronDurability(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        try {
            Integer original = cir.getReturnValue();
            if (original != null && stack != null && stack.getItem() instanceof TieredItem tiered && tiered.getTier() == Tiers.IRON) {
                int boosted = Math.max(1, Math.round(original.intValue() * 2.0F));
                cir.setReturnValue(boosted);
            }
        } catch (Throwable ignored) {
        }
    }
}
