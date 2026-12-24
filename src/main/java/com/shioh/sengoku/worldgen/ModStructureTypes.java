package com.shioh.sengoku.worldgen;

import com.mojang.serialization.MapCodec;
import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.registry.helper.Reggie;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

public final class ModStructureTypes {
    public static StructureType<CeilingJigsawStructure> CEILING_JIGSAW;

    @SuppressWarnings("rawtypes")
    private static final Reggie STRUCTURE_TYPE_REGISTRAR = SengokuNeoForge.REGISTRARS.get(Registries.STRUCTURE_TYPE);

    private ModStructureTypes() {
    }

    @SuppressWarnings("unchecked")
    private static <S extends Structure> StructureType<S> register(String name, MapCodec<S> codec) {
        return (StructureType<S>) STRUCTURE_TYPE_REGISTRAR
            .register(name, () -> (StructureType<S>) () -> codec).get();
    }

    public static void init() {
        CEILING_JIGSAW = register("ceiling_jigsaw", CeilingJigsawStructure.CODEC);
        com.shioh.sengoku.Constants.LOG.info("Registering custom structure types for {}", "sengoku");
    }
}
