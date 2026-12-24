package com.shioh.sengoku.init;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.block.Basket;
import com.shioh.sengoku.block.BoilingPot;
import com.shioh.sengoku.block.FishingNet;
import com.shioh.sengoku.block.RamieCropBlock;
import com.shioh.sengoku.block.RiceCropBlock;
import com.shioh.sengoku.block.SakeBarrel;
import com.shioh.sengoku.block.SakeBreweryBlock;
import com.shioh.sengoku.block.Tansu;
import com.shioh.sengoku.block.TeaCropBlock;
import com.shioh.sengoku.block.entity.BoilingPotEntity;
import com.shioh.sengoku.block.entity.SakeBarrelEntity;
import com.shioh.sengoku.block.entity.SakeBreweryEntity;
import com.shioh.sengoku.block.entity.TansuEntity;
import com.shioh.sengoku.registry.CreativeTabHelper;
import com.shioh.sengoku.registry.helper.Reggie;
import com.shioh.sengoku.registry.helper.Suppliers;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

// NeoForge port: the BLOCK / ITEM / BLOCK_ENTITY_TYPE registries are frozen at mod-construction time,
// so every block, BlockItem, BlockEntityType and crop item is created lazily inside DeferredRegister
// suppliers (run during RegisterEvent). The public fields keep their original types and are populated
// when the suppliers run; `tansus` is filled by the tansu block suppliers. Registration order:
// BLOCK -> ITEM -> BLOCK_ENTITY_TYPE (vanilla order), so block fields exist before items and tansus
// exists before the tansu_cabinet BlockEntityType is built.
public class TansuBlockReg {
    public static FishingNet FISHING_NET;
    public static Basket BASKET;
    public static BoilingPot BOILING_POT;
    public static Tansu OAK_TANSU;
    public static Tansu SPRUCE_TANSU;
    public static Tansu BIRCH_TANSU;
    public static Tansu JUNGLE_TANSU;
    public static Tansu ACACIA_TANSU;
    public static Tansu DARK_OAK_TANSU;
    public static Tansu MANGROVE_TANSU;
    public static Tansu CHERRY_TANSU;
    public static Tansu BAMBOO_TANSU;
    public static Tansu CRIMSON_TANSU;
    public static Tansu WARPED_TANSU;
    public static SakeBarrel SAKE_BARREL;
    public static SakeBreweryBlock SAKE_BREWERY;
    public static RiceCropBlock RICE_CROP;
    public static RamieCropBlock RAMIE_CROP;
    public static TeaCropBlock TEA_CROP;
    public static BlockEntityType<TansuEntity> MORE_TANSU_BLOCK_ENTITY;
    public static BlockEntityType<SakeBarrelEntity> SAKE_BARREL_BLOCK_ENTITY;
    public static BlockEntityType<SakeBreweryEntity> SAKE_BREWERY_BLOCK_ENTITY;
    public static BlockEntityType<BoilingPotEntity> BOILING_POT_BLOCK_ENTITY;
    public static final List<Block> tansus = new ArrayList<>();

    @SuppressWarnings("rawtypes")
    private static final Reggie BLOCK_REGISTRAR = SengokuNeoForge.REGISTRARS.get(Registries.BLOCK);
    @SuppressWarnings("rawtypes")
    private static final Reggie BLOCK_ENTITY_REGISTRAR = SengokuNeoForge.REGISTRARS.get(Registries.BLOCK_ENTITY_TYPE);

    @SuppressWarnings("unchecked")
    public static void registerBlocks() {
        registerTansuBlocks();
        BLOCK_ENTITY_REGISTRAR.register("tansu_cabinet", () -> {
            MORE_TANSU_BLOCK_ENTITY = BlockEntityType.Builder.of(TansuEntity::new, tansus.toArray(Block[]::new)).build(null);
            return MORE_TANSU_BLOCK_ENTITY;
        });

        BLOCK_REGISTRAR.register("sake_barrel", Suppliers.memoize(() -> SAKE_BARREL = new SakeBarrel(MapColor.STONE, SoundType.WOOD)));
        BLOCK_ENTITY_REGISTRAR.register("sake_barrel", () -> {
            SAKE_BARREL_BLOCK_ENTITY = BlockEntityType.Builder.of(SakeBarrelEntity::new, new Block[]{SAKE_BARREL}).build(null);
            return SAKE_BARREL_BLOCK_ENTITY;
        });

        BLOCK_REGISTRAR.register("sake_brewery", Suppliers.memoize(() -> {
            SAKE_BREWERY = new SakeBreweryBlock(
                Properties.of().mapColor(MapColor.STONE).strength(2.0F).sound(SoundType.WOOD).lightLevel(state -> state.getValue(SakeBreweryBlock.LIT) ? 13 : 0)
            );
            return SAKE_BREWERY;
        }));
        BLOCK_ENTITY_REGISTRAR.register("sake_brewery", () -> {
            SAKE_BREWERY_BLOCK_ENTITY = BlockEntityType.Builder.of(SakeBreweryEntity::new, new Block[]{SAKE_BREWERY}).build(null);
            return SAKE_BREWERY_BLOCK_ENTITY;
        });
        Supplier<? extends Item> sakeBreweryItem = SengokuNeoForge.ITEM_REGISTRAR.register(
            "sake_brewery", () -> new TansuBlockReg.SakeBreweryBlockItem(SAKE_BREWERY, new Item.Properties())
        );
        CreativeTabHelper.register(CreativeModeTabs.FUNCTIONAL_BLOCKS, event ->
            CreativeTabAdds.after(event, Items.BREWING_STAND, sakeBreweryItem.get()));

        BLOCK_REGISTRAR.register("fishing_net", Suppliers.memoize(() -> FISHING_NET = new FishingNet(Properties.of().strength(0.5F).noOcclusion().sound(SoundType.WOOD))));
        BLOCK_REGISTRAR.register("basket", Suppliers.memoize(() -> BASKET = new Basket(Properties.of().strength(0.5F).noOcclusion().sound(SoundType.WOOD))));
        BLOCK_REGISTRAR.register("boiling_pot", Suppliers.memoize(() -> BOILING_POT = new BoilingPot()));
        BLOCK_ENTITY_REGISTRAR.register("boiling_pot", () -> {
            BOILING_POT_BLOCK_ENTITY = BlockEntityType.Builder.of(BoilingPotEntity::new, new Block[]{BOILING_POT}).build(null);
            return BOILING_POT_BLOCK_ENTITY;
        });

        BLOCK_REGISTRAR.register("rice_crop", Suppliers.memoize(() -> RICE_CROP = new RiceCropBlock(
            Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.CROP)
        )));
        SengokuNeoForge.ITEM_REGISTRAR.register("rice_crop", () -> new TansuBlockReg.CropBlockItem(RICE_CROP, () -> TansuItemReg.RICE_I, new Item.Properties()));
        BLOCK_REGISTRAR.register("ramie_crop", Suppliers.memoize(() -> RAMIE_CROP = new RamieCropBlock(
            Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.CROP)
        )));
        SengokuNeoForge.ITEM_REGISTRAR.register("ramie_crop", () -> new TansuBlockReg.CropBlockItem(RAMIE_CROP, () -> TansuItemReg.RAMIE_I, new Item.Properties()));
        BLOCK_REGISTRAR.register("tea_crop", Suppliers.memoize(() -> TEA_CROP = new TeaCropBlock(
            Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.CROP)
        )));
        SengokuNeoForge.ITEM_REGISTRAR.register("tea_crop", () -> new TansuBlockReg.CropBlockItem(TEA_CROP, () -> TansuItemReg.TEA_LEAF, new Item.Properties()));
    }

    private static void registerTansuBlocks() {
        registerTansu("oak", () -> OAK_TANSU = new Tansu(MapColor.WOOD, "oak"));
        registerTansu("black_pine", () -> SPRUCE_TANSU = new Tansu(MapColor.COLOR_GRAY, "black_pine"));
        registerTansu("birch", () -> BIRCH_TANSU = new Tansu(MapColor.SAND, "birch"));
        registerTansu("kiso", () -> JUNGLE_TANSU = new Tansu(MapColor.DIRT, "kiso"));
        registerTansu("keyaki", () -> ACACIA_TANSU = new Tansu(MapColor.COLOR_ORANGE, "keyaki"));
        registerTansu("dark_cedar", () -> DARK_OAK_TANSU = new Tansu(MapColor.COLOR_BROWN, "dark_cedar"));
        registerTansu("mangrove", () -> MANGROVE_TANSU = new Tansu(MapColor.COLOR_RED, "mangrove"));
        registerTansu("sakura", () -> CHERRY_TANSU = new Tansu(MapColor.TERRACOTTA_WHITE, SoundType.CHERRY_WOOD, "sakura"));
        registerTansu("bamboo", () -> BAMBOO_TANSU = new Tansu(MapColor.COLOR_YELLOW, SoundType.BAMBOO_WOOD, "bamboo"));
        registerTansu("bloodgood", () -> CRIMSON_TANSU = new Tansu(MapColor.CRIMSON_STEM, SoundType.NETHER_WOOD, "bloodgood"));
        registerTansu("weeping_willow", () -> WARPED_TANSU = new Tansu(MapColor.WARPED_STEM, SoundType.NETHER_WOOD, "weeping_willow"));
    }

    // Original registered each Tansu as "<tansuWoodType>_tansu_cabinet" and collected it in `tansus`
    // for the shared tansu_cabinet BlockEntityType.
    private static void registerTansu(String woodType, Supplier<Tansu> factory) {
        Supplier<Tansu> memo = Suppliers.memoize(() -> {
            Tansu tansu = factory.get();
            tansus.add(tansu);
            return tansu;
        });
        BLOCK_REGISTRAR.register(woodType + "_tansu_cabinet", memo);
    }

    public static class CropBlockItem extends BlockItem {
        private final Supplier<Item> cropItem;

        public CropBlockItem(Block block, Item cropItem, Item.Properties settings) {
            this(block, () -> cropItem, settings);
        }

        // NeoForge port: the crop items (TansuItemReg.RICE_I / RAMIE_I / TEA_LEAF) are themselves created
        // lazily during RegisterEvent, so the pick-stack item is resolved through a supplier at use time.
        public CropBlockItem(Block block, Supplier<Item> cropItem, Item.Properties settings) {
            super(block, settings);
            this.cropItem = cropItem;
        }

        public ItemStack getPickStack(BlockGetter world, BlockPos pos, BlockState state) {
            return new ItemStack(this.cropItem.get());
        }
    }

    public static class SakeBreweryBlockItem extends BlockItem {
        public SakeBreweryBlockItem(Block block, Item.Properties settings) {
            super(block, settings);
        }

        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            super.appendHoverText(stack, context, tooltip, flag);

            try {
                tooltip.add(Component.translatable("block.sengoku.sake_brewery.tooltip").withStyle(ChatFormatting.GRAY));
            } catch (Throwable var6) {
            }
        }
    }
}
