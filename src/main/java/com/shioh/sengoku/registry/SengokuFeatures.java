package com.shioh.sengoku.registry;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.registry.helper.Reggie;
import com.shioh.sengoku.worldgen.feature.LargeAmethystDripstoneFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.LargeDripstoneConfiguration;

public class SengokuFeatures {
    public static Feature<LargeDripstoneConfiguration> LARGE_AMETHYST_DRIPSTONE;

    @SuppressWarnings("rawtypes")
    private static final Reggie FEATURE_REGISTRAR = SengokuNeoForge.REGISTRARS.get(Registries.FEATURE);

    @SuppressWarnings("unchecked")
    public static void register() {
        FEATURE_REGISTRAR.register("large_amethyst_dripstone",
            () -> LARGE_AMETHYST_DRIPSTONE = new LargeAmethystDripstoneFeature(LargeDripstoneConfiguration.CODEC));
    }
}
