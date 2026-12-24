package com.shioh.sengoku.init;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.item.DaimyoArmorItem;
import com.shioh.sengoku.item.KenseiAxeItem;
import com.shioh.sengoku.item.KenseiKanaboItem;
import com.shioh.sengoku.item.KenseiNaginataItem;
import com.shioh.sengoku.item.KenseiOdachiItem;
import com.shioh.sengoku.item.KenseiSwordItem;
import com.shioh.sengoku.item.KenseiTantoItem;
import com.shioh.sengoku.item.KenseiTetsuboItem;
import com.shioh.sengoku.item.KenseiYariItem;
import com.shioh.sengoku.registry.CreativeTabHelper;
import com.shioh.sengoku.registry.WeaponRegistry;
import com.shioh.sengoku.struct.WeaponType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

// NeoForge port: items are created lazily in DeferredRegister suppliers (registries are frozen at
// mod construction) and the fields are populated during the ITEM RegisterEvent. ARMOR_MATERIAL fires
// before ITEM, so DaimyoArmorMaterialReg / DaimyoNetheriteArmorMaterialReg holders are already set.
// WeaponRegistry.registerExternalItem only stores the supplier, so it is safe to queue here.
public final class KenseiItemReg {
    public static Item DAIMYO_KABUTO;
    public static Item DAIMYO_DO;
    public static Item DAIMYO_HAIDATE;
    public static Item DAIMYO_KUSAZURI;
    public static Item NETHERITE_DAIMYO_KABUTO;
    public static Item NETHERITE_DAIMYO_DO;
    public static Item NETHERITE_DAIMYO_HAIDATE;
    public static Item NETHERITE_DAIMYO_KUSAZURI;
    public static Item BLADE_OF_THE_KENSEI;
    public static Item NETHERITE_BLADE_OF_THE_KENSEI;
    public static Item SPLITTING_AXE_OF_KINTARO;
    public static Item NETHERITE_SPLITTING_AXE_OF_KINTARO;
    public static Item NAGINATA_OF_THE_NOBUSHI;
    public static Item KANABO_OF_OTAKEMARU;
    public static Item TETSUBO_OF_THE_HATAMOTO;
    public static Item ODACHI_OF_THE_SHUGODAI;
    public static Item YARI_OF_THE_TAISHO;
    public static Item TANTO_OF_TAMATORI_HIME;
    public static Item NETHERITE_NAGINATA_OF_THE_NOBUSHI;
    public static Item NETHERITE_KANABO_OF_OTAKEMARU;
    public static Item NETHERITE_TETSUBO_OF_THE_HATAMOTO;
    public static Item NETHERITE_ODACHI_OF_THE_SHUGODAI;
    public static Item NETHERITE_YARI_OF_THE_TAISHO;
    public static Item NETHERITE_TANTO_OF_TAMATORI_HIME;

    private KenseiItemReg() {
    }

    public static void registerItems() {
        SengokuNeoForge.ITEM_REGISTRAR.register("daimyo_kabuto", () -> (DAIMYO_KABUTO = DaimyoArmorItem.createHelmet()));
        SengokuNeoForge.ITEM_REGISTRAR.register("daimyo_do", () -> (DAIMYO_DO = DaimyoArmorItem.createChestplate()));
        SengokuNeoForge.ITEM_REGISTRAR.register("daimyo_haidate", () -> (DAIMYO_HAIDATE = DaimyoArmorItem.createLeggings()));
        SengokuNeoForge.ITEM_REGISTRAR.register("daimyo_kusazuri", () -> (DAIMYO_KUSAZURI = DaimyoArmorItem.createBoots()));
        SengokuNeoForge.ITEM_REGISTRAR.register("netherite_daimyo_kabuto", () -> (NETHERITE_DAIMYO_KABUTO = DaimyoArmorItem.createNetheriteHelmet()));
        SengokuNeoForge.ITEM_REGISTRAR.register("netherite_daimyo_do", () -> (NETHERITE_DAIMYO_DO = DaimyoArmorItem.createNetheriteChestplate()));
        SengokuNeoForge.ITEM_REGISTRAR.register("netherite_daimyo_haidate", () -> (NETHERITE_DAIMYO_HAIDATE = DaimyoArmorItem.createNetheriteLeggings()));
        SengokuNeoForge.ITEM_REGISTRAR.register("netherite_daimyo_kusazuri", () -> (NETHERITE_DAIMYO_KUSAZURI = DaimyoArmorItem.createNetheriteBoots()));
        SengokuNeoForge.ITEM_REGISTRAR.register("blade_of_the_kensei", () -> (BLADE_OF_THE_KENSEI = KenseiSwordItem.createDiamondSword()));
        SengokuNeoForge.ITEM_REGISTRAR.register("netherite_blade_of_the_kensei", () -> (NETHERITE_BLADE_OF_THE_KENSEI = KenseiSwordItem.createNetheriteSword()));
        SengokuNeoForge.ITEM_REGISTRAR.register("splitting_axe_of_kintaro", () -> (SPLITTING_AXE_OF_KINTARO = KenseiAxeItem.createDiamond()));
        SengokuNeoForge.ITEM_REGISTRAR.register("netherite_splitting_axe_of_kintaro", () -> (NETHERITE_SPLITTING_AXE_OF_KINTARO = KenseiAxeItem.createNetherite()));
        SengokuNeoForge.ITEM_REGISTRAR.register("naginata_of_the_nobushi", () -> (NAGINATA_OF_THE_NOBUSHI = KenseiNaginataItem.createDiamond()));
        SengokuNeoForge.ITEM_REGISTRAR.register("kanabo_of_otakemaru", () -> (KANABO_OF_OTAKEMARU = KenseiKanaboItem.createDiamond()));
        SengokuNeoForge.ITEM_REGISTRAR.register("tetsubo_of_the_hatamoto", () -> (TETSUBO_OF_THE_HATAMOTO = KenseiTetsuboItem.createDiamond()));
        SengokuNeoForge.ITEM_REGISTRAR.register("odachi_of_the_shugodai", () -> (ODACHI_OF_THE_SHUGODAI = KenseiOdachiItem.createDiamond()));
        SengokuNeoForge.ITEM_REGISTRAR.register("yari_of_the_taisho", () -> (YARI_OF_THE_TAISHO = KenseiYariItem.createDiamond()));
        SengokuNeoForge.ITEM_REGISTRAR.register("tanto_of_tamatori_hime", () -> (TANTO_OF_TAMATORI_HIME = KenseiTantoItem.createDiamond()));
        SengokuNeoForge.ITEM_REGISTRAR.register("netherite_naginata_of_the_nobushi", () -> (NETHERITE_NAGINATA_OF_THE_NOBUSHI = KenseiNaginataItem.createNetherite()));
        SengokuNeoForge.ITEM_REGISTRAR.register("netherite_kanabo_of_otakemaru", () -> (NETHERITE_KANABO_OF_OTAKEMARU = KenseiKanaboItem.createNetherite()));
        SengokuNeoForge.ITEM_REGISTRAR.register("netherite_tetsubo_of_the_hatamoto", () -> (NETHERITE_TETSUBO_OF_THE_HATAMOTO = KenseiTetsuboItem.createNetherite()));
        SengokuNeoForge.ITEM_REGISTRAR.register("netherite_odachi_of_the_shugodai", () -> (NETHERITE_ODACHI_OF_THE_SHUGODAI = KenseiOdachiItem.createNetherite()));
        SengokuNeoForge.ITEM_REGISTRAR.register("netherite_yari_of_the_taisho", () -> (NETHERITE_YARI_OF_THE_TAISHO = KenseiYariItem.createNetherite()));
        SengokuNeoForge.ITEM_REGISTRAR.register("netherite_tanto_of_tamatori_hime", () -> (NETHERITE_TANTO_OF_TAMATORI_HIME = KenseiTantoItem.createNetherite()));

        // Same registration order as the Fabric original. These only queue suppliers; the items are
        // instantiated during the ITEM RegisterEvent.
        WeaponRegistry.registerExternalItem("naginata_of_the_nobushi", WeaponType.NAGINATA, () -> NAGINATA_OF_THE_NOBUSHI);
        WeaponRegistry.registerExternalItem("kanabo_of_otakemaru", WeaponType.KANABO, () -> KANABO_OF_OTAKEMARU);
        WeaponRegistry.registerExternalItem("tetsubo_of_the_hatamoto", WeaponType.TETSUBO, () -> TETSUBO_OF_THE_HATAMOTO);
        WeaponRegistry.registerExternalItem("odachi_of_the_shugodai", WeaponType.ODACHI, () -> ODACHI_OF_THE_SHUGODAI);
        WeaponRegistry.registerExternalItem("yari_of_the_taisho", WeaponType.YARI, () -> YARI_OF_THE_TAISHO);
        WeaponRegistry.registerExternalItem("tanto_of_tamatori_hime", WeaponType.TANTO, () -> TANTO_OF_TAMATORI_HIME);
        WeaponRegistry.registerExternalItem("netherite_naginata_of_the_nobushi", WeaponType.NAGINATA, () -> NETHERITE_NAGINATA_OF_THE_NOBUSHI);
        WeaponRegistry.registerExternalItem("netherite_kanabo_of_otakemaru", WeaponType.KANABO, () -> NETHERITE_KANABO_OF_OTAKEMARU);
        WeaponRegistry.registerExternalItem("netherite_tetsubo_of_the_hatamoto", WeaponType.TETSUBO, () -> NETHERITE_TETSUBO_OF_THE_HATAMOTO);
        WeaponRegistry.registerExternalItem("netherite_odachi_of_the_shugodai", WeaponType.ODACHI, () -> NETHERITE_ODACHI_OF_THE_SHUGODAI);
        WeaponRegistry.registerExternalItem("netherite_yari_of_the_taisho", WeaponType.YARI, () -> NETHERITE_YARI_OF_THE_TAISHO);
        WeaponRegistry.registerExternalItem("netherite_tanto_of_tamatori_hime", WeaponType.TANTO, () -> NETHERITE_TANTO_OF_TAMATORI_HIME);

        CreativeTabHelper.register(CreativeModeTabs.COMBAT, event -> {
            CreativeTabAdds.after(event, Items.DIAMOND_BOOTS, DAIMYO_KABUTO, DAIMYO_DO, DAIMYO_HAIDATE, DAIMYO_KUSAZURI);
            CreativeTabAdds.after(
                event, Items.NETHERITE_BOOTS, NETHERITE_DAIMYO_KABUTO, NETHERITE_DAIMYO_DO, NETHERITE_DAIMYO_HAIDATE, NETHERITE_DAIMYO_KUSAZURI
            );
            CreativeTabAdds.after(event, Items.NETHERITE_SWORD, BLADE_OF_THE_KENSEI, NETHERITE_BLADE_OF_THE_KENSEI);
        });
    }
}
