package com.shioh.sengoku.worldgen;

import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public class MapleTreeGrower {
    public static final ResourceKey<ConfiguredFeature<?, ?>> MAPLE_TREE = ResourceKey.create(
        Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("minecraft", "maple_tree")
    );
    public static final TreeGrower MAPLE = new TreeGrower(
        "maple", 0.0F, Optional.empty(), Optional.empty(), Optional.of(MAPLE_TREE), Optional.empty(), Optional.empty(), Optional.empty()
    );
}
