package com.shioh.sengoku.network;

import com.shioh.sengoku.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Single NeoForge payload registration point (replaces Fabric {@code PayloadTypeRegistry}).
 *
 * <p>The Fabric original registered the payload types twice (once in {@code sengokuFabric} and
 * again in {@code sengokuClient}); NeoForge requires exactly one registration per payload type,
 * shared by both logical sides. This class is picked up automatically through
 * {@code @EventBusSubscriber} (mod-bus event {@link RegisterPayloadHandlersEvent}); calling
 * {@link #register()} from the {@code @Mod} constructor is optional and only logs.
 *
 * <p>All 18 payloads are client-bound (S2C), as in the original: the server sends them and the
 * client plays music / shows the debug overlay / HUD. There are no server-bound (C2S) payloads
 * in this mod. The client handler itself lives behind {@link ClientPayloadBridge} until the
 * client stage is ported; the payload classes keep their original channels and codecs.
 *
 * <p>Runtime ids (unchanged, all in the {@code sengoku} namespace):
 * <ul>
 *   <li>{@code village_music}, {@code raid_music}, {@code yuki_onna_music}, {@code castle_music},
 *       {@code castle_combat_music}, {@code shinobi_music}, {@code shinobi_lord_music},
 *       {@code warlord_music}, {@code patrol_music}, {@code combat_basic_music},
 *       {@code yomi_music}, {@code ryugu_music}, {@code tatarigami_music},
 *       {@code warm_water_config}, {@code player_poise}, {@code debug_toggle},
 *       {@code debug_data}, {@code stealth_cooldown}</li>
 * </ul>
 */
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class SengokuNetwork {
    /** Network protocol version passed to {@code event.registrar(...)} (Fabric had no version). */
    public static final String PROTOCOL_VERSION = "1";

    private SengokuNetwork() {
    }

    /**
     * Kept as the public entry point for the lead's wiring. Registration itself is automatic via
     * {@link #onRegisterPayloadHandlers(RegisterPayloadHandlersEvent)}; this method must NOT
     * register payloads a second time.
     */
    public static void register() {
        Constants.LOG.debug("[Sengoku] Payload registration is handled by RegisterPayloadHandlersEvent ({})", PROTOCOL_VERSION);
    }

    @SubscribeEvent
    public static void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        Constants.LOG.info("[Sengoku] Registering {} client-bound payloads (protocol {})", 18, PROTOCOL_VERSION);

        // Order and ids mirror reference sengokuFabric.onInitialize() / sengokuClient.
        s2c(registrar, VillageMusicPayload.TYPE, VillageMusicPayload.CODEC);
        s2c(registrar, RaidMusicPayload.TYPE, RaidMusicPayload.CODEC);
        s2c(registrar, YukiOnnaMusicPayload.TYPE, YukiOnnaMusicPayload.CODEC);
        s2c(registrar, CastleMusicPayload.TYPE, CastleMusicPayload.CODEC);
        s2c(registrar, CastleCombatMusicPayload.TYPE, CastleCombatMusicPayload.CODEC);
        s2c(registrar, ShinobiMusicPayload.TYPE, ShinobiMusicPayload.CODEC);
        s2c(registrar, ShinobiLordMusicPayload.TYPE, ShinobiLordMusicPayload.CODEC);
        s2c(registrar, WarlordMusicPayload.TYPE, WarlordMusicPayload.CODEC);
        s2c(registrar, PatrolMusicPayload.TYPE, PatrolMusicPayload.CODEC);
        s2c(registrar, CombatBasicMusicPayload.TYPE, CombatBasicMusicPayload.CODEC);
        s2c(registrar, CombatYomiMusicPayload.TYPE, CombatYomiMusicPayload.CODEC);
        s2c(registrar, CombatRyuguMusicPayload.TYPE, CombatRyuguMusicPayload.CODEC);
        s2c(registrar, TatarigamiMusicPayload.TYPE, TatarigamiMusicPayload.CODEC);
        s2c(registrar, WarmWaterConfigPayload.TYPE, WarmWaterConfigPayload.CODEC);
        s2c(registrar, PlayerPoisePayload.TYPE, PlayerPoisePayload.CODEC);
        s2c(registrar, DebugTogglePayload.TYPE, DebugTogglePayload.CODEC);
        s2c(registrar, DebugDataPayload.TYPE, DebugDataPayload.CODEC);
        // Declared in the original (id sengoku:stealth_cooldown) but never registered or sent there.
        // Registered for completeness so the id stays reserved and the client switch can cover it.
        s2c(registrar, StealthCooldownPayload.TYPE, StealthCooldownPayload.CODEC);
    }

    private static <T extends CustomPacketPayload> void s2c(
        PayloadRegistrar registrar, CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec
    ) {
        // Default registrar thread is MAIN: handlers run on the client main thread.
        registrar.playToClient(type, codec, (payload, context) -> ClientPayloadBridge.handle(payload, context));
    }
}
