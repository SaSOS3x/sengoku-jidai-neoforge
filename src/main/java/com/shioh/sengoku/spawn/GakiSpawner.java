package com.shioh.sengoku.spawn;

import com.shioh.sengoku.entity.GakiEntity;
import com.shioh.sengoku.registry.ModEntities;
import java.util.List;
import com.shioh.sengoku.Constants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

@EventBusSubscriber(modid = Constants.MOD_ID)
public class GakiSpawner {
    private static final int INTERVAL_TICKS = 120;
    private static final int MIN_SPAWNS_PER_INTERVAL = 1;
    private static final int MAX_SPAWNS_PER_INTERVAL = 2;
    private static final int MIN_RADIUS = 18;
    private static final int MAX_RADIUS = 48;
    private static final int MAX_PER_CHUNK = 3;
    private static final int MAX_NEARBY_AROUND_PLAYER = 10;
    private static final int MAX_SCAN_ABOVE_PLAYER = 24;
    private static final int MAX_SCAN_BELOW_PLAYER = 48;
    private static final int REPEL_RADIUS = 6;
    private static final TagKey<Block> ALLOWED_GROUND = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("sengoku", "gaki_spawnable_on"));
    private static final TagKey<Block> REPELLED_BY = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("sengoku", "gaki_repelled_by"));

    private static boolean isRepelled(ServerLevel level, BlockPos pos) {
        MutableBlockPos mut = new MutableBlockPos();

        for (int dx = -6; dx <= 6; dx++) {
            for (int dy = -6; dy <= 6; dy++) {
                for (int dz = -6; dz <= 6; dz++) {
                    mut.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (level.getBlockState(mut).is(REPELLED_BY)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /** No-op: registration is automatic via {@code @EventBusSubscriber}. Kept for the original call site. */
    public static void register() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        event.getServer().getAllLevels().forEach(level -> {
            try {
                trySpawn(level);
            } catch (Throwable ignored) {
            }
        });
    }

    // Must stay a named method trySpawn(ServerLevel): sjw_fixes' SengokuTickSpawnMixin
    // wraps this per-level spawn attempt (the Fabric original had it / a lambda with this shape).
    private static void trySpawn(ServerLevel slevel) {
        if (slevel.dimension() != Level.NETHER) {
            return;
        }

        long time = slevel.getGameTime();
        if (time % 120L != 0L) {
            return;
        }

        List<ServerPlayer> players = slevel.getPlayers(p -> true);
        if (players.isEmpty()) {
            return;
        }

        RandomSource rand = slevel.getRandom();
        ServerPlayer player = players.get(rand.nextInt(players.size()));
        AABB nearbyBox = player.getBoundingBox().inflate(48.0, 48.0, 48.0);
        int nearbyExisting = slevel.getEntitiesOfClass(GakiEntity.class, nearbyBox, e -> true).size();
        if (nearbyExisting >= 10) {
            return;
        }

        int attempts = 1 + rand.nextInt(2);

        label74:
        for (int attempt = 0; attempt < attempts; attempt++) {
            double angle = rand.nextDouble() * Math.PI * 2.0;
            double radius = 18.0 + rand.nextDouble() * 30.0;
            int x = (int)Math.floor(player.getX() + Math.cos(angle) * radius);
            int z = (int)Math.floor(player.getZ() + Math.sin(angle) * radius);
            int topY = slevel.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            int scanTopY = Math.min(topY, player.blockPosition().getY() + 24);
            int minY = Math.max(slevel.getMinBuildHeight() + 1, player.blockPosition().getY() - 48);
            boolean spawned = false;
            int y = scanTopY;

            while (y > minY) {
                label84: {
                    BlockPos groundPos = new BlockPos(x, y, z);
                    if (slevel.getBlockState(groundPos).is(ALLOWED_GROUND)) {
                        BlockPos spawnPos = groundPos.above();
                        boolean posClear = slevel.getBlockState(spawnPos).isAir() && slevel.getBlockState(spawnPos.above()).isAir();
                        if (posClear && !isRepelled(slevel, spawnPos)) {
                            int chunkX = spawnPos.getX() >> 4;
                            int chunkZ = spawnPos.getZ() >> 4;
                            AABB chunkBox = new AABB(chunkX << 4, 0.0, chunkZ << 4, (chunkX << 4) + 15, 256.0, (chunkZ << 4) + 15);
                            int existing = slevel.getEntitiesOfClass(GakiEntity.class, chunkBox, e -> true).size();
                            if (existing < 3 && ModEntities.GAKI.create(slevel) instanceof Mob mob) {
                                mob.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, (float)(rand.nextDouble() * 360.0), 0.0F);
                                mob.finalizeSpawn(slevel, slevel.getCurrentDifficultyAt(spawnPos), MobSpawnType.NATURAL, null);
                                slevel.addFreshEntity(mob);
                                spawned = true;
                            }
                            break label84;
                        }
                    }

                    y--;
                    continue;
                }

                if (spawned) {
                    return;
                }
                continue label74;
            }
            break;
        }
    }
}
