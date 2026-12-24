package com.shioh.sengoku.registry.helper;

import com.shioh.sengoku.Constants;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// NeoForge port of the Fabric deferred registrar. Preserves the original API:
// register(path, supplier) returns a memoized Supplier whose .get() works immediately
// (some registries resolve objects eagerly), while the actual registry entry is registered
// through DeferredRegister/RegisterEvent on the mod bus. Both share the same memoized instance.
public class Reggie<T> {
    private final DeferredRegister<T> register;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Reggie(ResourceKey key, IEventBus bus) {
        this.register = DeferredRegister.create(key, Constants.MOD_ID);
        this.register.register(bus);
    }

    public <T2 extends T> Supplier<T2> register(String path, Supplier<T2> supplier) {
        Supplier<T2> memoized = Suppliers.memoize(supplier);
        this.register.register(path, memoized);
        return memoized;
    }

    // For registries whose consumers require a Holder (mob effects, armor materials, ...).
    // The DeferredHolder is a real Holder and resolves once the RegisterEvent has run.
    public <T2 extends T> DeferredHolder<T, T2> registerHolder(String path, Supplier<T2> supplier) {
        return this.register.register(path, supplier);
    }

    // Kept for API compatibility; DeferredRegister registers via RegisterEvent, so this is a no-op.
    public void registerAll(Registry<? super T> registry) {
    }
}
