package com.shioh.sengoku.recipes;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Data-compatibility serializer for the original {@code data/sengoku/recipe/fermented_sake*.json}
 * files. The Fabric original parsed those files manually in {@link ModSakeBrewingRecipes} (used by
 * SakeBreweryEntity) but never registered a vanilla recipe serializer, so 1.21.1 RecipeManager
 * logged "Unknown registry key ... sengoku:sake_brewing" for all 11 files on every start.
 *
 * <p>This inert recipe type only lets vanilla accept and ignore the JSON; actual brewing still
 * uses the original manual loader, so behaviour and file paths stay unchanged.
 */
public final class SakeBrewingRecipeSerializer implements RecipeSerializer<SakeBrewingRecipeSerializer.DummySakeRecipe> {
    public static final SakeBrewingRecipeSerializer INSTANCE = new SakeBrewingRecipeSerializer();
    public static final MapCodec<DummySakeRecipe> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.point(new DummySakeRecipe())
    );
    // NeoForge sends every recipe to joining clients via RecipeSerializer#streamCodec. A
    // StreamCodec.unit(...) is rejected here because the JSON-decoded DummySakeRecipe is a new
    // instance and the unit codec requires identity/equality; encode/decode nothing explicitly
    // so the inert data-compat recipe can be synced without the "Can't encode..." disconnect.
    public static final StreamCodec<RegistryFriendlyByteBuf, DummySakeRecipe> STREAM_CODEC = StreamCodec.of(
        (buf, recipe) -> {},
        buf -> new DummySakeRecipe()
    );

    private SakeBrewingRecipeSerializer() {
    }

    @Override
    public MapCodec<DummySakeRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, DummySakeRecipe> streamCodec() {
        return STREAM_CODEC;
    }

    /**
     * Inert placeholder so vanilla RecipeManager can load and ignore the legacy JSON. It must be a
     * {@link CraftingRecipe} (not merely Recipe&lt;CraftingInput&gt;): JEI iterates recipes whose type
     * is CRAFTING and casts them to CraftingRecipe; a plain Recipe caused a ClassCastException while
     * handling the recipe packet and disconnected/crashed the client when JEI was installed.
     */
    public static final class DummySakeRecipe implements CraftingRecipe {
        @Override
        public boolean matches(CraftingInput input, Level level) {
            return false;
        }

        @Override
        public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return false;
        }

        @Override
        public ItemStack getResultItem(HolderLookup.Provider registries) {
            return ItemStack.EMPTY;
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return INSTANCE;
        }

        @Override
        public RecipeType<?> getType() {
            return RecipeType.CRAFTING;
        }

        @Override
        public CraftingBookCategory category() {
            return CraftingBookCategory.MISC;
        }

        @Override
        public boolean isSpecial() {
            return true;
        }
    }
}
