package com.shioh.sengoku.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.Builder;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class KamaBuffMixin {
    @Inject(method = "getDefaultAttributeModifiers", at = @At("RETURN"), cancellable = true)
    private void buffHoeDamage(CallbackInfoReturnable<ItemAttributeModifiers> cir) {
        if (((Object) this) instanceof HoeItem) {
            ItemAttributeModifiers original = (ItemAttributeModifiers)cir.getReturnValue();
            Builder builder = ItemAttributeModifiers.builder();
            boolean foundAttackDamage = false;

            for (Entry entry : original.modifiers()) {
                if (entry.slot().equals(EquipmentSlotGroup.MAINHAND) && entry.attribute().equals(Attributes.ATTACK_DAMAGE)) {
                    foundAttackDamage = true;
                    builder.add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(
                            ResourceLocation.fromNamespaceAndPath("sengoku", "hoe_damage_buff"), entry.modifier().amount() + 2.0, Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND
                    );
                } else {
                    builder.add(entry.attribute(), entry.modifier(), entry.slot());
                }
            }

            if (!foundAttackDamage) {
                builder.add(
                    Attributes.ATTACK_DAMAGE,
                    new AttributeModifier(ResourceLocation.fromNamespaceAndPath("sengoku", "hoe_damage_buff"), 2.0, Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND
                );
            }

            cir.setReturnValue(builder.build());
        }
    }
}
