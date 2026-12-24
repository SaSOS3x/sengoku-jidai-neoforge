package com.shioh.sengoku.init;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.block.GrassBedBlock;
import com.shioh.sengoku.registry.CreativeTabHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Items;

// NeoForge port: registries are frozen at mod construction, so the grass-bed BlockItem is created
// inside its DeferredRegister supplier. BLOCK registration (GrassBedBlockReg) runs before ITEM, so
// GrassBedBlockReg.GRASS_BED is already populated when the supplier below runs; the creative-tab
// filler runs even later. Original ids/list order ("grass_bed", WHITE_BED added after the bed) kept.
public class GrassBedItemInit {
    public static final Properties bedProperties = new Properties().stacksTo(1);
    public static final Properties boundBambooBedProperties = new Properties().stacksTo(16);
    public static BlockItem GRASS_BED_I;
    public static final List<Item> more_bed_items = new ArrayList<>();

    public static void registerBedItems() {
        SengokuNeoForge.ITEM_REGISTRAR.register("grass_bed", () -> {
            GrassBedBlock block = GrassBedBlockReg.GRASS_BED;
            GRASS_BED_I = new BlockItem(block, boundBambooBedProperties);
            // Same effect as the original registerBedItem: derive the id from bedWoodType, add to
            // the list, and append to FUNCTIONAL_BLOCKS.
            if (!"grass".equals(block.bedWoodType)) {
                throw new IllegalStateException("Unexpected grass bed wood type: " + block.bedWoodType);
            }
            more_bed_items.add(GRASS_BED_I);
            return GRASS_BED_I;
        });
        CreativeTabHelper.register(CreativeModeTabs.FUNCTIONAL_BLOCKS, event -> CreativeTabAdds.append(event, GRASS_BED_I));
        more_bed_items.add(Items.WHITE_BED);
    }
}
