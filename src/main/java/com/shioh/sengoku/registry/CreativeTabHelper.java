package com.shioh.sengoku.registry;

import com.shioh.sengoku.Constants;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

// NeoForge replacement for Fabric ItemGroupEvents.modifyEntriesEvent(tab).register(...).
// Init classes register a filler per tab; a single mod-bus handler dispatches when each tab is built.
// Fillers run at tab-build time (after item registration), so deferred item fields are populated.
@EventBusSubscriber(modid = Constants.MOD_ID)
public class CreativeTabHelper {
    private static final List<Map.Entry<ResourceKey<CreativeModeTab>, Consumer<BuildCreativeModeTabContentsEvent>>> FILLERS = new ArrayList<>();

    public static void register(ResourceKey<CreativeModeTab> tab, Consumer<BuildCreativeModeTabContentsEvent> filler) {
        FILLERS.add(Map.entry(tab, filler));
    }

    @SubscribeEvent
    public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        for (Map.Entry<ResourceKey<CreativeModeTab>, Consumer<BuildCreativeModeTabContentsEvent>> entry : FILLERS) {
            if (entry.getKey().equals(event.getTabKey())) {
                entry.getValue().accept(event);
            }
        }
    }
}
