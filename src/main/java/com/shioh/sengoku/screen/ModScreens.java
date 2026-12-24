package com.shioh.sengoku.screen;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.registry.ModMenuTypes;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

// NeoForge replacement for Fabric MenuScreens.register(...) from sengokuClient / sengokuFabricClient.
// Client-only: the @EventBusSubscriber value = Dist.CLIENT keeps this class from being loaded on a
// dedicated server. RegisterMenuScreensEvent fires on the mod bus after the MENU registry has been
// populated, so ModMenuTypes.SAKE_BREWERY / BOILING_POT are non-null here.
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public final class ModScreens {
    private ModScreens() {
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.SAKE_BREWERY, SakeBreweryScreen::new);
        event.register(ModMenuTypes.BOILING_POT, ModScreens::createBoilingPotScreen);
    }

    // Same fallback as the original client initializer: if BoilingPotScreen fails to construct,
    // use the minimal safe screen instead.
    private static AbstractContainerScreen<BoilingPotMenu> createBoilingPotScreen(BoilingPotMenu menu, Inventory inv, Component title) {
        try {
            return new BoilingPotScreen(menu, inv, title);
        } catch (Throwable t) {
            Constants.LOG.warn("BoilingPotScreen construction failed, falling back to minimal safe screen", t);
            return new BoilingPotScreenFallback(menu, inv, title);
        }
    }
}
