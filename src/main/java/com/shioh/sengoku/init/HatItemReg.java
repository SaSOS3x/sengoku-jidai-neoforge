package com.shioh.sengoku.init;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.item.HatArmorItem;
import com.shioh.sengoku.registry.CreativeTabHelper;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

// NeoForge port: Item.<init> calls createIntrusiveHolder on the registry, which is frozen at mod
// construction, so every item is created lazily inside its DeferredRegister supplier and the public
// fields are populated during the ITEM RegisterEvent. The creative-tab filler runs after that.
public final class HatItemReg {
    public static Item STRAW_HAT;
    public static Item BLACK_STRAW_HAT;
    public static Item WHITE_STRAW_HAT;
    public static Item SANDO_HAT;
    public static Item BLACK_SANDO_HAT;
    public static Item WHITE_SANDO_HAT;
    public static Item TENGAI_HAT;
    public static Item STRAW_CAPE;
    public static Item BLACK_STRAW_CAPE;
    public static Item WHITE_STRAW_CAPE;

    private HatItemReg() {
    }

    public static void registerItems() {
        SengokuNeoForge.ITEM_REGISTRAR.register("straw_hat", () -> (STRAW_HAT = HatArmorItem.createStrawHat()));
        SengokuNeoForge.ITEM_REGISTRAR.register("black_straw_hat", () -> (BLACK_STRAW_HAT = HatArmorItem.createBlackStrawHat()));
        SengokuNeoForge.ITEM_REGISTRAR.register("white_straw_hat", () -> (WHITE_STRAW_HAT = HatArmorItem.createWhiteStrawHat()));
        SengokuNeoForge.ITEM_REGISTRAR.register("sando_hat", () -> (SANDO_HAT = HatArmorItem.createSandoHat()));
        SengokuNeoForge.ITEM_REGISTRAR.register("black_sando_hat", () -> (BLACK_SANDO_HAT = HatArmorItem.createBlackSandoHat()));
        SengokuNeoForge.ITEM_REGISTRAR.register("white_sando_hat", () -> (WHITE_SANDO_HAT = HatArmorItem.createWhiteSandoHat()));
        SengokuNeoForge.ITEM_REGISTRAR.register("tengai_hat", () -> (TENGAI_HAT = HatArmorItem.createTengaiHat()));
        SengokuNeoForge.ITEM_REGISTRAR.register("straw_cape", () -> (STRAW_CAPE = HatArmorItem.createStrawCape()));
        SengokuNeoForge.ITEM_REGISTRAR.register("black_straw_cape", () -> (BLACK_STRAW_CAPE = HatArmorItem.createBlackStrawCape()));
        SengokuNeoForge.ITEM_REGISTRAR.register("white_straw_cape", () -> (WHITE_STRAW_CAPE = HatArmorItem.createWhiteStrawCape()));
        CreativeTabHelper.register(CreativeModeTabs.COMBAT, event -> CreativeTabAdds.after(
            event,
            Items.TURTLE_HELMET,
            STRAW_HAT,
            BLACK_STRAW_HAT,
            WHITE_STRAW_HAT,
            SANDO_HAT,
            BLACK_SANDO_HAT,
            WHITE_SANDO_HAT,
            TENGAI_HAT,
            STRAW_CAPE,
            BLACK_STRAW_CAPE,
            WHITE_STRAW_CAPE
        ));
    }
}
