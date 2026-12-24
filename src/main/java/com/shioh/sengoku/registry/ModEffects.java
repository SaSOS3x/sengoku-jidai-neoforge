package com.shioh.sengoku.registry;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.effect.MistEffect;
import com.shioh.sengoku.registry.helper.Reggie;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;

// NeoForge port: MOB_EFFECT is a vanilla registry. The effect is queued on a DeferredRegister
// (sengoku:mist) and MIST is a real DeferredHolder (still a Holder<MobEffect>); the MistEffect
// instance is created lazily inside the supplier during the MOB_EFFECT RegisterEvent. initialize()
// only queues the entry, so it is safe to call from the @Mod constructor.
public class ModEffects {
    public static Holder<MobEffect> MIST;

    public static void initialize() {
        if (MIST != null) {
            return;
        }
        Reggie<MobEffect> registrar = SengokuNeoForge.REGISTRARS.get(Registries.MOB_EFFECT);
        MIST = registrar.registerHolder("mist", MistEffect::new);
    }
}
