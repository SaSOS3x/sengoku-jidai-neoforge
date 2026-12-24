package com.shioh.sengoku.init;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.block.IronSandBlock;
import com.shioh.sengoku.registry.CreativeTabHelper;
import com.shioh.sengoku.registry.helper.Reggie;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

// NeoForge port: the block and its BlockItem are created lazily during RegisterEvent (BLOCK runs
// before ITEM, so IRON_SAND is already populated when the item supplier runs). Fields keep the
// original names and types and are filled by the suppliers.
public final class IronSandReg {
    public static Block IRON_SAND;
    public static Item IRON_SAND_ITEM;

    @SuppressWarnings("rawtypes")
    private static final Reggie BLOCK_REGISTRAR = SengokuNeoForge.REGISTRARS.get(Registries.BLOCK);

    private IronSandReg() {
    }

    @SuppressWarnings("unchecked")
    public static void registerBlocks() {
        BLOCK_REGISTRAR.register(
            "iron_sand",
            () -> IRON_SAND = new IronSandBlock(
                Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F).sound(SoundType.SAND).requiresCorrectToolForDrops().noLootTable()
            )
        );
        Constants.LOG.info("Registered iron sand block");
    }

    public static void registerItems() {
        SengokuNeoForge.ITEM_REGISTRAR.register(
            "iron_sand",
            () -> IRON_SAND_ITEM = new BlockItem(IRON_SAND, new net.minecraft.world.item.Item.Properties())
        );
        CreativeTabHelper.register(CreativeModeTabs.NATURAL_BLOCKS, event -> CreativeTabAdds.after(event, Items.GRAVEL, IRON_SAND_ITEM));
        Constants.LOG.info("Registered iron sand item");
    }
}
