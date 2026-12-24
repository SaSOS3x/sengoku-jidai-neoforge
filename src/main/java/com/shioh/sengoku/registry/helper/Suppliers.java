package com.shioh.sengoku.registry.helper;

import java.util.function.Supplier;
import org.jetbrains.annotations.Nullable;

public final class Suppliers {
    private Suppliers() {
    }

    // Caches the value on first get(). Needed when a supplier is shared across registrations
    // (e.g. one Block instance for both the block and its BlockItem) or resolved eagerly via the
    // Reggie API, so every consumer sees the same instance. A plain lambda is enough when only a
    // single DeferredRegister consumes the supplier (it memoizes internally).
    public static <T> Supplier<T> memoize(Supplier<T> delegate) {
        return new Supplier<T>() {
            @Nullable
            private Object cache;

            @Override
            @SuppressWarnings("unchecked")
            public T get() {
                T val = (T) this.cache;
                if (val == null) {
                    this.cache = val = delegate.get();
                }
                return val;
            }
        };
    }
}
