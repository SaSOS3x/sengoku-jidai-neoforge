package com.shioh.sengoku.spawn;

import com.shioh.sengoku.entity.GoryoEntity;
import com.shioh.sengoku.registry.ModEntities;
import java.util.List;
import com.shioh.sengoku.Constants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

@EventBusSubscriber(modid = Constants.MOD_ID)
public class GoryoSpawner {
    private static final int INTERVAL_TICKS = 840;
    private static final int MIN_SPAWNS_PER_INTERVAL = 1;
    private static final int MAX_SPAWNS_PER_INTERVAL = 1;
    private static final int MIN_RADIUS = 16;
    private static final int MAX_RADIUS = 48;
    private static final int MAX_PER_CHUNK = 1;
    private static final int MAX_NEARBY_AROUND_PLAYER = 3;
    private static final int MAX_SCAN_ABOVE_PLAYER = 24;
    private static final int MAX_SCAN_BELOW_PLAYER = 48;
    private static final TagKey<Block> ALLOWED_GROUND = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("sengoku", "goryo_spawnable_on"));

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
        if (time % 840L != 0L) {
            return;
        }

        List<ServerPlayer> players = slevel.getPlayers(p -> playerHasGoryoAdvancement(p));
        if (players.isEmpty()) {
            return;
        }

        RandomSource rand = slevel.getRandom();
        ServerPlayer player = players.get(rand.nextInt(players.size()));
        AABB nearbyBox = player.getBoundingBox().inflate(48.0, 48.0, 48.0);
        int nearbyExisting = slevel.getEntitiesOfClass(GoryoEntity.class, nearbyBox, e -> true).size();
        if (nearbyExisting >= 3) {
            return;
        }

        int attempts = 1 + rand.nextInt(1);

        label71:
        for (int attempt = 0; attempt < attempts; attempt++) {
            double angle = rand.nextDouble() * Math.PI * 2.0;
            double radius = 16.0 + rand.nextDouble() * 32.0;
            int x = (int)Math.floor(player.getX() + Math.cos(angle) * radius);
            int z = (int)Math.floor(player.getZ() + Math.sin(angle) * radius);
            int topY = slevel.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            int scanTopY = Math.min(topY, player.blockPosition().getY() + 24);
            int minY = Math.max(slevel.getMinBuildHeight() + 1, player.blockPosition().getY() - 48);
            boolean spawned = false;
            int y = scanTopY;

            while (y > minY) {
                label81: {
                    BlockPos groundPos = new BlockPos(x, y, z);
                    if (slevel.getBlockState(groundPos).is(ALLOWED_GROUND)) {
                        BlockPos spawnPos = groundPos.above();
                        boolean posClear = slevel.getBlockState(spawnPos).isAir() && slevel.getBlockState(spawnPos.above()).isAir();
                        if (posClear) {
                            int chunkX = spawnPos.getX() >> 4;
                            int chunkZ = spawnPos.getZ() >> 4;
                            AABB chunkBox = new AABB(chunkX << 4, 0.0, chunkZ << 4, (chunkX << 4) + 15, 256.0, (chunkZ << 4) + 15);
                            int existing = slevel.getEntitiesOfClass(GoryoEntity.class, chunkBox, e -> true).size();
                            if (existing < 1 && ModEntities.GORYO.create(slevel) instanceof Mob mob) {
                                mob.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, (float)(rand.nextDouble() * 360.0), 0.0F);
                                mob.finalizeSpawn(slevel, slevel.getCurrentDifficultyAt(spawnPos), MobSpawnType.NATURAL, null);
                                slevel.addFreshEntity(mob);
                                spawned = true;
                            }
                            break label81;
                        }
                    }

                    y--;
                    continue;
                }

                if (spawned) {
                    return;
                }
                continue label71;
            }
            break;
        }
    }

    private static boolean playerHasGoryoAdvancement(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            try {
                ResourceLocation advancementId = ResourceLocation.fromNamespaceAndPath("minecraft", "story/mine_diamond");
                PlayerAdvancements advancements = serverPlayer.getAdvancements();
                AdvancementProgress progress = advancements.getOrStartProgress(serverPlayer.server.getAdvancements().get(advancementId));
                return progress != null && progress.isDone();
            } catch (Throwable ignored) {
                return false;
            }
        } else {
            return false;
        }
    }
}
