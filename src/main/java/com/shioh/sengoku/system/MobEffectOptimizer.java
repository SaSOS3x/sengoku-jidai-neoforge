package com.shioh.sengoku.system;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.shioh.sengoku.Constants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.animal.horse.TraderLlama;

@EventBusSubscriber(modid = Constants.MOD_ID)
public class MobEffectOptimizer {
    private static int tickCounter = 0;
    private static final int CACHE_UPDATE_INTERVAL = 5;
    private static final Map<ServerLevel, List<LivingEntity>> entityCache = new HashMap<>();

    /** No-op: registration is automatic via {@code @EventBusSubscriber}. Kept for the original call site. */
    public static void register() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
{
            tickCounter++;

            for (ServerLevel level : server.getAllLevels()) {
                if (tickCounter % 5 == 0) {
                    updateEntityCache(level);
                }

                applySmartEffects(level);
            }
        }
    }

    private static void updateEntityCache(ServerLevel level) {
        List<LivingEntity> entities = new ArrayList<>();

        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof LivingEntity living) {
                entities.add(living);
            }
        }

        entityCache.put(level, entities);
    }

    private static void applySmartEffects(ServerLevel level) {
        for (LivingEntity entity : entityCache.getOrDefault(level, Collections.emptyList())) {
            if (entity instanceof Panda) {
                applyEffectIfNeeded(entity, MobEffects.MOVEMENT_SPEED, 40, 3);
            } else if (entity instanceof Llama llama) {
                if (!(llama instanceof TraderLlama)) {
                    applyEffectIfNeeded(entity, MobEffects.MOVEMENT_SPEED, 80, 5);
                }
            } else if (entity instanceof SkeletonHorse) {
                applyEffectIfNeeded(entity, MobEffects.MOVEMENT_SPEED, 60, 4);
                applyEffectIfNeeded(entity, MobEffects.FIRE_RESISTANCE, 40, 1);
            }
        }
    }

    private static void applyEffectIfNeeded(LivingEntity entity, Holder<MobEffect> effect, int duration, int amplifier) {
        MobEffectInstance existing = entity.getEffect(effect);
        if (existing == null || existing.getDuration() < 10) {
            entity.addEffect(new MobEffectInstance(effect, duration, amplifier, false, false));
        }
    }
}
