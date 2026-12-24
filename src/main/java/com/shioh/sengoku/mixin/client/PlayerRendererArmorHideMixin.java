package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.item.ShinobiArmorItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.loading.FMLEnvironment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@OnlyIn(Dist.CLIENT)
@Mixin(LivingEntity.class)
public abstract class PlayerRendererArmorHideMixin {
    @Inject(method = "getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"), cancellable = true, require = 0)
    private void sengoku$hideShinobiArmor(EquipmentSlot slot, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack stack = (ItemStack)cir.getReturnValue();
        if (stack != null) {
            LivingEntity self = (LivingEntity)(Object)this;
            if (FMLEnvironment.dist == Dist.CLIENT) {
                if (self instanceof Player player && player.isInvisible() && stack.getItem() instanceof ShinobiArmorItem) {
                    cir.setReturnValue(ItemStack.EMPTY);
                }
            }
        }
    }
}
