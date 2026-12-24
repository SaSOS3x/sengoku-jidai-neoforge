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
public final class TamahaganeItemReg {
    public static Item RAW_TAMAHAGANE;
    public static Item TAMAHAGANE;
    public static Item TAMAHAGANE_UPGRADE_TEMPLATE;

    private TamahaganeItemReg() {
    }

    public static void registerItems() {
        SengokuNeoForge.ITEM_REGISTRAR.register("raw_tamahagane", () -> (RAW_TAMAHAGANE = new Item(new Properties().rarity(Rarity.UNCOMMON))));
        SengokuNeoForge.ITEM_REGISTRAR.register(
            "tamahagane_ingot",
            () -> (TAMAHAGANE = new RepairHintItem(new Properties().rarity(Rarity.UNCOMMON), "item.sengoku.tamahagane_ingot.tooltip"))
        );
        SengokuNeoForge.ITEM_REGISTRAR.register(
            "tamahagane_upgrade_smithing_template",
            () -> (TAMAHAGANE_UPGRADE_TEMPLATE = new RepairHintItem(
                new Properties(),
                "item.sengoku.tamahagane_upgrade_smithing_template.applies_to",
                "item.sengoku.tamahagane_upgrade_smithing_template.ingredients",
                "upgrade.sengoku.tamahagane_upgrade"
            ))
        );
        CreativeTabHelper.register(CreativeModeTabs.INGREDIENTS, event -> {
            CreativeTabAdds.after(event, Items.RAW_IRON, RAW_TAMAHAGANE);
            CreativeTabAdds.after(event, Items.IRON_INGOT, TAMAHAGANE, TAMAHAGANE_UPGRADE_TEMPLATE);
        });
        Constants.LOG.info("Registered raw_tamahagane and tamahagane_ingot items");
    }
}
