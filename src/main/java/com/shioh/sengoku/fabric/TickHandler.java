package com.shioh.sengoku.fabric;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.network.PlayerPoisePayload;
import com.shioh.sengoku.system.PostureHandler;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Per-player posture tick + poise HUD sync.
 * Fabric: {@code ServerTickEvents.END_SERVER_TICK} -> NeoForge: {@link ServerTickEvent.Post}.
 */
@EventBusSubscriber(modid = Constants.MOD_ID)
public class TickHandler {
    private static final Map<UUID, Long> LAST_SENT_POISE = new HashMap<>();

    /** No-op: registration is automatic via {@code @EventBusSubscriber}. Kept for the original call site. */
    public static void register() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PostureHandler.tick(player);
            syncPoiseHud(player);
        }
    }

    private static void syncPoiseHud(ServerPlayer player) {
        if (player != null && player.connection != null) {
            float current = PostureHandler.getCurrentPosture(player);
            float max = PostureHandler.getMaxPostureValue(player);
            int packedCurrent = Math.round(current * 100.0F);
            int packedMax = Math.round(max * 100.0F);
            long packedState = (long)packedCurrent << 32 | packedMax & 4294967295L;
            Long lastPacked = LAST_SENT_POISE.get(player.getUUID());
            if (lastPacked == null || lastPacked != packedState) {
                LAST_SENT_POISE.put(player.getUUID(), packedState);
                PacketDistributor.sendToPlayer(player, new PlayerPoisePayload(current, max));
            }
        }
    }
}
