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

public class KenseiYariItem extends YariItem {
    public KenseiYariItem(Tier tier, float attackDamage, float attackSpeed, double reach, Properties properties) {
        super(tier, attackDamage, attackSpeed, reach, properties);
    }

    public static Item createDiamond() {
        return new KenseiYariItem(
            Tiers.DIAMOND,
            4.0F,
            -2.0F,
            1.75,
            new Properties()
                .rarity(Rarity.RARE)
                .component(ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.KENSEI_YARI_DIAMOND)
                .component(DataComponents.UNBREAKABLE, new Unbreakable(true))
        );
    }

    public static Item createNetherite() {
        return new KenseiYariItem(
            Tiers.NETHERITE,
            4.0F,
            -1.9F,
            2.0,
            new Properties()
                .rarity(Rarity.EPIC)
                .fireResistant()
                .component(ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.KENSEI_YARI_NETHERITE)
                .component(DataComponents.UNBREAKABLE, new Unbreakable(true))
        );
    }
}
