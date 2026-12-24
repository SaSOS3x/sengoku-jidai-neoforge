package com.shioh.sengoku.recipes;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shioh.sengoku.Constants;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

public final class ModSakeBrewingRecipes {
    private static final List<SakeBrewingRecipe> RECIPES = new ArrayList<>();
    private static final String[] FILES = new String[]{
        "fermented_sake.json",
        "fermented_sake_healing.json",
        "fermented_sake_regen.json",
        "fermented_sake_swiftness.json",
        "fermented_sake_leaping.json",
        "fermented_sake_fire_resistance.json",
        "fermented_sake_invisibility.json",
        "fermented_sake_slow_falling.json",
        "fermented_sake_absorption.json",
        "fermented_sake_water_breathing.json",
        "fermented_sake_luck.json"
    };
    // NeoForge port: items are created during RegisterEvent, while SakeBrewingRecipe.Parser snapshots
    // ItemStacks eagerly (Ingredient.of(ItemLike...) -> new ItemStack(item)). Therefore load() must run
    // after item registration: a call from the @Mod constructor is deferred and getRecipes() lazily
    // loads the recipes on first use (brewery tick / menu), which is always after registration.
    private static volatile boolean loaded = false;

    private ModSakeBrewingRecipes() {
    }

    public static void load() {
        synchronized (ModSakeBrewingRecipes.class) {
            if (BuiltInRegistries.ITEM.get(Constants.ID("rice")) == Items.AIR) {
                // Items are not registered yet (early call from mod construction): defer until first use.
                loaded = false;
                return;
            }

            loaded = true;
            RECIPES.clear();

            for (String file : FILES) {
                String path = "data/sengoku/recipe/" + file;

                try (InputStream is = ModSakeBrewingRecipes.class.getClassLoader().getResourceAsStream(path)) {
                    if (is != null) {
                        String json = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                        JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
                        ResourceLocation id = ResourceLocation.bySeparator("sengoku:" + file.replaceFirst("\\.json$", ""), ':');
                        SakeBrewingRecipe recipe = SakeBrewingRecipe.Parser.fromJson(id, obj);
                        RECIPES.add(recipe);
                        Constants.LOG.info("Loaded sake recipe {} from {}", id, path);
                    } else {
                        Constants.LOG.debug("Sake recipe resource not found: {}", path);
                    }
                } catch (Exception e) {
                    Constants.LOG.warn("Failed to load sake recipe {}: {}", path, e.toString());
                }
            }

            try {
                RECIPES.sort(Comparator.comparingInt(r -> -r.getIngredients().size()));
                Constants.LOG.info("Sake recipes loaded (ordered): {}", RECIPES.stream().map(r -> r.getId().toString()).toList());
            } catch (Throwable var10) {
            }
        }
    }

    public static List<SakeBrewingRecipe> getRecipes() {
        if (!loaded) {
            load();
        }

        return Collections.unmodifiableList(RECIPES);
    }
}
