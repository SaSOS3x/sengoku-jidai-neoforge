package com.shioh.sengoku.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

// NeoForge port: the original class was an empty Fabric ClientModInitializer (no tooltip logic lived
// here). The Fabric entrypoint interface is gone, so this is now a plain client-only no-op class kept
// for the old call site; nothing in the port references it.
@OnlyIn(Dist.CLIENT)
public class SakeTooltipClient {
    public void onInitializeClient() {
    }
}
