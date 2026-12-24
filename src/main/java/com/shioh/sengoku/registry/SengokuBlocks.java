package com.shioh.sengoku.registry;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.block.CoarseFarmlandBlock;
import com.shioh.sengoku.block.PaperLanternBlock;
import com.shioh.sengoku.block.ShideBlock;
import com.shioh.sengoku.block.ShojiDoorBlock;
import com.shioh.sengoku.block.ShojiDoubleDoorBlock;
import com.shioh.sengoku.block.ShojiFrameBlock;
import com.shioh.sengoku.block.ShojiFrameVariantBlock;
import com.shioh.sengoku.block.ShojiTrapdoorBlock;
import com.shioh.sengoku.block.ShojiTripleDoorBlock;
import com.shioh.sengoku.block.StoneLanternBlock;
import com.shioh.sengoku.block.TatamiBlock;
import com.shioh.sengoku.block.TatamiMatBlock;
import com.shioh.sengoku.block.VoidAirBlock;
import com.shioh.sengoku.registry.helper.Reggie;
import com.shioh.sengoku.registry.helper.Suppliers;
import com.shioh.sengoku.worldgen.GinkgoTreeGrower;
import com.shioh.sengoku.worldgen.MapleTreeGrower;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;

// NeoForge port: blocks are created lazily inside DeferredRegister suppliers (the BLOCK registry
// is frozen at mod-construction time, so `new Block(...)` must run during RegisterEvent). The
// public Block fields and maps keep their original types and are populated when the suppliers run.
public class SengokuBlocks {
    public static final Map<String, Block> SHOJI_DOORS = new HashMap<>();
    public static final Map<String, Block> SHOJI_PANELS = new HashMap<>();
    public static final Map<String, Block> SHOJI_FRAMES = new HashMap<>();
    public static final Map<String, Block> TATAMI_BLOCKS = new HashMap<>();
    public static final Map<String, Block> TATAMI_MATS = new HashMap<>();
    public static final Map<String, Block> SHIRASU_WALLS = new HashMap<>();
    public static final Map<String, Block> SHIRASU_YELLOWS = new HashMap<>();
    public static final Map<String, Block> SHIKKUI_BLOCKS = new HashMap<>();
    public static final Map<String, Block> LACQUERED_LOGS = new HashMap<>();
    public static final Map<String, Block> LACQUERED_WOODS = new HashMap<>();
    public static Block AUTUMNAL_BIRCH_LEAVES;
    public static Block AUTUMNAL_OAK_LEAVES;
    public static Block AUTUMNAL_BLACK_PINE_LEAVES;
    public static Block AUTUMNAL_DARK_CEDAR_LEAVES;
    public static Block AUTUMNAL_KEYAKI_LEAVES;
    public static Block AUTUMNAL_KISO_LEAVES;
    public static Block AUTUMNAL_MANGROVE_LEAVES;
    public static Block BLOODGOOD_LEAVES;
    public static Block WEEPING_WILLOW_LEAVES;
    public static Block WEEPING_BLOSSOM_LEAVES;
    public static Block GINKGO_LEAVES;
    public static Block MAPLE_LEAVES;
    public static Block WEEPING_WILLOW_VINES;
    public static Block MANGROVE_VINES;
    public static Block SAKURA_VINES;
    public static Block GINKGO_SAPLING;
    public static Block MAPLE_SAPLING;
    public static Block POTTED_GINKGO_SAPLING;
    public static Block POTTED_MAPLE_SAPLING;
    public static Block PALE_REEDS_BLOCK;
    public static Block DARK_REEDS_BLOCK;
    public static Block COARSE_FARMLAND;
    public static Block PAPER_LANTERN;
    public static Block SOUL_PAPER_LANTERN;
    public static Block STONE_LANTERN;
    public static Block SOUL_STONE_LANTERN;
    public static Block COBBLESTONE_LANTERN;
    public static Block MOSSY_COBBLESTONE_LANTERN;
    public static Block COBBLED_DEEPSLATE_LANTERN;
    public static Block ANDESITE_LANTERN;
    public static Block DIORITE_LANTERN;
    public static Block TUFF_LANTERN;
    public static Block STONE_BRICK_LANTERN;
    public static Block MOSSY_STONE_BRICK_LANTERN;
    public static Block LIMESTONE_COAL_ORE;
    public static Block LIMESTONE_IRON_ORE;
    public static Block LIMESTONE_COPPER_ORE;
    public static Block LIMESTONE_GOLD_ORE;
    public static Block LIMESTONE_DIAMOND_ORE;
    public static Block LIMESTONE_JADE_ORE;
    public static Block LIMESTONE_LAPIS_ORE;
    public static Block LIMESTONE_REDSTONE_ORE;
    public static Block SHIDE;
    public static Block STRAW_ORNAMENT;
    public static Block VOID_AIR;

    @SuppressWarnings("rawtypes")
    private static final Reggie BLOCK_REGISTRAR = SengokuNeoForge.REGISTRARS.get(Registries.BLOCK);

    public static void init() {
        registerShojiTrapdoorSet("oak", BlockSetType.OAK, Blocks.OAK_TRAPDOOR);
        registerShojiFrameSet("oak", BlockSetType.OAK, Blocks.GLASS_PANE);
        registerCoveredShojiFrameSet("oak", BlockSetType.OAK, Blocks.GLASS_PANE);
        registerShojiSet("oak", BlockSetType.OAK, Blocks.OAK_DOOR);
        registerShojiDoubleSet("oak", BlockSetType.OAK, Blocks.OAK_DOOR);
        registerShojiTripleSet("oak", BlockSetType.OAK, Blocks.OAK_DOOR);
        registerShojiTrapdoorSet("birch", BlockSetType.BIRCH, Blocks.BIRCH_TRAPDOOR);
        registerShojiFrameSet("birch", BlockSetType.BIRCH, Blocks.GLASS_PANE);
        registerCoveredShojiFrameSet("birch", BlockSetType.BIRCH, Blocks.GLASS_PANE);
        registerShojiSet("birch", BlockSetType.BIRCH, Blocks.BIRCH_DOOR);
        registerShojiDoubleSet("birch", BlockSetType.BIRCH, Blocks.BIRCH_DOOR);
        registerShojiTripleSet("birch", BlockSetType.BIRCH, Blocks.BIRCH_DOOR);
        registerShojiTrapdoorSet("black_pine", BlockSetType.SPRUCE, Blocks.SPRUCE_TRAPDOOR);
        registerShojiFrameSet("black_pine", BlockSetType.SPRUCE, Blocks.GLASS_PANE);
        registerCoveredShojiFrameSet("black_pine", BlockSetType.SPRUCE, Blocks.GLASS_PANE);
        registerShojiSet("black_pine", BlockSetType.SPRUCE, Blocks.SPRUCE_DOOR);
        registerShojiDoubleSet("black_pine", BlockSetType.SPRUCE, Blocks.SPRUCE_DOOR);
        registerShojiTripleSet("black_pine", BlockSetType.SPRUCE, Blocks.SPRUCE_DOOR);
        registerShojiTrapdoorSet("dark_cedar", BlockSetType.DARK_OAK, Blocks.DARK_OAK_TRAPDOOR);
        registerShojiFrameSet("dark_cedar", BlockSetType.DARK_OAK, Blocks.GLASS_PANE);
        registerCoveredShojiFrameSet("dark_cedar", BlockSetType.DARK_OAK, Blocks.GLASS_PANE);
        registerShojiSet("dark_cedar", BlockSetType.DARK_OAK, Blocks.DARK_OAK_DOOR);
        registerShojiDoubleSet("dark_cedar", BlockSetType.DARK_OAK, Blocks.DARK_OAK_DOOR);
        registerShojiTripleSet("dark_cedar", BlockSetType.DARK_OAK, Blocks.DARK_OAK_DOOR);
        registerShojiTrapdoorSet("keyaki", BlockSetType.ACACIA, Blocks.ACACIA_TRAPDOOR);
        registerShojiFrameSet("keyaki", BlockSetType.ACACIA, Blocks.GLASS_PANE);
        registerCoveredShojiFrameSet("keyaki", BlockSetType.ACACIA, Blocks.GLASS_PANE);
        registerShojiSet("keyaki", BlockSetType.ACACIA, Blocks.ACACIA_DOOR);
        registerShojiDoubleSet("keyaki", BlockSetType.ACACIA, Blocks.ACACIA_DOOR);
        registerShojiTripleSet("keyaki", BlockSetType.ACACIA, Blocks.ACACIA_DOOR);
        registerShojiTrapdoorSet("kiso", BlockSetType.JUNGLE, Blocks.JUNGLE_TRAPDOOR);
        registerShojiFrameSet("kiso", BlockSetType.JUNGLE, Blocks.GLASS_PANE);
        registerCoveredShojiFrameSet("kiso", BlockSetType.JUNGLE, Blocks.GLASS_PANE);
        registerShojiSet("kiso", BlockSetType.JUNGLE, Blocks.JUNGLE_DOOR);
        registerShojiDoubleSet("kiso", BlockSetType.JUNGLE, Blocks.JUNGLE_DOOR);
        registerShojiTripleSet("kiso", BlockSetType.JUNGLE, Blocks.JUNGLE_DOOR);
        registerShojiTrapdoorSet("mangrove", BlockSetType.MANGROVE, Blocks.MANGROVE_TRAPDOOR);
        registerShojiFrameSet("mangrove", BlockSetType.MANGROVE, Blocks.GLASS_PANE);
        registerCoveredShojiFrameSet("mangrove", BlockSetType.MANGROVE, Blocks.GLASS_PANE);
        registerShojiSet("mangrove", BlockSetType.MANGROVE, Blocks.MANGROVE_DOOR);
        registerShojiDoubleSet("mangrove", BlockSetType.MANGROVE, Blocks.MANGROVE_DOOR);
        registerShojiTripleSet("mangrove", BlockSetType.MANGROVE, Blocks.MANGROVE_DOOR);
        registerShojiTrapdoorSet("bamboo", BlockSetType.BAMBOO, Blocks.BAMBOO_TRAPDOOR);
        registerShojiFrameSet("bamboo", BlockSetType.BAMBOO, Blocks.GLASS_PANE);
        registerCoveredShojiFrameSet("bamboo", BlockSetType.BAMBOO, Blocks.GLASS_PANE);
        registerShojiSet("bamboo", BlockSetType.BAMBOO, Blocks.BAMBOO_DOOR);
        registerShojiDoubleSet("bamboo", BlockSetType.BAMBOO, Blocks.BAMBOO_DOOR);
        registerShojiTripleSet("bamboo", BlockSetType.BAMBOO, Blocks.BAMBOO_DOOR);
        registerShojiTrapdoorSet("sakura", BlockSetType.CHERRY, Blocks.CHERRY_TRAPDOOR);
        registerShojiFrameSet("sakura", BlockSetType.CHERRY, Blocks.GLASS_PANE);
        registerCoveredShojiFrameSet("sakura", BlockSetType.CHERRY, Blocks.GLASS_PANE);
        registerShojiSet("sakura", BlockSetType.CHERRY, Blocks.CHERRY_DOOR);
        registerShojiDoubleSet("sakura", BlockSetType.CHERRY, Blocks.CHERRY_DOOR);
        registerShojiTripleSet("sakura", BlockSetType.CHERRY, Blocks.CHERRY_DOOR);
        registerShojiTrapdoorSet("bloodgood", BlockSetType.CRIMSON, Blocks.CRIMSON_TRAPDOOR);
        registerShojiFrameSet("bloodgood", BlockSetType.CRIMSON, Blocks.GLASS_PANE);
        registerCoveredShojiFrameSet("bloodgood", BlockSetType.CRIMSON, Blocks.GLASS_PANE);
        registerShojiSet("bloodgood", BlockSetType.CRIMSON, Blocks.CRIMSON_DOOR);
        registerShojiDoubleSet("bloodgood", BlockSetType.CRIMSON, Blocks.CRIMSON_DOOR);
        registerShojiTripleSet("bloodgood", BlockSetType.CRIMSON, Blocks.CRIMSON_DOOR);
        registerShojiTrapdoorSet("weeping_willow", BlockSetType.WARPED, Blocks.WARPED_TRAPDOOR);
        registerShojiFrameSet("weeping_willow", BlockSetType.WARPED, Blocks.GLASS_PANE);
        registerCoveredShojiFrameSet("weeping_willow", BlockSetType.WARPED, Blocks.GLASS_PANE);
        registerShojiSet("weeping_willow", BlockSetType.WARPED, Blocks.WARPED_DOOR);
        registerShojiDoubleSet("weeping_willow", BlockSetType.WARPED, Blocks.WARPED_DOOR);
        registerShojiTripleSet("weeping_willow", BlockSetType.WARPED, Blocks.WARPED_DOOR);
        registerLacqueredSet("oak", Blocks.OAK_LOG, Blocks.OAK_WOOD);
        registerLacqueredSet("birch", Blocks.BIRCH_LOG, Blocks.BIRCH_WOOD);
        registerLacqueredSet("black_pine", Blocks.SPRUCE_LOG, Blocks.SPRUCE_WOOD);
        registerLacqueredSet("dark_cedar", Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_WOOD);
        registerLacqueredSet("keyaki", Blocks.ACACIA_LOG, Blocks.ACACIA_WOOD);
        registerLacqueredSet("kiso", Blocks.JUNGLE_LOG, Blocks.JUNGLE_WOOD);
        registerLacqueredSet("mangrove", Blocks.MANGROVE_LOG, Blocks.MANGROVE_WOOD);
        registerLacqueredSet("bamboo", Blocks.BAMBOO_BLOCK, Blocks.BAMBOO_BLOCK);
        registerLacqueredSet("sakura", Blocks.CHERRY_LOG, Blocks.CHERRY_WOOD);
        registerLacqueredSet("bloodgood", Blocks.CRIMSON_STEM, Blocks.CRIMSON_HYPHAE);
        registerLacqueredSet("weeping_willow", Blocks.WARPED_STEM, Blocks.WARPED_HYPHAE);
        registerShirasuSet("oak");
        registerShirasuSet("birch");
        registerShirasuSet("black_pine");
        registerShirasuSet("dark_cedar");
        registerShirasuSet("keyaki");
        registerShirasuSet("kiso");
        registerShirasuSet("mangrove");
        registerShirasuSet("bamboo");
        registerShirasuSet("sakura");
        registerShirasuSet("bloodgood");
        registerShirasuSet("weeping_willow");
        registerShirasuYellowSet("oak");
        registerShirasuYellowSet("black_pine");
        registerShirasuYellowSet("dark_cedar");
        registerShirasuYellowSet("kiso");
        registerShirasuYellowSet("bamboo");
        registerShirasuYellowSet("mangrove");
        registerShikkuiSet("oak");
        registerShikkuiSet("birch");
        registerShikkuiSet("black_pine");
        registerShikkuiSet("keyaki");
        registerShikkuiSet("kiso");
        registerShikkuiSet("mangrove");
        registerShikkuiSet("bamboo");
        registerShikkuiSet("sakura");
        registerShikkuiSet("bloodgood");
        registerShikkuiSet("weeping_willow");
        registerTatamiSet("oak");
        registerTatamiSet("birch");
        registerTatamiSet("black_pine");
        registerTatamiSet("dark_cedar");
        registerTatamiSet("keyaki");
        registerTatamiSet("kiso");
        registerTatamiSet("mangrove");
        registerTatamiSet("bamboo");
        registerTatamiSet("sakura");
        registerTatamiSet("bloodgood");
        registerTatamiSet("weeping_willow");
        registerTatamiMatSet("oak");
        registerTatamiMatSet("birch");
        registerTatamiMatSet("black_pine");
        registerTatamiMatSet("dark_cedar");
        registerTatamiMatSet("keyaki");
        registerTatamiMatSet("kiso");
        registerTatamiMatSet("mangrove");
        registerTatamiMatSet("bamboo");
        registerTatamiMatSet("sakura");
        registerTatamiMatSet("bloodgood");
        registerTatamiMatSet("weeping_willow");
        register("bloodgood_leaves", () -> (BLOODGOOD_LEAVES = new LeavesBlock(Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.CRIMSON_NYLIUM))));
        register("weeping_willow_leaves", () -> (WEEPING_WILLOW_LEAVES = new LeavesBlock(Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.WARPED_WART_BLOCK))));
        register("weeping_blossom_leaves", () -> (WEEPING_BLOSSOM_LEAVES = new LeavesBlock(Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.WARPED_WART_BLOCK))));
        register("autumnal_oak_leaves", () -> (AUTUMNAL_OAK_LEAVES = new LeavesBlock(Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.TERRACOTTA_ORANGE))));
        register("autumnal_black_pine_leaves", () -> (AUTUMNAL_BLACK_PINE_LEAVES = new LeavesBlock(Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY))));
        register("autumnal_dark_cedar_leaves", () -> (AUTUMNAL_DARK_CEDAR_LEAVES = new LeavesBlock(Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.COLOR_ORANGE))));
        register("autumnal_keyaki_leaves", () -> (AUTUMNAL_KEYAKI_LEAVES = new LeavesBlock(Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.TERRACOTTA_ORANGE))));
        register("autumnal_kiso_leaves", () -> (AUTUMNAL_KISO_LEAVES = new LeavesBlock(Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.TERRACOTTA_RED))));
        register("autumnal_mangrove_leaves", () -> (AUTUMNAL_MANGROVE_LEAVES = new LeavesBlock(Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.TERRACOTTA_ORANGE))));
        register("ginkgo_leaves", () -> (GINKGO_LEAVES = new LeavesBlock(Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.GOLD))));
        register("autumnal_birch_leaves", () -> (AUTUMNAL_BIRCH_LEAVES = new LeavesBlock(Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.TERRACOTTA_YELLOW))));
        register("maple_leaves", () -> (MAPLE_LEAVES = new LeavesBlock(Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.COLOR_RED))));
        register("weeping_willow_vines", () -> (WEEPING_WILLOW_VINES = new VineBlock(Properties.ofFullCopy(Blocks.VINE))));
        register("mangrove_vines", () -> (MANGROVE_VINES = new VineBlock(Properties.ofFullCopy(Blocks.VINE))));
        register("sakura_vines", () -> (SAKURA_VINES = new VineBlock(Properties.ofFullCopy(Blocks.VINE))));
        register("ginkgo_sapling", () -> (GINKGO_SAPLING = new SaplingBlock(GinkgoTreeGrower.GINKGO, Properties.ofFullCopy(Blocks.OAK_SAPLING))));
        register("maple_sapling", () -> (MAPLE_SAPLING = new SaplingBlock(MapleTreeGrower.MAPLE, Properties.ofFullCopy(Blocks.OAK_SAPLING))));
        registerBlockOnly("potted_ginkgo_sapling", () -> (POTTED_GINKGO_SAPLING = new FlowerPotBlock(GINKGO_SAPLING, Properties.ofFullCopy(Blocks.FLOWER_POT))));
        registerBlockOnly("potted_maple_sapling", () -> (POTTED_MAPLE_SAPLING = new FlowerPotBlock(MAPLE_SAPLING, Properties.ofFullCopy(Blocks.FLOWER_POT))));
        register("pale_reeds_block", () -> (PALE_REEDS_BLOCK = new Block(Properties.ofFullCopy(Blocks.HAY_BLOCK).mapColor(MapColor.STONE))));
        register("dark_reeds_block", () -> (DARK_REEDS_BLOCK = new Block(Properties.ofFullCopy(Blocks.HAY_BLOCK).mapColor(MapColor.PODZOL))));
        register("coarse_farmland", () -> (COARSE_FARMLAND = new CoarseFarmlandBlock(Properties.ofFullCopy(Blocks.COARSE_DIRT))));
        SoundEvent paintPlace = SoundEvents.PAINTING_PLACE;
        SoundEvent paintBreak = SoundEvents.PAINTING_BREAK;
        SoundType paperSound = new SoundType(1.0F, 1.0F, paintBreak, SoundEvents.WOOL_STEP, paintPlace, SoundEvents.WOOL_HIT, SoundEvents.WOOL_FALL);
        register("paper_lantern", () -> (PAPER_LANTERN = new PaperLanternBlock(Properties.ofFullCopy(Blocks.LANTERN).strength(0.2F).sound(paperSound))));
        register("soul_paper_lantern", () -> (SOUL_PAPER_LANTERN = new PaperLanternBlock(Properties.ofFullCopy(Blocks.SOUL_LANTERN).strength(0.2F).sound(paperSound))));
        register("stone_lantern", () -> (STONE_LANTERN = new StoneLanternBlock(Properties.ofFullCopy(Blocks.STONE).strength(1.5F, 6.0F).requiresCorrectToolForDrops().noOcclusion().lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0).sound(SoundType.STONE))));
        register("soul_stone_lantern", () -> (SOUL_STONE_LANTERN = new StoneLanternBlock(Properties.ofFullCopy(Blocks.STONE).strength(1.5F, 6.0F).requiresCorrectToolForDrops().noOcclusion().lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 10 : 0).sound(SoundType.STONE))));
        register("cobblestone_lantern", () -> (COBBLESTONE_LANTERN = new StoneLanternBlock(Properties.ofFullCopy(Blocks.COBBLESTONE).strength(1.5F, 6.0F).requiresCorrectToolForDrops().noOcclusion().lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0).sound(SoundType.STONE))));
        register("mossy_cobblestone_lantern", () -> (MOSSY_COBBLESTONE_LANTERN = new StoneLanternBlock(Properties.ofFullCopy(Blocks.MOSSY_COBBLESTONE).strength(1.5F, 6.0F).requiresCorrectToolForDrops().noOcclusion().lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0).sound(SoundType.STONE))));
        register("limestone_coal_ore", () -> (LIMESTONE_COAL_ORE = new DropExperienceBlock(UniformInt.of(0, 2), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).requiresCorrectToolForDrops())));
        register("limestone_iron_ore", () -> (LIMESTONE_IRON_ORE = new DropExperienceBlock(UniformInt.of(0, 0), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).requiresCorrectToolForDrops())));
        register("limestone_copper_ore", () -> (LIMESTONE_COPPER_ORE = new DropExperienceBlock(UniformInt.of(0, 2), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).requiresCorrectToolForDrops())));
        register("limestone_gold_ore", () -> (LIMESTONE_GOLD_ORE = new DropExperienceBlock(UniformInt.of(0, 0), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).requiresCorrectToolForDrops())));
        register("limestone_diamond_ore", () -> (LIMESTONE_DIAMOND_ORE = new DropExperienceBlock(UniformInt.of(3, 7), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).requiresCorrectToolForDrops())));
        register("limestone_jade_ore", () -> (LIMESTONE_JADE_ORE = new DropExperienceBlock(UniformInt.of(3, 7), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).requiresCorrectToolForDrops())));
        register("limestone_lapis_ore", () -> (LIMESTONE_LAPIS_ORE = new DropExperienceBlock(UniformInt.of(2, 5), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).requiresCorrectToolForDrops())));
        register("limestone_redstone_ore", () -> (LIMESTONE_REDSTONE_ORE = new DropExperienceBlock(UniformInt.of(1, 5), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).requiresCorrectToolForDrops())));
        register("cobbled_deepslate_lantern", () -> (COBBLED_DEEPSLATE_LANTERN = new StoneLanternBlock(Properties.ofFullCopy(Blocks.COBBLED_DEEPSLATE).strength(3.0F, 6.0F).requiresCorrectToolForDrops().noOcclusion().lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0).sound(SoundType.DEEPSLATE))));
        register("stone_brick_lantern", () -> (STONE_BRICK_LANTERN = new StoneLanternBlock(Properties.ofFullCopy(Blocks.STONE_BRICKS).strength(2.0F, 6.0F).requiresCorrectToolForDrops().noOcclusion().lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0).sound(SoundType.STONE))));
        register("mossy_stone_brick_lantern", () -> (MOSSY_STONE_BRICK_LANTERN = new StoneLanternBlock(Properties.ofFullCopy(Blocks.MOSSY_STONE_BRICKS).strength(2.0F, 6.0F).requiresCorrectToolForDrops().noOcclusion().lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0).sound(SoundType.STONE))));
        register("andesite_lantern", () -> (ANDESITE_LANTERN = new StoneLanternBlock(Properties.ofFullCopy(Blocks.ANDESITE).strength(1.5F, 6.0F).requiresCorrectToolForDrops().noOcclusion().lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0).sound(SoundType.STONE))));
        register("diorite_lantern", () -> (DIORITE_LANTERN = new StoneLanternBlock(Properties.ofFullCopy(Blocks.DIORITE).strength(1.5F, 6.0F).requiresCorrectToolForDrops().noOcclusion().lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0).sound(SoundType.STONE))));
        register("tuff_lantern", () -> (TUFF_LANTERN = new StoneLanternBlock(Properties.ofFullCopy(Blocks.TUFF).strength(1.5F, 6.0F).requiresCorrectToolForDrops().noOcclusion().lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0).sound(SoundType.STONE))));
        registerBlockOnly("shide", () -> (SHIDE = new ShideBlock(Properties.ofFullCopy(Blocks.WHITE_BANNER).strength(0.1F).noCollission().sound(paperSound))));
        registerBlockOnly("straw_ornament", () -> (STRAW_ORNAMENT = new ShideBlock(Properties.ofFullCopy(Blocks.HAY_BLOCK).strength(0.1F).noCollission().sound(paperSound))));
        registerBlockOnly("void_air", () -> (VOID_AIR = new VoidAirBlock(Properties.of().noCollission().noLootTable().air())));
        Constants.LOG.info("SengokuBlocks registration queued (blocks are created during RegisterEvent).");
    }

    private static void registerShojiDoubleSet(String woodName, BlockSetType setType, Block baseDoor) {
        registerShojiDoor(woodName + "_double_shoji_door", setType, baseDoor);
        registerShojiDoor(woodName + "_checkered_double_shoji_door", setType, baseDoor);
        registerShojiDoor(woodName + "_paly_double_shoji_door", setType, baseDoor);
    }

    private static void registerShojiDoor(String name, BlockSetType setType, Block baseDoor) {
        register(name, () -> {
            Block block = new ShojiDoubleDoorBlock(setType, Properties.ofFullCopy(baseDoor));
            SHOJI_DOORS.put(name, block);
            return block;
        });
    }

    private static void registerShojiTripleSet(String woodName, BlockSetType setType, Block baseDoor) {
        registerShojiTriple(woodName + "_triple_shoji_door", setType, baseDoor);
        registerShojiTriple(woodName + "_checkered_triple_shoji_door", setType, baseDoor);
        registerShojiTriple(woodName + "_paly_triple_shoji_door", setType, baseDoor);
    }

    private static void registerShojiTriple(String name, BlockSetType setType, Block baseDoor) {
        register(name, () -> {
            Block block = new ShojiTripleDoorBlock(setType, Properties.ofFullCopy(baseDoor));
            SHOJI_DOORS.put(name, block);
            return block;
        });
    }

    private static void registerShojiSet(String woodName, BlockSetType setType, Block baseDoor) {
        registerShoji(woodName + "_shoji_door", setType, baseDoor);
        registerShoji(woodName + "_checkered_shoji_door", setType, baseDoor);
        registerShoji(woodName + "_paly_shoji_door", setType, baseDoor);
    }

    private static void registerShoji(String name, BlockSetType setType, Block baseDoor) {
        register(name, () -> {
            Block block = new ShojiDoorBlock(setType, Properties.ofFullCopy(baseDoor));
            SHOJI_DOORS.put(name, block);
            return block;
        });
    }

    private static void registerShojiTrapdoorSet(String woodName, BlockSetType setType, Block baseTrapdoor) {
        registerShojiTrapdoor(woodName + "_shoji_panel", setType, baseTrapdoor);
        registerShojiTrapdoor(woodName + "_checkered_shoji_panel", setType, baseTrapdoor);
        registerShojiTrapdoor(woodName + "_paly_shoji_panel", setType, baseTrapdoor);
    }

    private static void registerShojiTrapdoor(String name, BlockSetType setType, Block baseTrapdoor) {
        register(name, () -> {
            Block block = new ShojiTrapdoorBlock(setType, Properties.ofFullCopy(baseTrapdoor).noOcclusion());
            SHOJI_PANELS.put(name, block);
            return block;
        });
    }

    private static void registerShojiFrameSet(String woodName, BlockSetType setType, Block basePane) {
        registerShojiFrame(woodName + "_shoji_frame", setType, basePane);
        registerShojiFrame(woodName + "_checkered_shoji_frame", setType, basePane);
        registerShojiFrame(woodName + "_paly_shoji_frame", setType, basePane);
    }

    private static void registerShojiFrame(String name, BlockSetType setType, Block basePane) {
        register(name, () -> {
            Block block = new ShojiFrameVariantBlock(Properties.ofFullCopy(basePane).noOcclusion(), shouldPlaceAsMaxDamaged(name));
            SHOJI_FRAMES.put(name, block);
            return block;
        });
    }

    private static boolean shouldPlaceAsMaxDamaged(String frameName) {
        return switch (frameName) {
            case "bamboo_shoji_frame", "bamboo_checkered_shoji_frame", "bamboo_paly_shoji_frame", "mangrove_checkered_shoji_frame", "mangrove_paly_shoji_frame", "dark_cedar_paly_shoji_frame", "kiso_paly_shoji_frame", "oak_paly_shoji_frame", "weeping_willow_shoji_frame", "weeping_willow_paly_shoji_frame", "black_pine_checkered_shoji_frame", "bloodgood_checkered_shoji_frame", "keyaki_checkered_shoji_frame" -> true;
            default -> false;
        };
    }

    private static void registerCoveredShojiFrameSet(String woodName, BlockSetType setType, Block basePane) {
        registerCoveredShojiFrame(woodName + "_covered_shoji_frame", setType, basePane);
    }

    private static void registerCoveredShojiFrame(String name, BlockSetType setType, Block basePane) {
        register(name, () -> {
            Block block = new ShojiFrameBlock(Properties.ofFullCopy(basePane).noOcclusion().strength(0.2F));
            SHOJI_FRAMES.put(name, block);
            return block;
        });
    }

    private static void registerTatamiSet(String woodName) {
        String name = woodName + "_tatami_block";
        register(name, () -> {
            Block block = new TatamiBlock(Properties.ofFullCopy(Blocks.OAK_PLANKS));
            TATAMI_BLOCKS.put(name, block);
            return block;
        });
    }

    private static void registerTatamiMatSet(String woodName) {
        String name = woodName + "_tatami_mat";
        register(name, () -> {
            Block block = new TatamiMatBlock(Properties.ofFullCopy(Blocks.OAK_SLAB));
            TATAMI_MATS.put(name, block);
            return block;
        });
    }

    private static void registerShirasuSet(String woodName) {
        String name = woodName + "_white_shirasu_kabe";
        register(name, () -> {
            Block block = new Block(Properties.ofFullCopy(Blocks.TERRACOTTA));
            SHIRASU_WALLS.put(name, block);
            return block;
        });
    }

    private static void registerShirasuYellowSet(String woodName) {
        String name = woodName + "_yellow_shirasu_kabe";
        register(name, () -> {
            Block block = new Block(Properties.ofFullCopy(Blocks.YELLOW_TERRACOTTA));
            SHIRASU_YELLOWS.put(name, block);
            return block;
        });
    }

    private static void registerShikkuiSet(String woodName) {
        String name = woodName + "_shikkui";
        register(name, () -> {
            Block block = new Block(Properties.ofFullCopy(Blocks.QUARTZ_BLOCK));
            SHIKKUI_BLOCKS.put(name, block);
            return block;
        });
    }

    private static void registerLacqueredSet(String woodName, Block baseLog, Block baseWood) {
        String logName = "lacquered_" + woodName + "_log";
        register(logName, () -> {
            Block lacqueredLog = new RotatedPillarBlock(Properties.ofFullCopy(baseLog));
            LACQUERED_LOGS.put(logName, lacqueredLog);
            return lacqueredLog;
        });
        String woodNameFull = "lacquered_" + woodName + "_wood";
        register(woodNameFull, () -> {
            Block lacqueredWood = new RotatedPillarBlock(Properties.ofFullCopy(baseWood));
            LACQUERED_WOODS.put(woodNameFull, lacqueredWood);
            return lacqueredWood;
        });
    }

    // Registers a block and its BlockItem. The block is created lazily (during RegisterEvent) and
    // memoized so the block and its BlockItem share one instance. Maps/fields populate in the supplier.
    @SuppressWarnings("unchecked")
    private static void register(String name, Supplier<Block> blockSupplier) {
        Supplier<Block> memo = Suppliers.memoize(blockSupplier);
        BLOCK_REGISTRAR.register(name, memo);
        SengokuNeoForge.ITEM_REGISTRAR.register(name, () -> new BlockItem(memo.get(), new Item.Properties()));
    }

    @SuppressWarnings("unchecked")
    private static void registerBlockOnly(String name, Supplier<Block> blockSupplier) {
        BLOCK_REGISTRAR.register(name, Suppliers.memoize(blockSupplier));
    }
}
