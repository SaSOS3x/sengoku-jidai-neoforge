package com.shioh.sengoku.registry;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.registry.helper.Reggie;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;

public class ParticleRegistry {
    @SuppressWarnings("rawtypes")
    private static final Reggie PARTICLE_REGISTRAR = SengokuNeoForge.REGISTRARS.get(Registries.PARTICLE_TYPE);

    public static final SimpleParticleType POSTURE_SPARK = register("posture_spark", new SimpleParticleType(false) {});
    public static final SimpleParticleType BLOCK_PARTICLE = register("block_particle", new SimpleParticleType(false) {});
    public static final SimpleParticleType FOG = register("fog", new SimpleParticleType(false) {});
    public static final SimpleParticleType FOG_FLAT = register("fog_flat", new SimpleParticleType(false) {});
    public static final SimpleParticleType FOG_MIST = register("fog_mist", new SimpleParticleType(false) {});
    public static final SimpleParticleType BLOOD_PARTICLE = register("blood_particle", new SimpleParticleType(false) {});
    public static final SimpleParticleType DETECTION_PARTICLE = register("detection_particle", new SimpleParticleType(false) {});
    public static final SimpleParticleType FLOWING_LEAVES = register("flowing_leaves", new SimpleParticleType(false) {});
    public static final SimpleParticleType BUTTERFLY_YELLOW = register("butterfly_yellow", new SimpleParticleType(false) {});
    public static final SimpleParticleType BUTTERFLY_ORANGE = register("butterfly_orange", new SimpleParticleType(false) {});
    public static final SimpleParticleType BUTTERFLY_BLACK = register("butterfly_black", new SimpleParticleType(false) {});
    public static final SimpleParticleType MOTH = register("moth", new SimpleParticleType(false) {});
    public static final SimpleParticleType BUTTERFLY_BLUE = register("butterfly_blue", new SimpleParticleType(false) {});
    public static final SimpleParticleType FIREFLY = register("firefly", new SimpleParticleType(false) {});
    // The original ModParticles facade registers three additional simple particles after ParticleRegistry.
    public static final SimpleParticleType MUSKET_SMOKE = register("musket_smoke", new SimpleParticleType(false) {});
    public static final SimpleParticleType GUNFIRE_FLASH = register("gunfire_flash", new SimpleParticleType(false) {});
    public static final SimpleParticleType DRAGON_SPLASH = register("dragon_splash", new SimpleParticleType(false) {});

    @SuppressWarnings("unchecked")
    private static <T extends SimpleParticleType> T register(String name, T type) {
        return (T) PARTICLE_REGISTRAR.register(name, () -> type).get();
    }

    public static void init() {
    }
}
