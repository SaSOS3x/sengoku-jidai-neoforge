package com.shioh.sengoku.registry;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.registry.helper.Reggie;
import com.shioh.sengoku.screen.BoilingPotMenu;
import com.shioh.sengoku.screen.SakeBreweryMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;

// NeoForge port: MenuTypes are created lazily inside DeferredRegister suppliers (RegisterEvent);
// the public fields keep their original types and are populated when the suppliers run.
public class ModMenuTypes {
    public static MenuType<SakeBreweryMenu> SAKE_BREWERY;
    public static MenuType<BoilingPotMenu> BOILING_POT;

    @SuppressWarnings("rawtypes")
    private static final Reggie MENU_REGISTRAR = SengokuNeoForge.REGISTRARS.get(Registries.MENU);

    @SuppressWarnings("unchecked")
    public static void register() {
        MENU_REGISTRAR.register("sake_brewery", () -> SAKE_BREWERY = new MenuType<>((i, playerInv) -> new SakeBreweryMenu(i, playerInv), FeatureFlagSet.of()));
        MENU_REGISTRAR.register("boiling_pot", () -> BOILING_POT = new MenuType<>((i, playerInv) -> new BoilingPotMenu(i, playerInv), FeatureFlagSet.of()));
    }
}
