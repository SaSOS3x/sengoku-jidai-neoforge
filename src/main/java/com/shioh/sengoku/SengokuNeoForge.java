package com.shioh.sengoku;

import com.shioh.sengoku.init.GrassBedBlockReg;
import com.shioh.sengoku.init.GrassBedItemInit;
import com.shioh.sengoku.init.DaimyoArmorMaterialReg;
import com.shioh.sengoku.init.DaimyoNetheriteArmorMaterialReg;
import com.shioh.sengoku.init.HatArmorMaterialReg;
import com.shioh.sengoku.init.HatItemReg;
import com.shioh.sengoku.init.IronSandReg;
import com.shioh.sengoku.init.KenseiItemReg;
import com.shioh.sengoku.init.SakeItemReg;
import com.shioh.sengoku.init.SeigunItemReg;
import com.shioh.sengoku.init.ShinobiArmorMaterialReg;
import com.shioh.sengoku.init.ShinobiItemReg;
import com.shioh.sengoku.init.TamahaganeItemReg;
import com.shioh.sengoku.init.TansuBlockReg;
import com.shioh.sengoku.init.TansuItemReg;
import com.shioh.sengoku.init.ThrowableArrowReg;
import com.shioh.sengoku.init.ZenGardenReg;
import com.shioh.sengoku.materialpack.MaterialPackLoader;
import com.shioh.sengoku.platform.Services;
import com.shioh.sengoku.registry.EnchantmentRegistry;
import com.shioh.sengoku.registry.CreativeModeTabHandler;
import com.shioh.sengoku.registry.WeaponRegistry;
import com.shioh.sengoku.registry.ModBlockEntities;
import com.shioh.sengoku.registry.ModDataComponents;
import com.shioh.sengoku.registry.ModEntities;
import com.shioh.sengoku.registry.ModEffects;
import com.shioh.sengoku.registry.ModMenuTypes;
import com.shioh.sengoku.registry.ModSpawnEggs;
import com.shioh.sengoku.registry.ParticleRegistry;
import com.shioh.sengoku.registry.SengokuBlocks;
import com.shioh.sengoku.registry.SengokuFeatures;
import com.shioh.sengoku.registry.SengokuTreeDecorators;
import com.shioh.sengoku.registry.SoundRegistry;
import com.shioh.sengoku.registry.helper.Reggie;
import com.shioh.sengoku.registry.helper.Reginald;
import com.shioh.sengoku.recipes.ModSakeBrewingRecipes;
import com.shioh.sengoku.recipes.ModRecipeTypes;
import com.shioh.sengoku.util.ModAttachments;
import com.shioh.sengoku.worldgen.ModStructurePoolElements;
import com.shioh.sengoku.worldgen.ModStructureTypes;
import com.shioh.sengoku.worldgen.StructureExclusionZoneExample;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class SengokuNeoForge {
    public static final Reginald REGISTRARS = new Reginald();
    // Assigned after REGISTRARS.init(bus); mirrors sengokuFabric.ITEM_REGISTRAR.
    public static Reggie<Item> ITEM_REGISTRAR;

    public SengokuNeoForge(IEventBus modBus) {
        REGISTRARS.init(modBus);
        ITEM_REGISTRAR = REGISTRARS.get(Registries.ITEM);
        // EntityTypes are queued before any other registry class can consume them.
        ModEntities.register();
        Services.PLATFORM.registerFurnaceFuels();

        // Independent registries: queue DeferredRegister entries before RegisterEvent fires.
        ModEffects.initialize();
        ParticleRegistry.init();
        SoundRegistry.init();
        ModDataComponents.register();
        EnchantmentRegistry.init();
        ModBlockEntities.register();
        ModAttachments.register(modBus);

        // Material packs may add custom-material weapons (needs ITEM_REGISTRAR); must run before
        // WeaponRegistry.init(), which resolves the pending external items.
        MaterialPackLoader.loadPacks();

        // Armour materials, armour, weapons, tools and spawn eggs (T4.5/T5.2).
        DaimyoArmorMaterialReg.register();
        DaimyoNetheriteArmorMaterialReg.register();
        KenseiItemReg.registerItems();
        ShinobiArmorMaterialReg.register();
        ShinobiItemReg.registerItems();
        HatArmorMaterialReg.register();
        HatItemReg.registerItems();
        IronSandReg.registerBlocks();
        IronSandReg.registerItems();
        ZenGardenReg.registerBlocks();
        ZenGardenReg.registerItems();
        TamahaganeItemReg.registerItems();
        SeigunItemReg.registerItems();
        ThrowableArrowReg.registerItems();

        // Blocks + their BlockItems (T5.1).
        GrassBedBlockReg.registerBedBlocks();
        GrassBedItemInit.registerBedItems();
        SengokuBlocks.init();
        // Tansu / sake / crop cluster.
        TansuBlockReg.registerBlocks();
        TansuItemReg.registerItems();
        SakeItemReg.registerItems();
        ModMenuTypes.register();
        ModSakeBrewingRecipes.load();
        ModRecipeTypes.init();

        // Weapons for vanilla tiers + bronze (T5.2). External Kensei weapons were queued above.
        WeaponRegistry.init();
        ModSpawnEggs.register();
        CreativeModeTabHandler.buildContents();

        // Worldgen registry types (T8).
        SengokuTreeDecorators.register();
        SengokuFeatures.register();
        ModStructureTypes.init();
        ModStructurePoolElements.init();
        StructureExclusionZoneExample.register();
        Constants.LOG.info("Sengoku Jidai (NeoForge port) initializing");
    }

    public static ResourceLocation asId(String path) {
        return Constants.ID(path);
    }
}
