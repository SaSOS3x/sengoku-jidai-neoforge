package com.shioh.sengoku.init;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.block.ShikiRakedGravelBlock;
import com.shioh.sengoku.block.ShikiRakedSandBlock;
import com.shioh.sengoku.block.ShirakawaSunaBlock;
import com.shioh.sengoku.item.ZenGardenRakeItem;
import com.shioh.sengoku.registry.CreativeTabHelper;
import com.shioh.sengoku.registry.helper.Reggie;
import com.shioh.sengoku.registry.helper.Suppliers;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

// NeoForge port: blocks are created lazily during RegisterEvent (frozen at construction); items and
// creative-tab entries deferred likewise. Fields populate when the suppliers run.
public final class ZenGardenReg {
    public static Block SHIKI_SAND;
    public static Block SHIKI_GRAVEL;
    public static Block SHIRAKAWA_SUNA;
    public static Item SHIKI_SAND_ITEM;
    public static Item SHIKI_GRAVEL_ITEM;
    public static Item SHIRAKAWA_SUNA_ITEM;
    public static Item ZEN_GARDEN_RAKE;

    @SuppressWarnings("rawtypes")
    private static final Reggie BLOCK_REGISTRAR = SengokuNeoForge.REGISTRARS.get(Registries.BLOCK);

    private ZenGardenReg() {
    }

    @SuppressWarnings("unchecked")
    public static void registerBlocks() {
        Supplier<Block> sand = Suppliers.memoize(() -> (SHIKI_SAND = new ShikiRakedSandBlock(Properties.of().mapColor(MapColor.SAND).strength(0.5F).sound(SoundType.SAND).noLootTable())));
        Supplier<Block> gravel = Suppliers.memoize(() -> (SHIKI_GRAVEL = new ShikiRakedGravelBlock(Properties.of().mapColor(MapColor.STONE).strength(0.6F).sound(SoundType.GRAVEL).noLootTable())));
        Supplier<Block> suna = Suppliers.memoize(() -> (SHIRAKAWA_SUNA = new ShirakawaSunaBlock(Properties.ofFullCopy(Blocks.WHITE_CONCRETE_POWDER).noLootTable())));
        BLOCK_REGISTRAR.register("shiki_sand", sand);
        BLOCK_REGISTRAR.register("shiki_gravel", gravel);
        BLOCK_REGISTRAR.register("shirakawa_suna", suna);
        Constants.LOG.info("Registered zen garden shiki blocks");
    }

    public static void registerItems() {
        SengokuNeoForge.ITEM_REGISTRAR.register("shiki_sand", () -> (SHIKI_SAND_ITEM = new BlockItem(SHIKI_SAND, new Item.Properties())));
        SengokuNeoForge.ITEM_REGISTRAR.register("shiki_gravel", () -> (SHIKI_GRAVEL_ITEM = new BlockItem(SHIKI_GRAVEL, new Item.Properties())));
        SengokuNeoForge.ITEM_REGISTRAR.register("shirakawa_suna", () -> (SHIRAKAWA_SUNA_ITEM = new BlockItem(SHIRAKAWA_SUNA, new Item.Properties())));
        SengokuNeoForge.ITEM_REGISTRAR.register("zen_garden_rake", () -> (ZEN_GARDEN_RAKE = new ZenGardenRakeItem(new Item.Properties().durability(512))));

        CreativeTabHelper.register(CreativeModeTabs.FUNCTIONAL_BLOCKS, event -> {
            CreativeTabAdds.after(event, Items.SUSPICIOUS_SAND, SHIKI_SAND_ITEM);
            CreativeTabAdds.after(event, Items.SUSPICIOUS_GRAVEL, SHIKI_GRAVEL_ITEM);
            CreativeTabAdds.after(event, SHIKI_SAND_ITEM, SHIRAKAWA_SUNA_ITEM);
        });
        CreativeTabHelper.register(CreativeModeTabs.TOOLS_AND_UTILITIES, event ->
            CreativeTabAdds.after(event, Items.BRUSH, ZEN_GARDEN_RAKE));
        Constants.LOG.info("Registered zen garden items");
    }
}
