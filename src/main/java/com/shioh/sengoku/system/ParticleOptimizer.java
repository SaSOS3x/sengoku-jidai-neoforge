package com.shioh.sengoku.system;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.shioh.sengoku.Constants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.phys.Vec3;

// NOTE: not annotated with @EventBusSubscriber on purpose: the Fabric 2.1.5 original never called
// ParticleOptimizer.register(), so this unsolicited particle optimizer stays disabled to preserve
// behaviour. Call register() from @Mod to opt in.
public class ParticleOptimizer {
    private static int tickCounter = 0;
    private static final int CACHE_UPDATE_INTERVAL = 5;
    private static final int PARTICLE_SPAWN_INTERVAL = 2;
    private static final Map<ServerLevel, List<LivingEntity>> entityCache = new HashMap<>();

    private static boolean enabled = false;

    /**
     * Opt-in registration (the original never called it). Adds the NeoForge
     * {@link ServerTickEvent.Post} listener; safe to call more than once.
     */
    public static void register() {
        if (!enabled) {
            enabled = true;
            NeoForge.EVENT_BUS.addListener(ParticleOptimizer::onServerTick);
        }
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

                if (tickCounter % 2 == 0) {
                    spawnParticles(level);
                }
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

    private static void spawnParticles(ServerLevel level) {
        for (LivingEntity entity : entityCache.getOrDefault(level, Collections.emptyList())) {
            Vec3 pos = entity.position().add(0.0, 0.55, 0.0);
            if (entity instanceof Slime slime && entity.getType() == EntityType.MAGMA_CUBE) {
                int size = slime.getSize();
                double spread = 0.2 + size * 0.1;
                int count = 1 + size * 2;
                level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y, pos.z, count, spread, 0.3, spread, 0.0);
                level.sendParticles(ParticleTypes.SCULK_SOUL, pos.x, pos.y, pos.z, count, spread, 0.3, spread, 0.0);
            } else if (entity instanceof SkeletonHorse) {
                level.sendParticles(ParticleTypes.SOUL, pos.x, pos.y, pos.z, 3, 0.2, 0.3, 0.6, 0.0);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y, pos.z, 3, 0.2, 0.3, 0.6, 0.0);
            } else if (entity instanceof ZombieHorse) {
                level.sendParticles(ParticleTypes.POOF, pos.x, pos.y, pos.z, 3, 0.3, 0.3, 0.3, 0.0);
            }
        }
    }
}
