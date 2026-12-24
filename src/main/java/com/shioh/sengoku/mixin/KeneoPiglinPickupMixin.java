package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.scores.Team;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keneo is a renamed vanilla Piglin assigned to the scoreboard team {@code keneo} by the mod's
 * {@code shioh:tick2} function (every piglin except the custom-named Datsueba).
 *
 * <p>Vanilla {@code Piglin#wantsToPickUp} delegates to {@code PiglinAi.wantsToPickup}, which accepts any
 * item in {@code #minecraft:piglin_loved} (golden helmet, chestplate, leggings, boots and the mod's golden
 * weapons), gold nuggets, food and better gear. The mod's resource pack also adds the sengoku golden
 * weapons (golden kabuto etc.) to that tag, so Keneo happily hoards/equips golden armour.
 *
 * <p>Deliberate difference from vanilla: Keneo-team piglins only ever want gold ingots. Everything else
 * (golden armour/weapons, gold nuggets, food, gear) is rejected at the single pickup-decision funnel, which
 * is shared by {@code Mob#pickUpLoot} and the brain's {@code NearestItemSensor}. Other piglins (e.g. the
 * Datsueba, not in team keneo) keep vanilla pickup behaviour.
 */
@Mixin(Piglin.class)
public abstract class KeneoPiglinPickupMixin {
    private static final String SENGOKU_KENEO_TEAM = "keneo";

    @Inject(method = "wantsToPickUp", at = @At("HEAD"), cancellable = true)
    private void sengoku$keneoOnlyPicksGoldIngots(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        try {
            Team team = ((Mob)(Object)this).getTeam();
            if (team != null && SENGOKU_KENEO_TEAM.equals(team.getName())) {
                // Deny everything except gold ingots; gold ingots fall through to the vanilla checks
                // (mobGriefing / canPickUpLoot / offhand / inventory space).
                if (stack == null || !stack.is(Items.GOLD_INGOT)) {
                    cir.setReturnValue(false);
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
