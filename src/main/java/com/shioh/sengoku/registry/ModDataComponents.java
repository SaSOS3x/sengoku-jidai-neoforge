package com.shioh.sengoku.registry;

import com.mojang.serialization.Codec;
import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.registry.helper.Reggie;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;

public class ModDataComponents {
    @SuppressWarnings("rawtypes")
    private static final Reggie DATA_COMPONENTS = SengokuNeoForge.REGISTRARS.get(Registries.DATA_COMPONENT_TYPE);

    @SuppressWarnings("unchecked")
    public static final DataComponentType<Integer> POSTURE = (DataComponentType<Integer>) DATA_COMPONENTS
            .register("posture", () -> DataComponentType.<Integer>builder().persistent(Codec.INT).build()).get();

    @SuppressWarnings("unchecked")
    public static final DataComponentType<Integer> WEAPON_POSTURE_DAMAGE = (DataComponentType<Integer>) DATA_COMPONENTS
            .register("weapon_posture_damage", () -> DataComponentType.<Integer>builder().persistent(Codec.INT).build()).get();

    public static void register() {
    }
}
