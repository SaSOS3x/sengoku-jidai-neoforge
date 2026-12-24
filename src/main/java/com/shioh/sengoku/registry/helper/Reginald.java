package com.shioh.sengoku.registry.helper;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;

// NeoForge port: holds one Reggie (DeferredRegister) per registry key. init(bus) must be called
// from the @Mod constructor before any registry class is loaded.
public class Reginald {
    private final Map<ResourceKey<? extends Registry<?>>, Reggie<?>> registrars = new Object2ObjectLinkedOpenHashMap<>();
    private IEventBus bus;

    public void init(IEventBus bus) {
        this.bus = bus;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T> Reggie<T> get(ResourceKey<? extends Registry<? super T>> key) {
        return (Reggie<T>) this.registrars.computeIfAbsent(key, k -> new Reggie(k, this.bus));
    }

    // Kept for API compatibility; DeferredRegister handles registration via RegisterEvent.
    public void register(Registry<?> registry) {
    }

    public void registerAll() {
    }
}
