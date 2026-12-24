package com.shioh.sengoku.init;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.item.RepairHintItem;
import com.shioh.sengoku.item.ShinobiArmorItem;
import com.shioh.sengoku.registry.CreativeTabHelper;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;

// NeoForge port: items and the shinobi armour are created lazily in DeferredRegister suppliers
// (registries are frozen at mod construction); fields populate during the ITEM RegisterEvent, which
// runs after ARMOR_MATERIAL (so ShinobiArmorMaterialReg.SHINOBI is set by the time it is read).
public final class ShinobiItemReg {
    public static Item TATTERED_SHINOBI_CLOTH;
    public static Item TENGU_FEATHER;
    public static Item SHINOBI_HOOD;
    public static Item SHINOBI_SHOULDER_PLATES;
    public static Item SHINOBI_SASH;
    public static Item SHINOBI_THIGH_GUARDS;

    private ShinobiItemReg() {
    }

    public static void registerItems() {
        SengokuNeoForge.ITEM_REGISTRAR.register(
            "tattered_shinobi_cloth",
            () -> (TATTERED_SHINOBI_CLOTH = new RepairHintItem(new Properties(), "item.sengoku.tattered_shinobi_cloth.tooltip"))
        );
        SengokuNeoForge.ITEM_REGISTRAR.register(
            "tengu_feather",
            () -> (TENGU_FEATHER = new RepairHintItem(new Properties().rarity(Rarity.EPIC), "item.sengoku.tengu_feather.tooltip"))
        );
        SengokuNeoForge.ITEM_REGISTRAR.register("shinobi_hood", () -> (SHINOBI_HOOD = ShinobiArmorItem.createHelmet()));
        SengokuNeoForge.ITEM_REGISTRAR.register("shinobi_shoulder_plates", () -> (SHINOBI_SHOULDER_PLATES = ShinobiArmorItem.createChestplate()));
        SengokuNeoForge.ITEM_REGISTRAR.register("shinobi_sash", () -> (SHINOBI_SASH = ShinobiArmorItem.createLeggings()));
        SengokuNeoForge.ITEM_REGISTRAR.register("shinobi_thigh_guards", () -> (SHINOBI_THIGH_GUARDS = ShinobiArmorItem.createBoots()));
        CreativeTabHelper.register(CreativeModeTabs.INGREDIENTS, event -> {
            CreativeTabAdds.after(event, Items.LEATHER, TATTERED_SHINOBI_CLOTH);
            CreativeTabAdds.after(event, Items.FEATHER, TENGU_FEATHER);
        });
        CreativeTabHelper.register(CreativeModeTabs.COMBAT, event -> CreativeTabAdds.after(
            event,
            Items.CHAINMAIL_BOOTS,
            SHINOBI_HOOD,
            SHINOBI_SHOULDER_PLATES,
            SHINOBI_SASH,
            SHINOBI_THIGH_GUARDS
        ));
    }
}
