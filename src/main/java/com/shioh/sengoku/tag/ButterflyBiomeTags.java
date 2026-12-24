package com.shioh.sengoku.tag;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

@OnlyIn(Dist.CLIENT)
public class ButterflyBiomeTags {
    public static final TagKey<Biome> BUTTERFLY_YELLOW = TagKey.create(
        Registries.BIOME, ResourceLocation.fromNamespaceAndPath("shioh", "collections/butterfly_yellow")
    );
    public static final TagKey<Biome> BUTTERFLY_ORANGE = TagKey.create(
        Registries.BIOME, ResourceLocation.fromNamespaceAndPath("shioh", "collections/butterfly_orange")
    );
    public static final TagKey<Biome> BUTTERFLY_BLACK = TagKey.create(
        Registries.BIOME, ResourceLocation.fromNamespaceAndPath("shioh", "collections/butterfly_black")
    );
    public static final TagKey<Biome> BUTTERFLY_BLUE = TagKey.create(
        Registries.BIOME, ResourceLocation.fromNamespaceAndPath("shioh", "collections/butterfly_blue")
    );
    public static final TagKey<Biome> MOTH = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("shioh", "collections/moth"));
}
