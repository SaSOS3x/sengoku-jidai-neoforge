package com.shioh.sengoku.event;

import com.shioh.sengoku.entity.YukiOnnaEntity;
import java.util.ArrayList;
import java.util.List;
import com.shioh.sengoku.Constants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

@EventBusSubscriber(modid = Constants.MOD_ID)
public final class SengokuDespawnHandler {
    private static final int DESPAWN_CHECK_INTERVAL_TICKS = 100;
    private static final double DESPAWN_SEARCH_RADIUS = 256.0;

    private SengokuDespawnHandler() {
    }

    /** No-op: registration is automatic via {@code @EventBusSubscriber}. Kept for the original call site. */
    public static void register() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
{
            if (server.getTickCount() % 100 == 0) {
                for (ServerLevel level : server.getAllLevels()) {
                    if (level.dimension() == Level.OVERWORLD) {
                        tickGiantDespawn(level);
                        tickYukiOnnaDespawn(level);
                    }
                }
            }
        }
    }

    private static void tickGiantDespawn(ServerLevel level) {
        long time = level.getDayTime() % 24000L;
        boolean isNight = time >= 13000L && time <= 23000L;
        if (!isNight) {
            List<AABB> searchAreas = buildSearchAreas(level);
            if (!searchAreas.isEmpty()) {
                for (AABB area : searchAreas) {
                    for (Giant giant : level.getEntities(
                        EntityType.GIANT,
                        area,
                        giantx -> !giantx.isPersistenceRequired() && !giantx.getTags().contains("brain") && !giantx.getTags().contains("finale")
                    )) {
                        giant.discard();
                    }
                }
            }
        }
    }

    private static void tickYukiOnnaDespawn(ServerLevel level) {
        if (!level.isRaining()) {
            List<AABB> searchAreas = buildSearchAreas(level);
            if (!searchAreas.isEmpty()) {
                for (AABB area : searchAreas) {
                    for (YukiOnnaEntity yuki : level.getEntitiesOfClass(YukiOnnaEntity.class, area, yukix -> yukix.getTags().contains("yuki_natural"))) {
                        yuki.discard();
                    }
                }
            }
        }
    }

    private static List<AABB> buildSearchAreas(ServerLevel level) {
        List<AABB> areas = new ArrayList<>();

        for (ServerPlayer player : level.players()) {
            areas.add(player.getBoundingBox().inflate(256.0));
        }

        BlockPos spawnPos = level.getSharedSpawnPos();
        if (level.isLoaded(spawnPos)) {
            areas.add(new AABB(spawnPos).inflate(256.0));
        }

        return areas;
    }
}
