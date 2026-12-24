package com.shioh.sengoku.init;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.block.BoundBambooBedBlockEntity;
import com.shioh.sengoku.block.GrassBedBlock;
import com.shioh.sengoku.block.GrassBedBlockEntity;
import com.shioh.sengoku.poi.GrassBedPointOfInterestTypes;
import com.shioh.sengoku.registry.helper.Reggie;
import com.shioh.sengoku.registry.helper.Suppliers;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;

// NeoForge port: bed block + block entities are created lazily during RegisterEvent (the registries
// are frozen at mod-construction time). Fields keep their types and populate when suppliers run.
public class GrassBedBlockReg {
    public static GrassBedBlock GRASS_BED;
    public static BlockEntityType<GrassBedBlockEntity> MORE_BED_VARIANT_BLOCK_ENTITY;
    public static BlockEntityType<BoundBambooBedBlockEntity> BOUND_BAMBOO_BED_BLOCK_ENTITY;
    public static final List<Block> more_beds = new ArrayList<>();
    public static final List<Block> more_grass_beds = new ArrayList<>();

    @SuppressWarnings("rawtypes")
    private static final Reggie BLOCK_REGISTRAR = SengokuNeoForge.REGISTRARS.get(Registries.BLOCK);
    @SuppressWarnings("rawtypes")
    private static final Reggie BLOCK_ENTITY_REGISTRAR = SengokuNeoForge.REGISTRARS.get(Registries.BLOCK_ENTITY_TYPE);

    @SuppressWarnings("unchecked")
    public static void registerBedBlocks() {
        Supplier<Block> grassBed = Suppliers.memoize(() -> {
            GRASS_BED = new GrassBedBlock(SoundType.GRASS, "grass");
            more_grass_beds.add(GRASS_BED);
            more_beds.add(GRASS_BED);
            GrassBedPointOfInterestTypes.registerBedHeadAsPoiBlock(GRASS_BED);
            return GRASS_BED;
        });
        BLOCK_REGISTRAR.register("grass_bed", grassBed);

        BLOCK_ENTITY_REGISTRAR.register("more_bed_variants", () -> {
            List<Block> planksBeds = new ArrayList<>(more_beds);
            planksBeds.removeAll(more_grass_beds);
            MORE_BED_VARIANT_BLOCK_ENTITY = BlockEntityType.Builder.of(GrassBedBlockEntity::new, planksBeds.toArray(Block[]::new)).build(null);
            return MORE_BED_VARIANT_BLOCK_ENTITY;
        });
        BLOCK_ENTITY_REGISTRAR.register("more_grass_beds", () -> {
            BOUND_BAMBOO_BED_BLOCK_ENTITY = BlockEntityType.Builder.of(BoundBambooBedBlockEntity::new, more_grass_beds.toArray(Block[]::new)).build(null);
            return BOUND_BAMBOO_BED_BLOCK_ENTITY;
        });
    }

}
