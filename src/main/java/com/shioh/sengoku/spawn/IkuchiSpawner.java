package com.shioh.sengoku.spawn;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.entity.IkuchiEntity;
import com.shioh.sengoku.registry.ModEntities;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.shioh.sengoku.Constants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

@EventBusSubscriber(modid = Constants.MOD_ID)
public final class IkuchiSpawner {
    private static final TagKey<Biome> IKUCHI_SPAWNABLE = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("sengoku", "ikuchi_spawnable"));
    private static final int INTERVAL_TICKS = 2400;
    private static final int COOLDOWN_TICKS = 24000;
    private static final int MIN_RADIUS = 32;
    private static final int MAX_RADIUS = 96;
    private static final int MAX_NEARBY_IKUCHI = 1;
    private static final int SINGLE_INSTANCE_CHECK_RADIUS = 300;
    private static final int MIN_WATER_DEPTH = 8;
    private static final Map<ResourceKey<Level>, Long> lastSpawnTime = new ConcurrentHashMap<>();

    private IkuchiSpawner() {
    }

    /** No-op: registration is automatic via {@code @EventBusSubscriber}. Kept for the original call site. */
    public static void register() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
server.getAllLevels().forEach(level -> {
            try {
                if (level.dimension() != Level.OVERWORLD) {
                    return;
                }

                ServerLevel slevel = level;
                if (slevel.getGameTime() % 2400L != 0L) {
                    return;
                }

                trySpawn(slevel);
            } catch (Throwable var2) {
            }
        });
    }

    private static void trySpawn(ServerLevel level) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            com.shioh.sengoku.Constants.LOG.info("Ikuchi spawn blocked: mob spawning disabled");
        } else if (isOnCooldown(level)) {
            com.shioh.sengoku.Constants.LOG
                .info(
                    "Ikuchi spawn blocked: cooldown active ({} ticks remaining)",
                    24000L - (level.getGameTime() - lastSpawnTime.getOrDefault(level.dimension(), 0L))
                );
        } else {
            List<ServerPlayer> players = level.getPlayers(p -> !p.isSpectator());
            if (players.isEmpty()) {
                com.shioh.sengoku.Constants.LOG.info("Ikuchi spawn blocked: no players");
            } else {
                RandomSource rand = level.getRandom();
                ServerPlayer player = players.get(rand.nextInt(players.size()));
                if (hasActiveIkuchiNearAnyPlayer(level, players)) {
                    com.shioh.sengoku.Constants.LOG.info("Ikuchi spawn blocked: one already exists nearby");
                } else {
                    BlockPos spawnPos = findOceanSpawn(level, player, rand);
                    if (spawnPos == null) {
                        com.shioh.sengoku.Constants.LOG.info("Ikuchi spawn blocked: no valid ocean spawn found near {}", player.blockPosition());
                    } else if (!isAllowedBiome(level, spawnPos)) {
                        com.shioh.sengoku.Constants.LOG.info("Ikuchi spawn blocked: biome not in spawnable tag at {}", spawnPos);
                    } else {
                        AABB nearbyBox = new AABB(spawnPos).inflate(120.0, 60.0, 120.0);
                        int existing = level.getEntitiesOfClass(IkuchiEntity.class, nearbyBox, Entity::isAlive).size();
                        if (existing >= 1) {
                            com.shioh.sengoku.Constants.LOG.info("Ikuchi spawn blocked: too many nearby at {}", spawnPos);
                        } else {
                            boolean spawned = spawnIkuchi(level, spawnPos);
                            if (spawned) {
                                lastSpawnTime.put(level.dimension(), level.getGameTime());
                            }

                            com.shioh.sengoku.Constants.LOG.info("Ikuchi spawn attempt at {}: {}", spawnPos, spawned ? "SUCCESS" : "FAILED");
                        }
                    }
                }
            }
        }
    }

    private static boolean isOnCooldown(ServerLevel level) {
        Long last = lastSpawnTime.get(level.dimension());
        return last == null ? false : level.getGameTime() - last < 24000L;
    }

    private static boolean hasActiveIkuchiNearAnyPlayer(ServerLevel level, List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            AABB box = new AABB(player.blockPosition()).inflate(300.0, 64.0, 300.0);
            if (!level.getEntitiesOfClass(IkuchiEntity.class, box, Entity::isAlive).isEmpty()) {
                return true;
            }
        }

        return false;
    }

    private static BlockPos findOceanSpawn(ServerLevel level, ServerPlayer player, RandomSource rand) {
        for (int attempt = 0; attempt < 40; attempt++) {
            double angle = rand.nextDouble() * Math.PI * 2.0;
            double radius = 32.0 + rand.nextDouble() * 64.0;
            int x = (int)Math.floor(player.getX() + Math.cos(angle) * radius);
            int z = (int)Math.floor(player.getZ() + Math.sin(angle) * radius);
            int surfaceY = level.getHeight(Types.WORLD_SURFACE, x, z);
            BlockPos surface = new BlockPos(x, surfaceY - 1, z);
            if (level.getFluidState(surface).is(FluidTags.WATER)) {
                int floorY = surface.getY();

                for (int y = surface.getY(); y >= level.getMinBuildHeight() + 2; y--) {
                    BlockPos check = new BlockPos(x, y, z);
                    if (!level.getFluidState(check).is(FluidTags.WATER)) {
                        floorY = y + 1;
                        break;
                    }
                }

                int waterDepth = surface.getY() - floorY;
                if (waterDepth >= 8) {
                    int spawnY = floorY + 2 + rand.nextInt(Math.max(1, waterDepth / 2));
                    BlockPos spawnPos = new BlockPos(x, spawnY, z);
                    if (level.getFluidState(spawnPos).is(FluidTags.WATER) && level.getFluidState(spawnPos.below()).is(FluidTags.WATER)) {
                        return spawnPos;
                    }
                }
            }
        }

        return null;
    }

    private static boolean isAllowedBiome(ServerLevel level, BlockPos pos) {
        return level.getBiome(pos).is(IKUCHI_SPAWNABLE);
    }

    private static boolean spawnIkuchi(ServerLevel level, BlockPos pos) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            return false;
        } else if (ModEntities.IKUCHI.create(level) instanceof IkuchiEntity ikuchi) {
            ikuchi.moveTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
            ikuchi.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null);
            return level.addFreshEntity(ikuchi);
        } else {
            return false;
        }
    }
}
