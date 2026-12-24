package com.shioh.sengoku.init;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.item.RiceItem;
import com.shioh.sengoku.item.TeaBottleItem;
import com.shioh.sengoku.registry.CreativeTabHelper;
import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item.Properties;

// NeoForge port: Item.<init> also calls createIntrusiveHolder on the (frozen) registry, so items must
// be created lazily inside DeferredRegister suppliers, not eagerly. Fields keep their original types
// and populate at RegisterEvent. Fabric ItemGroupEvents is replaced by CreativeTabHelper (NeoForge
// BuildCreativeModeTabContentsEvent). NeoForge's insertAfter throws when the anchor is not in the tab,
// whereas Fabric's addAfter appended to the end in that case, so the fillers below only reference
// anchors that already exist at that point (vanilla items or stacks inserted just before).
public class TansuItemReg {
    public static BlockItem OAK_TANSU_I;
    public static BlockItem SPRUCE_TANSU_I;
    public static BlockItem BIRCH_TANSU_I;
    public static BlockItem JUNGLE_TANSU_I;
    public static BlockItem ACACIA_TANSU_I;
    public static BlockItem DARK_OAK_TANSU_I;
    public static BlockItem MANGROVE_TANSU_I;
    public static BlockItem CHERRY_TANSU_I;
    public static BlockItem BAMBOO_TANSU_I;
    public static BlockItem CRIMSON_TANSU_I;
    public static BlockItem WARPED_TANSU_I;
    public static BlockItem SAKE_BARREL_I;
    public static BlockItem FISHING_NET_I;
    public static BlockItem BASKET_I;
    public static BlockItem BOILING_POT_I;
    public static Item RICE_I;
    public static Item RAMIE_I;
    public static Item RAMIE_FIBER;
    public static Item TEA_LEAF;
    public static Item TEA_SEEDS;
    public static Item TEA_BOTTLE;

    private static <T extends Item> void reg(String id, Supplier<T> supplier) {
        SengokuNeoForge.ITEM_REGISTRAR.register(id, supplier);
    }

    public static void registerItems() {
        // Tansu cabinet BlockItems: id is "<tansuWoodType>_tansu_cabinet" (same as the block id).
        reg("oak_tansu_cabinet", () -> OAK_TANSU_I = new BlockItem(TansuBlockReg.OAK_TANSU, new Properties()));
        reg("black_pine_tansu_cabinet", () -> SPRUCE_TANSU_I = new BlockItem(TansuBlockReg.SPRUCE_TANSU, new Properties()));
        reg("birch_tansu_cabinet", () -> BIRCH_TANSU_I = new BlockItem(TansuBlockReg.BIRCH_TANSU, new Properties()));
        reg("kiso_tansu_cabinet", () -> JUNGLE_TANSU_I = new BlockItem(TansuBlockReg.JUNGLE_TANSU, new Properties()));
        reg("keyaki_tansu_cabinet", () -> ACACIA_TANSU_I = new BlockItem(TansuBlockReg.ACACIA_TANSU, new Properties()));
        reg("dark_cedar_tansu_cabinet", () -> DARK_OAK_TANSU_I = new BlockItem(TansuBlockReg.DARK_OAK_TANSU, new Properties()));
        reg("mangrove_tansu_cabinet", () -> MANGROVE_TANSU_I = new BlockItem(TansuBlockReg.MANGROVE_TANSU, new Properties()));
        reg("sakura_tansu_cabinet", () -> CHERRY_TANSU_I = new BlockItem(TansuBlockReg.CHERRY_TANSU, new Properties()));
        reg("bamboo_tansu_cabinet", () -> BAMBOO_TANSU_I = new BlockItem(TansuBlockReg.BAMBOO_TANSU, new Properties()));
        reg("bloodgood_tansu_cabinet", () -> CRIMSON_TANSU_I = new BlockItem(TansuBlockReg.CRIMSON_TANSU, new Properties().fireResistant()));
        reg("weeping_willow_tansu_cabinet", () -> WARPED_TANSU_I = new BlockItem(TansuBlockReg.WARPED_TANSU, new Properties().fireResistant()));
        reg("sake_barrel", () -> SAKE_BARREL_I = new BlockItem(TansuBlockReg.SAKE_BARREL, new Properties()));
        reg("fishing_net", () -> FISHING_NET_I = new BlockItem(TansuBlockReg.FISHING_NET, new Properties()));
        reg("basket", () -> BASKET_I = new BlockItem(TansuBlockReg.BASKET, new Properties()));
        reg("boiling_pot", () -> BOILING_POT_I = new BlockItem(TansuBlockReg.BOILING_POT, new Properties()));
        reg("rice", () -> RICE_I = new RiceItem(TansuBlockReg.RICE_CROP, new Properties()));
        reg("ramie", () -> RAMIE_I = new BlockItem(TansuBlockReg.RAMIE_CROP, new Properties()));
        reg("ramie_fiber", () -> RAMIE_FIBER = new Item(new Properties()));
        reg("tea_leaf", () -> TEA_LEAF = new Item(new Properties()));
        reg("tea_seeds", () -> TEA_SEEDS = new ItemNameBlockItem(TansuBlockReg.TEA_CROP, new Properties()));
        reg("tea_bottle", () -> TEA_BOTTLE = new TeaBottleItem(new Properties()));

        // Functional Blocks: barrel -> 11 tansu cabinets (oak..weeping_willow) -> sake_barrel ->
        // fishing_net -> basket -> boiling_pot. Each stack is inserted after the previous one, which is
        // equivalent to the original chained addAfter(..., one item) calls. (sake_brewery is inserted
        // after Items.BREWING_STAND by TansuBlockReg.)
        CreativeTabHelper.register(CreativeModeTabs.FUNCTIONAL_BLOCKS, event -> {
            Item[] chain = {
                OAK_TANSU_I, SPRUCE_TANSU_I, BIRCH_TANSU_I, JUNGLE_TANSU_I, ACACIA_TANSU_I, DARK_OAK_TANSU_I,
                MANGROVE_TANSU_I, CHERRY_TANSU_I, BAMBOO_TANSU_I, CRIMSON_TANSU_I, WARPED_TANSU_I,
                SAKE_BARREL_I, FISHING_NET_I, BASKET_I, BOILING_POT_I
            };
            ItemStack anchor = new ItemStack(Items.BARREL);
            for (Item item : chain) {
                CreativeTabAdds.after(event, anchor.getItem(), item);
                anchor = new ItemStack(item);
            }
        });

        // Food & Drinks: rice after potato, tea_leaf after rice, tea_bottle after honey bottle.
        // The original also queued an addAfter(RICE_I, TEA_LEAF) before RICE_I existed in the tab; Fabric
        // appended that one to the end (a second TEA_LEAF stack), and later added TEA_LEAF after RICE_I.
        // NeoForge rejects duplicate entries, so the intended single TEA_LEAF stays right after RICE_I.
        CreativeTabHelper.register(CreativeModeTabs.FOOD_AND_DRINKS, event -> {
            CreativeTabAdds.after(event, Items.POTATO, RICE_I);
            CreativeTabAdds.after(event, RICE_I, TEA_LEAF);
            CreativeTabAdds.after(event, Items.HONEY_BOTTLE, TEA_BOTTLE);
        });

        // Natural Blocks: tea_seeds after beetroot_seeds, ramie after tea_seeds.
        CreativeTabHelper.register(CreativeModeTabs.NATURAL_BLOCKS, event -> {
            CreativeTabAdds.after(event, Items.BEETROOT_SEEDS, TEA_SEEDS);
            CreativeTabAdds.after(event, TEA_SEEDS, RAMIE_I);
        });

        // Ingredients: ramie_fiber after bone, tea_leaf after ramie_fiber.
        CreativeTabHelper.register(CreativeModeTabs.INGREDIENTS, event -> {
            CreativeTabAdds.after(event, Items.BONE, RAMIE_FIBER);
            CreativeTabAdds.after(event, RAMIE_FIBER, TEA_LEAF);
        });
    }
}
