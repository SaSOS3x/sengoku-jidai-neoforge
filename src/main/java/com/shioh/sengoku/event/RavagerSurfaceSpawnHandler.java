package com.shioh.sengoku.event;

import java.util.Random;
import com.shioh.sengoku.Constants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;

@EventBusSubscriber(modid = Constants.MOD_ID)
public class RavagerSurfaceSpawnHandler {
    private static final Random RANDOM = new Random();
    private static final int CHECK_INTERVAL = 2400;
    private static final double SPAWN_CHANCE = 0.6;
    private static final int MIN_PLAYER_DISTANCE = 24;
    private static final int MAX_PLAYER_DISTANCE = 128;

    /** No-op: registration is automatic via {@code @EventBusSubscriber}. Kept for the original call site. */
    public static void register() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
{
            if (server.getTickCount() % 2400 == 0) {
                server.getAllLevels().forEach(level -> {
                    if (level.dimension() == Level.OVERWORLD) {
                        trySpawnRavager(level);
                    }
                });
            }
        }
    }

    private static void trySpawnRavager(ServerLevel level) {
        if (!(RANDOM.nextDouble() > 0.6)) {
            if (!level.players().isEmpty()) {
                ServerPlayer randomPlayer = (ServerPlayer)level.players().get(RANDOM.nextInt(level.players().size()));
                if (!randomPlayer.isSpectator()) {
                    if (playerHasObtainArmorAdvancement(randomPlayer)) {
                        for (int attempt = 0; attempt < 10; attempt++) {
                            int offsetX = 24 + RANDOM.nextInt(104);
                            int offsetZ = 24 + RANDOM.nextInt(104);
                            if (RANDOM.nextBoolean()) {
                                offsetX = -offsetX;
                            }

                            if (RANDOM.nextBoolean()) {
                                offsetZ = -offsetZ;
                            }

                            int x = (int)randomPlayer.getX() + offsetX;
                            int z = (int)randomPlayer.getZ() + offsetZ;
                            int y = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                            BlockPos spawnPos = new BlockPos(x, y, z);
                            if (isValidBeachSpawn(level, spawnPos)) {
                                spawnRavager(level, spawnPos);
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    private static boolean isValidBeachSpawn(ServerLevel level, BlockPos pos) {
        if (!level.getBiome(pos).is(BiomeTags.IS_BEACH)) {
            return false;
        }

        BlockPos groundPos = pos.below();
        return level.getBlockState(groundPos).isSolidRender(level, groundPos) && level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir();
    }

    private static void spawnRavager(ServerLevel level, BlockPos pos) {
        Ravager ravager = (Ravager)EntityType.RAVAGER.create(level);
        if (ravager != null) {
            ravager.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, RANDOM.nextFloat() * 360.0F, 0.0F);
            ravager.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null);
            level.addFreshEntity(ravager);
        }
    }

    private static boolean playerHasObtainArmorAdvancement(ServerPlayer player) {
        try {
            ResourceLocation advancementId = ResourceLocation.fromNamespaceAndPath("minecraft", "story/obtain_armor");
            PlayerAdvancements advancements = player.getAdvancements();
            AdvancementProgress progress = advancements.getOrStartProgress(player.server.getAdvancements().get(advancementId));
            return progress != null && progress.isDone();
        } catch (Throwable ignored) {
            return false;
        }
    }
}
