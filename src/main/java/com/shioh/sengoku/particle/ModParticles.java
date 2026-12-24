package com.shioh.sengoku.particle;

import com.shioh.sengoku.registry.ParticleRegistry;
import net.minecraft.core.particles.SimpleParticleType;

// NeoForge port: the 17 original particle types are registered lazily by ParticleRegistry
// (14 from the original ParticleRegistry + 3 from this original ModParticles facade).
// Keeping this class preserves the original ModParticles.MUSKET_SMOKE / GUNFIRE_FLASH /
// DRAGON_SPLASH references in ported common mixins and client code.
public class ModParticles {
    public static final SimpleParticleType MUSKET_SMOKE = ParticleRegistry.MUSKET_SMOKE;
    public static final SimpleParticleType GUNFIRE_FLASH = ParticleRegistry.GUNFIRE_FLASH;
    public static final SimpleParticleType DRAGON_SPLASH = ParticleRegistry.DRAGON_SPLASH;

    public static void register() {
        // Registered by ParticleRegistry.init() during mod construction.
    }
}
