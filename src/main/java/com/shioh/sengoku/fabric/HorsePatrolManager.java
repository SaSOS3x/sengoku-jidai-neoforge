package com.shioh.sengoku.fabric;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.entity.PatrolHorseAccess;
import java.lang.ref.WeakReference;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Tracks patrol horses so unclaimed ones despawn after 1200 ticks.
 *
 * <p>Fabric -> NeoForge mapping:
 * <ul>
 *   <li>{@code ServerEntityEvents.ENTITY_LOAD} -> {@link EntityJoinLevelEvent} (guarded to {@link ServerLevel};
 *       the NeoForge event also fires on the client)</li>
 *   <li>{@code UseEntityCallback.EVENT} -> {@link PlayerInteractEvent.EntityInteract} (not cancelled, result stays PASS;
 *       NeoForge fires it after the entity-specific interaction and for both hands, the handler is idempotent)</li>
 *   <li>{@code ServerTickEvents.END_SERVER_TICK} -> {@link ServerTickEvent.Post}</li>
 * </ul>
 */
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class HorsePatrolManager {
    private static final Set<HorsePatrolManager.HorseEntry> TRACKED = new CopyOnWriteArraySet<>();
    private static final long DESPAWN_TICKS = 1200L;
    private static final int CHECK_INTERVAL = 20;

    private HorsePatrolManager() {
    }

    /** No-op: registration is automatic via {@code @EventBusSubscriber}. Kept for the original call site. */
    public static void register() {
        Constants.LOG.info("HorsePatrolManager hooks active (NeoForge event bus)");
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel world)) {
            return;
        }
        Entity entity = event.getEntity();
        if (entity instanceof Horse horse) {
            try {
                if (horse instanceof PatrolHorseAccess) {
                    CompoundTag tag = new CompoundTag();
                    horse.saveWithoutId(tag);
                    if (tag.getBoolean("NeedsDespawn")) {
                        long spawnTime = tag.getLong("PatrolSpawnTime");
                        if (TRACKED.stream().noneMatch(e -> e.getHorse() == horse)) {
                            track(horse, spawnTime);
                            Constants.LOG.info("Re-registered patrol horse from NBT: {}", horse.getStringUUID());
                        }
                    }
                } else if (horse.getTags().contains("sengoku_needs_despawn") && TRACKED.stream().noneMatch(e -> e.getHorse() == horse)) {
                    track(horse, world.getGameTime());
                    Constants.LOG.info("Re-registered patrol horse from entity tag: {}", horse.getStringUUID());
                }
            } catch (Throwable ignored) {
            }
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        Level world = event.getLevel();
        if (world.isClientSide()) {
            return;
        }
        if (!(event.getTarget() instanceof Horse horse)) {
            return;
        }
        boolean removed = TRACKED.removeIf(entry -> entry.getHorse() == horse);
        if (removed) {
            Constants.LOG.info("Player interacted with patrol horse \u2014 removed tracking: {}", horse.getStringUUID());
        }
        // InteractionResult stays PASS (event not cancelled) as in the Fabric callback.
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 == 0) {
            for (ServerLevel level : server.getAllLevels()) {
                long now = level.getGameTime();

                for (HorsePatrolManager.HorseEntry e : TRACKED) {
                    Horse horse = e.getHorse();
                    if (horse == null || horse.isRemoved() || !horse.level().equals(level)) {
                        TRACKED.remove(e);
                        Constants.LOG.debug("Removing stale tracked horse entry (null/removed/different level)");
                    } else if (horse.isVehicle()) {
                        e.lastMountedTick = now;
                    } else {
                        long unriddenFor = now - e.lastMountedTick;
                        if (unriddenFor > 1200L) {
                            Constants.LOG.info("Despawning unclaimed patrol horse {} after {} ticks unridden", horse.getStringUUID(), unriddenFor);
                            horse.discard();
                            TRACKED.remove(e);
                        }
                    }
                }
            }
        }
    }

    public static void track(Horse horse, long gameTime) {
        if (horse != null) {
            TRACKED.add(new HorsePatrolManager.HorseEntry(horse, gameTime));
            Constants.LOG.info("Tracking patrol horse {} (startTick={})", horse.getStringUUID(), gameTime);
        }
    }

    public static void onPlayerInteracted(Horse horse) {
        boolean removed = TRACKED.removeIf(entry -> entry.getHorse() == horse);
        if (removed) {
            Constants.LOG.info("Player interaction cleared tracking for horse {}", horse == null ? "<null>" : horse.getStringUUID());
        }
    }

    private static final class HorseEntry {
        private final WeakReference<Horse> horseRef;
        private long lastMountedTick;

        HorseEntry(Horse horse, long startTick) {
            this.horseRef = new WeakReference<>(horse);
            this.lastMountedTick = startTick;
        }

        Horse getHorse() {
            return this.horseRef.get();
        }
    }
}
