package com.shioh.sengoku.event;

import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.entity.YukiOnnaEntity;
import com.shioh.sengoku.entity.ai.YukiOnnaPatrolSpawner;
import com.shioh.sengoku.registry.ModEntities;
import java.util.List;
import com.shioh.sengoku.Constants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

// NOTE: not annotated with @EventBusSubscriber on purpose: the Fabric 2.1.5 original never called
// YukiOnnaSnowSpawnHandler.register() (no reference exists in sengokuFabric), so this older snow
// spawn path stays disabled to preserve behaviour. Call register() from @Mod to opt in.
public final class YukiOnnaSnowSpawnHandler {
    private static final int MIN_PLAYER_DISTANCE = 32;
    private static final int MAX_PLAYER_DISTANCE = 96;
    private static final int MOB_DESPAWN_RADIUS = 64;
    private static final TagKey<Biome> YUKI_ONNA_SPAWNABLE = TagKey.create(
        Registries.BIOME, ResourceLocation.fromNamespaceAndPath("sengoku", "yuki_onna_spawnable")
    );

    private YukiOnnaSnowSpawnHandler() {
    }

    private static boolean enabled = false;

    /**
     * Opt-in registration (the original never called it). Adds the NeoForge
     * {@link ServerTickEvent.Post} listener; safe to call more than once.
     */
    public static void register() {
        if (!enabled) {
            enabled = true;
            NeoForge.EVENT_BUS.addListener(YukiOnnaSnowSpawnHandler::onServerTick);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
{
            SengokuConfig config = SengokuConfig.getInstance();
            if (config.yukiOnnaEnabled) {
                if (server.getTickCount() % config.yukiOnnaCheckInterval == 0) {
                    for (ServerLevel level : server.getAllLevels()) {
                        if (level.dimension() == Level.OVERWORLD) {
                            trySpawn(level);
                        }
                    }
                }
            }
        }
    }

    private static void trySpawn(ServerLevel level) {
        if (!level.players().isEmpty()) {
            SengokuConfig config = SengokuConfig.getInstance();
            RandomSource random = level.getRandom();

            try {
                if (!YukiOnnaPatrolSpawner.INSTANCE.isReadyToAttemptSpawn(level)) {
                    return;
                }
            } catch (Throwable var20) {
            }

            double weatherMultiplier = level.isThundering() ? 1.0 : (level.isRaining() ? 0.5 : 0.0);
            double chance = Math.min(config.yukiOnnaSpawnChance * weatherMultiplier, 1.0);
            if (!(random.nextDouble() >= chance)) {
                List<ServerPlayer> players = level.players().stream().filter(p -> !p.isSpectator()).toList();
                if (!players.isEmpty()) {
                    ServerPlayer target = players.get(random.nextInt(players.size()));

                    try {
                        AABB nearbyBox = target.getBoundingBox().inflate(256.0);
                        if (!level.getEntitiesOfClass(YukiOnnaEntity.class, nearbyBox, e -> e.isAlive()).isEmpty()) {
                            return;
                        }
                    } catch (Throwable var19) {
                    }

                    for (int attempt = 0; attempt < 8; attempt++) {
                        int dx = 32 + random.nextInt(65);
                        int dz = 32 + random.nextInt(65);
                        if (random.nextBoolean()) {
                            dx = -dx;
                        }

                        if (random.nextBoolean()) {
                            dz = -dz;
                        }

                        int x = target.blockPosition().getX() + dx;
                        int z = target.blockPosition().getZ() + dz;
                        int y = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                        if (y > level.getMinBuildHeight()) {
                            BlockPos spawnPos = new BlockPos(x, y, z);
                            if (level.isLoaded(spawnPos)) {
                                BlockState blockBelow = level.getBlockState(spawnPos.below());
                                if (blockBelow.isSolidRender(level, spawnPos.below())
                                    && level.getBlockState(spawnPos).isAir()
                                    && level.getBlockState(spawnPos.above()).isAir()) {
                                    Holder<Biome> biome = level.getBiome(spawnPos);
                                    if (biome.is(YUKI_ONNA_SPAWNABLE) && (level.isThundering() || level.isRainingAt(spawnPos))) {
                                        YukiOnnaEntity yukiOnna = (YukiOnnaEntity)ModEntities.YUKI_ONNA.create(level);
                                        if (yukiOnna == null) {
                                            System.out.println("[Sengoku] YukiOnna create() returned null");
                                            return;
                                        } else {
                                            yukiOnna.moveTo(x + 0.5, y, z + 0.5, random.nextFloat() * 360.0F, 0.0F);
                                            yukiOnna.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.NATURAL, null);
                                            yukiOnna.setPersistenceRequired();
                                            yukiOnna.addTag("yuki_natural");
                                            level.addFreshEntity(yukiOnna);
                                            System.out.println("[Sengoku] Yuki Onna spawned at " + spawnPos);
                                            despawnNearbyHostileMobs(level, spawnPos);
                                            return;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static boolean triggerSpawnNearPlayer(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.getRandom();

        try {
            AABB nearbyBox = player.getBoundingBox().inflate(256.0);
            if (!level.getEntitiesOfClass(YukiOnnaEntity.class, nearbyBox, e -> e.isAlive()).isEmpty()) {
                return false;
            }
        } catch (Throwable var12) {
        }

        for (int attempt = 0; attempt < 16; attempt++) {
            int dx = 32 + random.nextInt(65);
            int dz = 32 + random.nextInt(65);
            if (random.nextBoolean()) {
                dx = -dx;
            }

            if (random.nextBoolean()) {
                dz = -dz;
            }

            int x = player.blockPosition().getX() + dx;
            int z = player.blockPosition().getZ() + dz;
            int y = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y > level.getMinBuildHeight()) {
                BlockPos spawnPos = new BlockPos(x, y, z);
                if (level.isLoaded(spawnPos)) {
                    BlockState blockBelow = level.getBlockState(spawnPos.below());
                    if (blockBelow.isSolidRender(level, spawnPos.below())
                        && level.getBlockState(spawnPos).isAir()
                        && level.getBlockState(spawnPos.above()).isAir()) {
                        YukiOnnaEntity yukiOnna = (YukiOnnaEntity)ModEntities.YUKI_ONNA.create(level);
                        if (yukiOnna == null) {
                            return false;
                        }

                        yukiOnna.moveTo(x + 0.5, y, z + 0.5, random.nextFloat() * 360.0F, 0.0F);
                        yukiOnna.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.COMMAND, null);
                        yukiOnna.setPersistenceRequired();
                        yukiOnna.addTag("yuki_natural");
                        level.addFreshEntity(yukiOnna);
                        despawnNearbyHostileMobs(level, spawnPos);
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private static void despawnNearbyHostileMobs(ServerLevel level, BlockPos center) {
        AABB box = new AABB(center).inflate(64.0);
        List<Entity> nearby = level.getEntities(
            (Entity)null,
            box,
            entity -> entity instanceof Zombie
                || entity instanceof Skeleton
                || entity instanceof Stray
                || entity instanceof Creeper
                || entity instanceof Spider
                || entity instanceof CaveSpider
                || entity instanceof Witch
                || entity instanceof EnderMan
                || entity instanceof Drowned
                || entity instanceof Husk
                || entity instanceof Slime
                || entity instanceof Phantom
                || entity instanceof ZombieVillager
        );
        nearby.forEach(Entity::discard);
    }
}
