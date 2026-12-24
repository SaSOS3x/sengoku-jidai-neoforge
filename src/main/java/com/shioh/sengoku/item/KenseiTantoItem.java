package com.shioh.sengoku.item;

import com.shioh.sengoku.config.PostureValues;
import com.shioh.sengoku.registry.ModDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.Unbreakable;

public class KenseiTantoItem extends TantoItem {
    public KenseiTantoItem(Tier tier, float attackDamage, float attackSpeed, double reach, Properties properties) {
        super(tier, attackDamage, attackSpeed, reach, properties);
    }

    @Override
    public long getStealthOneShotCooldownTicks() {
        return 60L;
    }

    public static Item createDiamond() {
        return new KenseiTantoItem(
            Tiers.DIAMOND,
            3.0F,
            -1.3F,
            0.25,
            new Properties()
                .rarity(Rarity.RARE)
                .component(ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.KENSEI_TANTO_DIAMOND)
                .component(DataComponents.UNBREAKABLE, new Unbreakable(true))
        );
    }

    public static Item createNetherite() {
        return new KenseiTantoItem(
            Tiers.NETHERITE,
            3.0F,
            -1.2F,
            0.5,
            new Properties()
                .rarity(Rarity.EPIC)
                .fireResistant()
                .component(ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.KENSEI_TANTO_NETHERITE)
                .component(DataComponents.UNBREAKABLE, new Unbreakable(true))
        );
    }
}
