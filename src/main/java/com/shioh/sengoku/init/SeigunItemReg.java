package com.shioh.sengoku.init;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.item.RepairHintItem;
import com.shioh.sengoku.registry.CreativeTabHelper;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;

// NeoForge port: items are created lazily in DeferredRegister suppliers and the fields are filled
// during the ITEM RegisterEvent; the creative-tab filler runs later and only reads them then.
public final class SeigunItemReg {
    public static Item SEIGUN_UPGRADE_SMITHING_TEMPLATE;
    public static Item RYOSHIN_UPGRADE_SMITHING_TEMPLATE;
    public static Item BROKEN_ARMOR_PIECE;
    public static Item BROKEN_HILT_PIECE;

    private SeigunItemReg() {
    }

    public static void registerItems() {
        SengokuNeoForge.ITEM_REGISTRAR.register(
            "seigun_upgrade_smithing_template",
            () -> (SEIGUN_UPGRADE_SMITHING_TEMPLATE = new RepairHintItem(
                new Properties().rarity(Rarity.EPIC),
                "item.sengoku.seigun_upgrade_smithing_template.applies_to",
                "item.sengoku.seigun_upgrade_smithing_template.ingredients",
                "upgrade.sengoku.seigun_upgrade"
            ))
        );
        SengokuNeoForge.ITEM_REGISTRAR.register(
            "ryoshin_upgrade_smithing_template",
            () -> (RYOSHIN_UPGRADE_SMITHING_TEMPLATE = new RepairHintItem(
                new Properties().rarity(Rarity.EPIC),
                "item.sengoku.ryoshin_upgrade_smithing_template.applies_to",
                "item.sengoku.ryoshin_upgrade_smithing_template.ingredients",
                "upgrade.sengoku.ryoshin_upgrade"
            ))
        );
        SengokuNeoForge.ITEM_REGISTRAR.register(
            "broken_armor_piece",
            () -> (BROKEN_ARMOR_PIECE = new RepairHintItem(new Properties().rarity(Rarity.RARE), "item.sengoku.broken_armor_piece.tooltip"))
        );
        SengokuNeoForge.ITEM_REGISTRAR.register(
            "broken_hilt_piece",
            () -> (BROKEN_HILT_PIECE = new RepairHintItem(new Properties().rarity(Rarity.RARE), "item.sengoku.broken_hilt_piece.tooltip"))
        );
        CreativeTabHelper.register(CreativeModeTabs.INGREDIENTS, event -> CreativeTabAdds.after(
            event,
            Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE,
            SEIGUN_UPGRADE_SMITHING_TEMPLATE,
            RYOSHIN_UPGRADE_SMITHING_TEMPLATE,
            BROKEN_ARMOR_PIECE,
            BROKEN_HILT_PIECE
        ));
        Constants.LOG.info("Registered Seigun ingredient items");
    }
}
