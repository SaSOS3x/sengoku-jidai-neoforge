package com.shioh.sengoku.worldgen;

import com.mojang.serialization.MapCodec;
import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.registry.helper.Reggie;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;

public class ModStructurePoolElements {
    public static StructurePoolElementType<TerrainFillingPoolElement> TERRAIN_FILLING;
    public static StructurePoolElementType<TerrainFillingWithWaterPoolElement> TERRAIN_FILLING_WITH_WATER;
    public static StructurePoolElementType<AdjustableBeardPoolElement> ADJUSTABLE_BEARD_POOL_ELEMENT;
    public static StructurePoolElementType<TerrainAdaptationOverridePoolElement> TERRAIN_ADAPTATION_OVERRIDE;

    @SuppressWarnings("rawtypes")
    private static final Reggie POOL_ELEMENT_REGISTRAR = SengokuNeoForge.REGISTRARS.get(Registries.STRUCTURE_POOL_ELEMENT);

    @SuppressWarnings("unchecked")
    private static <P extends StructurePoolElement> StructurePoolElementType<P> register(String name, MapCodec<P> codec) {
        // The supplier runs during RegisterEvent; it only builds a codec holder (no registry access).
        return (StructurePoolElementType<P>) POOL_ELEMENT_REGISTRAR
            .register(name, () -> (StructurePoolElementType<P>) () -> codec).get();
    }

    public static void init() {
        TERRAIN_FILLING = register("terrain_filling", TerrainFillingPoolElement.CODEC);
        TERRAIN_FILLING_WITH_WATER = register("terrain_filling_with_water", TerrainFillingWithWaterPoolElement.CODEC);
        ADJUSTABLE_BEARD_POOL_ELEMENT = register("adjustable_beard_pool_element", AdjustableBeardPoolElement.CODEC);
        TERRAIN_ADAPTATION_OVERRIDE = register("terrain_adaptation_override", TerrainAdaptationOverridePoolElement.CODEC);
        com.shioh.sengoku.Constants.LOG.info("Registering custom structure pool elements for sengoku");
    }
}
