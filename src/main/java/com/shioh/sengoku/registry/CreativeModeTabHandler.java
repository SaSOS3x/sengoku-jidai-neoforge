package com.shioh.sengoku.registry;

import com.shioh.sengoku.init.CreativeTabAdds;
import com.shioh.sengoku.init.KenseiItemReg;
import com.shioh.sengoku.struct.WeaponType;
import java.util.Map.Entry;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

// NeoForge port of the Fabric CreativeModeTabHandler (T4.4). The original registers one
// ItemGroupEvents.modifyEntriesEvent(tab) callback per block below; here each callback is registered
// through CreativeTabHelper (a single mod-bus BuildCreativeModeTabContentsEvent dispatcher) in the
// same order. The entry calls are mapped through CreativeTabAdds, which reproduces the effective
// Fabric semantics:
//   entries.prepend(item)              -> move item to the front (a series ends up reversed)
//   entries.addAfter(anchor, item)      -> move/insert item right after the anchor, append if absent
//   entries.accept(item)                -> append if not present
// Fabric allowed duplicate stacks in its temporary lists and then collapsed them when re-adding to
// the vanilla ItemStack sets (first occurrence wins); NeoForge's tab sets throw on duplicates, so
// CreativeTabAdds performs the equivalent move/remove explicitly.
//
// Wiring (SengokuNeoForge is owned by lead): call CreativeModeTabHandler.buildContents() from the
// @Mod constructor after ModSpawnEggs.register() (all it does is queue fillers; item/block fields are
// read later when the tab is built, after registration).
public class CreativeModeTabHandler {
    public static void buildContents() {
        CreativeTabHelper.register(CreativeModeTabs.BUILDING_BLOCKS, entries -> {
            CreativeTabAdds.prepend(entries, Items.DARK_OAK_BUTTON);
            CreativeTabAdds.prepend(entries, Items.DARK_OAK_PRESSURE_PLATE);
            CreativeTabAdds.prepend(entries, Items.DARK_OAK_TRAPDOOR);
            if (SengokuBlocks.SHOJI_FRAMES.containsKey("dark_cedar_covered_shoji_frame")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_FRAMES.get("dark_cedar_covered_shoji_frame").asItem());
            }

            if (SengokuBlocks.SHOJI_FRAMES.containsKey("dark_cedar_checkered_shoji_frame")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_FRAMES.get("dark_cedar_checkered_shoji_frame").asItem());
            }

            if (SengokuBlocks.SHOJI_FRAMES.containsKey("dark_cedar_paly_shoji_frame")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_FRAMES.get("dark_cedar_paly_shoji_frame").asItem());
            }

            if (SengokuBlocks.SHOJI_FRAMES.containsKey("dark_cedar_shoji_frame")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_FRAMES.get("dark_cedar_shoji_frame").asItem());
            }

            if (SengokuBlocks.SHOJI_PANELS.containsKey("dark_cedar_checkered_shoji_panel")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_PANELS.get("dark_cedar_checkered_shoji_panel").asItem());
            }

            if (SengokuBlocks.SHOJI_PANELS.containsKey("dark_cedar_paly_shoji_panel")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_PANELS.get("dark_cedar_paly_shoji_panel").asItem());
            }

            if (SengokuBlocks.SHOJI_PANELS.containsKey("dark_cedar_shoji_panel")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_PANELS.get("dark_cedar_shoji_panel").asItem());
            }

            if (SengokuBlocks.SHOJI_DOORS.containsKey("dark_cedar_checkered_triple_shoji_door")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_DOORS.get("dark_cedar_checkered_triple_shoji_door").asItem());
            }

            if (SengokuBlocks.SHOJI_DOORS.containsKey("dark_cedar_paly_triple_shoji_door")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_DOORS.get("dark_cedar_paly_triple_shoji_door").asItem());
            }

            if (SengokuBlocks.SHOJI_DOORS.containsKey("dark_cedar_triple_shoji_door")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_DOORS.get("dark_cedar_triple_shoji_door").asItem());
            }

            if (SengokuBlocks.SHOJI_DOORS.containsKey("dark_cedar_checkered_double_shoji_door")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_DOORS.get("dark_cedar_checkered_double_shoji_door").asItem());
            }

            if (SengokuBlocks.SHOJI_DOORS.containsKey("dark_cedar_paly_double_shoji_door")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_DOORS.get("dark_cedar_paly_double_shoji_door").asItem());
            }

            if (SengokuBlocks.SHOJI_DOORS.containsKey("dark_cedar_double_shoji_door")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_DOORS.get("dark_cedar_double_shoji_door").asItem());
            }

            if (SengokuBlocks.SHOJI_DOORS.containsKey("dark_cedar_checkered_shoji_door")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_DOORS.get("dark_cedar_checkered_shoji_door").asItem());
            }

            if (SengokuBlocks.SHOJI_DOORS.containsKey("dark_cedar_paly_shoji_door")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_DOORS.get("dark_cedar_paly_shoji_door").asItem());
            }

            if (SengokuBlocks.SHOJI_DOORS.containsKey("dark_cedar_shoji_door")) {
                CreativeTabAdds.prepend(entries, SengokuBlocks.SHOJI_DOORS.get("dark_cedar_shoji_door").asItem());
            }

            CreativeTabAdds.prepend(entries, Items.DARK_OAK_DOOR);
            CreativeTabAdds.prepend(entries, Items.DARK_OAK_FENCE_GATE);
            CreativeTabAdds.prepend(entries, Items.DARK_OAK_FENCE);

            for (Entry<String, Block> entry : SengokuBlocks.SHIRASU_YELLOWS.entrySet()) {
                if (entry.getKey().startsWith("dark_cedar")) {
                    CreativeTabAdds.prepend(entries, entry.getValue().asItem());
                }
            }

            for (Entry<String, Block> entry : SengokuBlocks.SHIRASU_WALLS.entrySet()) {
                if (entry.getKey().startsWith("dark_cedar")) {
                    CreativeTabAdds.prepend(entries, entry.getValue().asItem());
                }
            }

            for (Entry<String, Block> entry : SengokuBlocks.TATAMI_MATS.entrySet()) {
                if (entry.getKey().startsWith("dark_cedar")) {
                    CreativeTabAdds.prepend(entries, entry.getValue().asItem());
                }
            }

            for (Entry<String, Block> entry : SengokuBlocks.TATAMI_BLOCKS.entrySet()) {
                if (entry.getKey().startsWith("dark_cedar")) {
                    CreativeTabAdds.prepend(entries, entry.getValue().asItem());
                }
            }

            CreativeTabAdds.prepend(entries, Items.DARK_OAK_SLAB);
            CreativeTabAdds.prepend(entries, Items.DARK_OAK_STAIRS);
            CreativeTabAdds.prepend(entries, Items.DARK_OAK_PLANKS);

            for (Entry<String, Block> entry : SengokuBlocks.LACQUERED_WOODS.entrySet()) {
                if (entry.getKey().contains("dark_cedar")) {
                    CreativeTabAdds.prepend(entries, entry.getValue().asItem());
                }
            }

            for (Entry<String, Block> entry : SengokuBlocks.LACQUERED_LOGS.entrySet()) {
                if (entry.getKey().contains("dark_cedar")) {
                    CreativeTabAdds.prepend(entries, entry.getValue().asItem());
                }
            }

            CreativeTabAdds.prepend(entries, Items.STRIPPED_DARK_OAK_WOOD);
            CreativeTabAdds.prepend(entries, Items.STRIPPED_DARK_OAK_LOG);
            CreativeTabAdds.prepend(entries, Items.DARK_OAK_WOOD);
            CreativeTabAdds.prepend(entries, Items.DARK_OAK_LOG);
        });
        CreativeTabHelper.register(CreativeModeTabs.BUILDING_BLOCKS, entries -> {
            addTatamiAfter(entries, Items.OAK_SLAB, "oak");
            addShirasuAfter(entries, Items.OAK_FENCE, "oak");
            addLacqueredAfter(entries, Items.OAK_PLANKS, "oak");
            addShikkuiAfter(entries, Items.OAK_PLANKS, "oak");
            addTatamiAfter(entries, Items.BIRCH_SLAB, "birch");
            addShirasuAfter(entries, Items.BIRCH_FENCE, "birch");
            addLacqueredAfter(entries, Items.BIRCH_PLANKS, "birch");
            addShikkuiAfter(entries, Items.BIRCH_PLANKS, "birch");
            addTatamiAfter(entries, Items.SPRUCE_SLAB, "black_pine");
            addShirasuAfter(entries, Items.SPRUCE_FENCE, "black_pine");
            addLacqueredAfter(entries, Items.SPRUCE_PLANKS, "black_pine");
            addShikkuiAfter(entries, Items.SPRUCE_PLANKS, "black_pine");
            addTatamiAfter(entries, Items.ACACIA_SLAB, "keyaki");
            addShirasuAfter(entries, Items.ACACIA_FENCE, "keyaki");
            addLacqueredAfter(entries, Items.ACACIA_PLANKS, "keyaki");
            addShikkuiAfter(entries, Items.ACACIA_PLANKS, "keyaki");
            addTatamiAfter(entries, Items.JUNGLE_SLAB, "kiso");
            addShirasuAfter(entries, Items.JUNGLE_FENCE, "kiso");
            addLacqueredAfter(entries, Items.JUNGLE_PLANKS, "kiso");
            addShikkuiAfter(entries, Items.JUNGLE_PLANKS, "kiso");
            addTatamiAfter(entries, Items.MANGROVE_SLAB, "mangrove");
            addShirasuAfter(entries, Items.MANGROVE_FENCE, "mangrove");
            addLacqueredAfter(entries, Items.MANGROVE_PLANKS, "mangrove");
            addShikkuiAfter(entries, Items.MANGROVE_PLANKS, "mangrove");
            addTatamiAfter(entries, Items.BAMBOO_SLAB, "bamboo");
            addShirasuAfter(entries, Items.BAMBOO_FENCE, "bamboo");
            addLacqueredAfter(entries, Items.BAMBOO_PLANKS, "bamboo");
            addShikkuiAfter(entries, Items.BAMBOO_PLANKS, "bamboo");
            addTatamiAfter(entries, Items.CHERRY_SLAB, "sakura");
            addShirasuAfter(entries, Items.CHERRY_FENCE, "sakura");
            addLacqueredAfter(entries, Items.CHERRY_PLANKS, "sakura");
            addShikkuiAfter(entries, Items.CHERRY_PLANKS, "sakura");
            addTatamiAfter(entries, Items.CRIMSON_SLAB, "bloodgood");
            addShirasuAfter(entries, Items.CRIMSON_FENCE, "bloodgood");
            addLacqueredAfter(entries, Items.CRIMSON_PLANKS, "bloodgood");
            addShikkuiAfter(entries, Items.CRIMSON_PLANKS, "bloodgood");
            addTatamiAfter(entries, Items.WARPED_SLAB, "weeping_willow");
            addShirasuAfter(entries, Items.WARPED_FENCE, "weeping_willow");
            addLacqueredAfter(entries, Items.WARPED_PLANKS, "weeping_willow");
            addShikkuiAfter(entries, Items.WARPED_PLANKS, "weeping_willow");
            addShikkuiAfter(entries, Items.DARK_OAK_PLANKS, "dark_cedar");
        });
        CreativeTabHelper.register(CreativeModeTabs.BUILDING_BLOCKS, entries -> {
            addShojiAfter(entries, Items.OAK_DOOR, "oak");
            addShojiAfter(entries, Items.BIRCH_DOOR, "birch");
            addShojiAfter(entries, Items.SPRUCE_DOOR, "black_pine");
            addShojiAfter(entries, Items.ACACIA_DOOR, "keyaki");
            addShojiAfter(entries, Items.JUNGLE_DOOR, "kiso");
            addShojiAfter(entries, Items.MANGROVE_DOOR, "mangrove");
            addShojiAfter(entries, Items.BAMBOO_DOOR, "bamboo");
            addShojiAfter(entries, Items.CHERRY_DOOR, "sakura");
            addShojiAfter(entries, Items.CRIMSON_DOOR, "bloodgood");
            addShojiAfter(entries, Items.WARPED_DOOR, "weeping_willow");
        });
        CreativeTabHelper.register(CreativeModeTabs.NATURAL_BLOCKS, entries -> {
            if (SengokuBlocks.LIMESTONE_COAL_ORE != null) {
                CreativeTabAdds.after(entries, Items.COAL_ORE, SengokuBlocks.LIMESTONE_COAL_ORE.asItem());
            }

            if (SengokuBlocks.LIMESTONE_IRON_ORE != null) {
                CreativeTabAdds.after(entries, Items.IRON_ORE, SengokuBlocks.LIMESTONE_IRON_ORE.asItem());
            }

            if (SengokuBlocks.LIMESTONE_COPPER_ORE != null) {
                CreativeTabAdds.after(entries, Items.COPPER_ORE, SengokuBlocks.LIMESTONE_COPPER_ORE.asItem());
            }

            if (SengokuBlocks.LIMESTONE_GOLD_ORE != null) {
                CreativeTabAdds.after(entries, Items.GOLD_ORE, SengokuBlocks.LIMESTONE_GOLD_ORE.asItem());
            }

            if (SengokuBlocks.LIMESTONE_DIAMOND_ORE != null) {
                CreativeTabAdds.after(entries, Items.DIAMOND_ORE, SengokuBlocks.LIMESTONE_DIAMOND_ORE.asItem());
            }

            if (SengokuBlocks.LIMESTONE_JADE_ORE != null) {
                CreativeTabAdds.after(entries, Items.EMERALD_ORE, SengokuBlocks.LIMESTONE_JADE_ORE.asItem());
            }

            if (SengokuBlocks.LIMESTONE_LAPIS_ORE != null) {
                CreativeTabAdds.after(entries, Items.LAPIS_ORE, SengokuBlocks.LIMESTONE_LAPIS_ORE.asItem());
            }

            if (SengokuBlocks.LIMESTONE_REDSTONE_ORE != null) {
                CreativeTabAdds.after(entries, Items.REDSTONE_ORE, SengokuBlocks.LIMESTONE_REDSTONE_ORE.asItem());
            }
        });
        CreativeTabHelper.register(CreativeModeTabs.NATURAL_BLOCKS, entries -> {
            CreativeTabAdds.after(entries, Items.OAK_LEAVES, SengokuBlocks.BLOODGOOD_LEAVES.asItem());
            CreativeTabAdds.after(entries, SengokuBlocks.BLOODGOOD_LEAVES.asItem(), SengokuBlocks.WEEPING_WILLOW_LEAVES.asItem());
            CreativeTabAdds.after(entries, SengokuBlocks.WEEPING_WILLOW_LEAVES.asItem(), SengokuBlocks.WEEPING_BLOSSOM_LEAVES.asItem());
            CreativeTabAdds.after(entries, SengokuBlocks.WEEPING_BLOSSOM_LEAVES.asItem(), SengokuBlocks.GINKGO_LEAVES.asItem());
            CreativeTabAdds.after(entries, SengokuBlocks.GINKGO_LEAVES.asItem(), SengokuBlocks.MAPLE_LEAVES.asItem());
            CreativeTabAdds.after(entries, SengokuBlocks.GINKGO_LEAVES.asItem(), SengokuBlocks.MAPLE_LEAVES.asItem());
            CreativeTabAdds.after(entries, SengokuBlocks.MAPLE_LEAVES.asItem(), SengokuBlocks.AUTUMNAL_OAK_LEAVES.asItem());
            CreativeTabAdds.after(entries, SengokuBlocks.AUTUMNAL_OAK_LEAVES.asItem(), SengokuBlocks.AUTUMNAL_BIRCH_LEAVES.asItem());
            CreativeTabAdds.after(entries, SengokuBlocks.AUTUMNAL_BIRCH_LEAVES.asItem(), SengokuBlocks.AUTUMNAL_BLACK_PINE_LEAVES.asItem());
            CreativeTabAdds.after(entries, SengokuBlocks.AUTUMNAL_BLACK_PINE_LEAVES.asItem(), SengokuBlocks.AUTUMNAL_DARK_CEDAR_LEAVES.asItem());
            CreativeTabAdds.after(entries, SengokuBlocks.AUTUMNAL_DARK_CEDAR_LEAVES.asItem(), SengokuBlocks.AUTUMNAL_KEYAKI_LEAVES.asItem());
            CreativeTabAdds.after(entries, SengokuBlocks.AUTUMNAL_KEYAKI_LEAVES.asItem(), SengokuBlocks.AUTUMNAL_KISO_LEAVES.asItem());
            CreativeTabAdds.after(entries, SengokuBlocks.AUTUMNAL_KISO_LEAVES.asItem(), SengokuBlocks.AUTUMNAL_MANGROVE_LEAVES.asItem());
            CreativeTabAdds.after(entries, Items.OAK_SAPLING, SengokuBlocks.GINKGO_SAPLING.asItem());
            CreativeTabAdds.after(entries, SengokuBlocks.GINKGO_SAPLING.asItem(), SengokuBlocks.MAPLE_SAPLING.asItem());
            if (SengokuBlocks.WEEPING_WILLOW_VINES != null) {
                CreativeTabAdds.after(entries, Items.VINE, SengokuBlocks.WEEPING_WILLOW_VINES.asItem());
            }

            if (SengokuBlocks.MANGROVE_VINES != null) {
                CreativeTabAdds.after(entries, Items.VINE, SengokuBlocks.MANGROVE_VINES.asItem());
            }

            if (SengokuBlocks.SAKURA_VINES != null) {
                CreativeTabAdds.after(entries, Items.VINE, SengokuBlocks.SAKURA_VINES.asItem());
            }

            if (SengokuBlocks.COARSE_FARMLAND != null) {
                CreativeTabAdds.after(entries, Items.COARSE_DIRT, SengokuBlocks.COARSE_FARMLAND.asItem());
            }

            CreativeTabAdds.after(entries, Items.HAY_BLOCK, SengokuBlocks.PALE_REEDS_BLOCK.asItem());
            CreativeTabAdds.after(entries, SengokuBlocks.PALE_REEDS_BLOCK.asItem(), SengokuBlocks.DARK_REEDS_BLOCK.asItem());
        });
        CreativeTabHelper.register(CreativeModeTabs.COMBAT, entries -> {
            CreativeTabAdds.after(entries, Items.NETHERITE_AXE, KenseiItemReg.SPLITTING_AXE_OF_KINTARO);
            CreativeTabAdds.after(entries, KenseiItemReg.SPLITTING_AXE_OF_KINTARO, KenseiItemReg.NETHERITE_SPLITTING_AXE_OF_KINTARO);
            Item lastItem = KenseiItemReg.NETHERITE_SPLITTING_AXE_OF_KINTARO;

            for (WeaponType type : WeaponType.values()) {
                for (Item item : WeaponRegistry.getItemsByType(type)) {
                    if (item != null) {
                        CreativeTabAdds.after(entries, lastItem, item);
                        lastItem = item;
                    }
                }
            }
        });
        CreativeTabHelper.register(CreativeModeTabs.SPAWN_EGGS, entries -> {
            CreativeTabAdds.prepend(entries, ModSpawnEggs.YUKI_ONNA_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.WITCH_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.OCELOT_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.WOLF_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.WARLORD_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.WANDERING_TRADER_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.ZOGLIN_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.STRIDER_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.VILLAGER_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.RAVAGER_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.ELDER_GUARDIAN_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.UMI_NYOBO_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.GUARDIAN_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.UMI_INU_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.UMI_BOZU_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.BLAZE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.TURTLE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.SLIME_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.MAGMA_CUBE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.STRAY_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.SILVERFISH_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.ENDERMITE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.CAVE_SPIDER_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.VEX_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.WITHER_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.PANDA_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.TAKEDA_SOHEI_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.TAKEDA_SAMURAI_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.TAKEDA_ASHIGARU_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.TADPOLE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.SQUID_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.SKELETON_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.SHIRYO_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.SHINOBI_LORD_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.SHINOBI_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.WITHER_SKELETON_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.ZOMBIFIED_PIGLIN_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.SHEEP_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.GOAT_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.SATOMI_SOHEI_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.SATOMI_SAMURAI_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.SATOMI_ASHIGARU_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.SARUGAMI_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.ZOMBIE_HORSE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.ENDER_DRAGON_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.RONIN_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.RED_CROWNED_CRANE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.RABBIT_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.PUFFERFISH_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.WARDEN_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.COW_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.EVOKER_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.VINDICATOR_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.PILLAGER_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.HOGLIN_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.SNOW_GOLEM_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.AXOLOTL_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.GHAST_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.ONIKUMA_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.ONI_BRUTE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.ZOMBIE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.OMUKADE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.HUSK_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.BOGGED_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.NINGYO_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.MULE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.TRADER_LLAMA_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.MAIKUBI_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.MACAQUE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.MOOSHROOM_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.ENDERMAN_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.KOJIN_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.TROPICAL_FISH_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.CREEPER_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.ALLAY_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.KOBAYAKAWA_SOHEI_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.KOBAYAKAWA_SAMURAI_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.KOBAYAKAWA_ASHIGARU_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.PIGLIN_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.BREEZE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.DROWNED_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.PHANTOM_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.KAMIIKE_HIME_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.SHULKER_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.SPIDER_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.IKUCHI_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.HITOTSUME_NYUDO_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.HORSE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.BEE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.ARMADILLO_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.CAMEL_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.SNIFFER_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.PIGLIN_BRUTE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.GORYO_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.GASHADOKU_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.GAKI_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.FROG_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.FOX_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.GLOW_SQUID_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.ZOMBIE_VILLAGER_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.DONKEY_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.DOLPHIN_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.LLAMA_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.IRON_GOLEM_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.CROW_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.COD_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.CHICKEN_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.CAT_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.SALMON_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.PIG_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.POLAR_BEAR_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.PARROT_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.BAT_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.BANDIT_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.SKELETON_HORSE_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, ModSpawnEggs.AKUGYO_SPAWN_EGG);
            CreativeTabAdds.prepend(entries, Items.TRIAL_SPAWNER);
            CreativeTabAdds.prepend(entries, Items.SPAWNER);
        });
        CreativeTabHelper.register(CreativeModeTabs.FUNCTIONAL_BLOCKS, entries -> {
            if (SengokuBlocks.PAPER_LANTERN != null) {
                CreativeTabAdds.after(entries, Items.REDSTONE_TORCH, SengokuBlocks.PAPER_LANTERN.asItem());
            }

            if (SengokuBlocks.SOUL_PAPER_LANTERN != null) {
                CreativeTabAdds.after(entries, Items.REDSTONE_TORCH, SengokuBlocks.SOUL_PAPER_LANTERN.asItem());
            }

            if (SengokuBlocks.STONE_LANTERN != null) {
                CreativeTabAdds.after(entries, Items.RESPAWN_ANCHOR, SengokuBlocks.STONE_LANTERN.asItem());
            }

            if (SengokuBlocks.SOUL_STONE_LANTERN != null) {
                CreativeTabAdds.after(entries, Items.RESPAWN_ANCHOR, SengokuBlocks.SOUL_STONE_LANTERN.asItem());
            }

            if (SengokuBlocks.COBBLESTONE_LANTERN != null) {
                CreativeTabAdds.after(entries, Items.RESPAWN_ANCHOR, SengokuBlocks.COBBLESTONE_LANTERN.asItem());
            }

            if (SengokuBlocks.MOSSY_COBBLESTONE_LANTERN != null) {
                CreativeTabAdds.after(entries, Items.RESPAWN_ANCHOR, SengokuBlocks.MOSSY_COBBLESTONE_LANTERN.asItem());
            }

            if (SengokuBlocks.COBBLED_DEEPSLATE_LANTERN != null) {
                CreativeTabAdds.after(entries, Items.RESPAWN_ANCHOR, SengokuBlocks.COBBLED_DEEPSLATE_LANTERN.asItem());
            }

            if (SengokuBlocks.STONE_BRICK_LANTERN != null) {
                CreativeTabAdds.after(entries, Items.RESPAWN_ANCHOR, SengokuBlocks.STONE_BRICK_LANTERN.asItem());
            }

            if (SengokuBlocks.MOSSY_STONE_BRICK_LANTERN != null) {
                CreativeTabAdds.after(entries, Items.RESPAWN_ANCHOR, SengokuBlocks.MOSSY_STONE_BRICK_LANTERN.asItem());
            }

            if (SengokuBlocks.ANDESITE_LANTERN != null) {
                CreativeTabAdds.after(entries, Items.RESPAWN_ANCHOR, SengokuBlocks.ANDESITE_LANTERN.asItem());
            }

            if (SengokuBlocks.DIORITE_LANTERN != null) {
                CreativeTabAdds.after(entries, Items.RESPAWN_ANCHOR, SengokuBlocks.DIORITE_LANTERN.asItem());
            }

            if (SengokuBlocks.TUFF_LANTERN != null) {
                CreativeTabAdds.after(entries, Items.RESPAWN_ANCHOR, SengokuBlocks.TUFF_LANTERN.asItem());
            }
        });
    }

    private static void addTatamiAfter(BuildCreativeModeTabContentsEvent entries, Item vanillaSlab, String woodName) {
        for (Entry<String, Block> entry : SengokuBlocks.TATAMI_BLOCKS.entrySet()) {
            if (entry.getKey().startsWith(woodName)) {
                CreativeTabAdds.after(entries, vanillaSlab, entry.getValue().asItem());
            }
        }

        for (Entry<String, Block> entry : SengokuBlocks.TATAMI_MATS.entrySet()) {
            if (entry.getKey().startsWith(woodName)) {
                CreativeTabAdds.after(entries, vanillaSlab, entry.getValue().asItem());
            }
        }
    }

    private static void addShojiAfter(BuildCreativeModeTabContentsEvent entries, Item vanillaDoor, String woodName) {
        if (SengokuBlocks.SHOJI_FRAMES.containsKey(woodName + "_covered_shoji_frame")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_FRAMES.get(woodName + "_covered_shoji_frame").asItem());
        }

        if (SengokuBlocks.SHOJI_FRAMES.containsKey(woodName + "_checkered_shoji_frame")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_FRAMES.get(woodName + "_checkered_shoji_frame").asItem());
        }

        if (SengokuBlocks.SHOJI_FRAMES.containsKey(woodName + "_paly_shoji_frame")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_FRAMES.get(woodName + "_paly_shoji_frame").asItem());
        }

        if (SengokuBlocks.SHOJI_FRAMES.containsKey(woodName + "_shoji_frame")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_FRAMES.get(woodName + "_shoji_frame").asItem());
        }

        if (SengokuBlocks.SHOJI_PANELS.containsKey(woodName + "_checkered_shoji_panel")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_PANELS.get(woodName + "_checkered_shoji_panel").asItem());
        }

        if (SengokuBlocks.SHOJI_PANELS.containsKey(woodName + "_paly_shoji_panel")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_PANELS.get(woodName + "_paly_shoji_panel").asItem());
        }

        if (SengokuBlocks.SHOJI_PANELS.containsKey(woodName + "_shoji_panel")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_PANELS.get(woodName + "_shoji_panel").asItem());
        }

        if (SengokuBlocks.SHOJI_DOORS.containsKey(woodName + "_checkered_triple_shoji_door")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_DOORS.get(woodName + "_checkered_triple_shoji_door").asItem());
        }

        if (SengokuBlocks.SHOJI_DOORS.containsKey(woodName + "_paly_triple_shoji_door")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_DOORS.get(woodName + "_paly_triple_shoji_door").asItem());
        }

        if (SengokuBlocks.SHOJI_DOORS.containsKey(woodName + "_triple_shoji_door")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_DOORS.get(woodName + "_triple_shoji_door").asItem());
        }

        if (SengokuBlocks.SHOJI_DOORS.containsKey(woodName + "_checkered_double_shoji_door")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_DOORS.get(woodName + "_checkered_double_shoji_door").asItem());
        }

        if (SengokuBlocks.SHOJI_DOORS.containsKey(woodName + "_paly_double_shoji_door")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_DOORS.get(woodName + "_paly_double_shoji_door").asItem());
        }

        if (SengokuBlocks.SHOJI_DOORS.containsKey(woodName + "_double_shoji_door")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_DOORS.get(woodName + "_double_shoji_door").asItem());
        }

        if (SengokuBlocks.SHOJI_DOORS.containsKey(woodName + "_checkered_shoji_door")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_DOORS.get(woodName + "_checkered_shoji_door").asItem());
        }

        if (SengokuBlocks.SHOJI_DOORS.containsKey(woodName + "_paly_shoji_door")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_DOORS.get(woodName + "_paly_shoji_door").asItem());
        }

        if (SengokuBlocks.SHOJI_DOORS.containsKey(woodName + "_shoji_door")) {
            CreativeTabAdds.after(entries, vanillaDoor, SengokuBlocks.SHOJI_DOORS.get(woodName + "_shoji_door").asItem());
        }
    }

    private static void addShirasuAfter(BuildCreativeModeTabContentsEvent entries, Item vanilleFence, String woodName) {
        for (Entry<String, Block> entry : SengokuBlocks.SHIRASU_YELLOWS.entrySet()) {
            if (entry.getKey().startsWith(woodName)) {
                CreativeTabAdds.after(entries, vanilleFence, entry.getValue().asItem());
            }
        }

        for (Entry<String, Block> entry : SengokuBlocks.SHIRASU_WALLS.entrySet()) {
            if (entry.getKey().startsWith(woodName)) {
                CreativeTabAdds.after(entries, vanilleFence, entry.getValue().asItem());
            }
        }
    }

    private static void addLacqueredAfter(BuildCreativeModeTabContentsEvent entries, Item vanillaPlanks, String woodName) {
        for (Entry<String, Block> entry : SengokuBlocks.LACQUERED_WOODS.entrySet()) {
            if (entry.getKey().contains(woodName)) {
                CreativeTabAdds.after(entries, vanillaPlanks, entry.getValue().asItem());
            }
        }

        for (Entry<String, Block> entry : SengokuBlocks.LACQUERED_LOGS.entrySet()) {
            if (entry.getKey().contains(woodName)) {
                CreativeTabAdds.after(entries, vanillaPlanks, entry.getValue().asItem());
            }
        }
    }

    private static void addShikkuiAfter(BuildCreativeModeTabContentsEvent entries, Item vanillaItem, String woodName) {
        Item anchor = null;

        for (Entry<String, Block> entry : SengokuBlocks.SHIRASU_YELLOWS.entrySet()) {
            if (entry.getKey().startsWith(woodName)) {
                anchor = entry.getValue().asItem();
                break;
            }
        }

        if (anchor == null) {
            for (Entry<String, Block> entry : SengokuBlocks.SHIRASU_WALLS.entrySet()) {
                if (entry.getKey().startsWith(woodName)) {
                    anchor = entry.getValue().asItem();
                    break;
                }
            }
        }

        if (anchor == null) {
            anchor = vanillaItem;
        }

        if ("dark_cedar".equals(woodName)) {
            CreativeTabAdds.after(entries, anchor, Items.QUARTZ_BLOCK);
        } else {
            String shikkuiKey = woodName + "_shikkui";
            if (SengokuBlocks.SHIKKUI_BLOCKS.containsKey(shikkuiKey)) {
                CreativeTabAdds.after(entries, anchor, SengokuBlocks.SHIKKUI_BLOCKS.get(shikkuiKey).asItem());
            }
        }
    }
}
