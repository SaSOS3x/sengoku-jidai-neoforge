package com.shioh.sengoku.worldgen;

import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public class GinkgoTreeGrower {
    public static final ResourceKey<ConfiguredFeature<?, ?>> GINKGO_TREE = ResourceKey.create(
        Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("minecraft", "ginkgo_tree")
    );
    public static final TreeGrower GINKGO = new TreeGrower(
        "ginkgo", 0.0F, Optional.empty(), Optional.empty(), Optional.of(GINKGO_TREE), Optional.empty(), Optional.empty(), Optional.empty()
    );
}
