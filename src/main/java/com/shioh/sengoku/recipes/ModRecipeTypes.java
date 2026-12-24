package com.shioh.sengoku.recipes;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.registry.helper.Reggie;
import net.minecraft.core.registries.Registries;

public final class ModRecipeTypes {
    private ModRecipeTypes() {
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void init() {
        // Data-compat only: lets RecipeManager parse the 11 legacy sake_brewing JSONs without
        // errors; actual brewing uses ModSakeBrewingRecipes. Never call during registration.
        Reggie registrar = SengokuNeoForge.REGISTRARS.get(Registries.RECIPE_SERIALIZER);
        registrar.register("sake_brewing", () -> SakeBrewingRecipeSerializer.INSTANCE);
    }
}
