package com.shioh.sengoku.network;

import com.shioh.sengoku.Constants;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Common (dedicated-server safe) bridge for all client-bound Sengoku payloads.
 *
 * <p>In the Fabric original every S2C payload had a {@code ClientPlayNetworking.registerGlobalReceiver}
 * callback in {@code sengokuClient}. The client-side port is a separate stage, so the NeoForge
 * common payload registration ({@link SengokuNetwork}) only forwards the decoded payload here.
 * The client entry point (e.g. {@code SengokuClientNeoForge}) must install the real dispatcher:
 *
 * <pre>{@code
 * ClientPayloadBridge.setHandler((payload, context) -> {
 *     if (payload instanceof VillageMusicPayload p) { ... }
 *     ...
 * });
 * }</pre>
 *
 * <p>This class references no client-only type, so it is safe to load on a dedicated server.
 * Until the client handler is installed incoming payloads are dropped and a single warning per
 * payload id is logged.
 */
public final class ClientPayloadBridge {
    @FunctionalInterface
    public interface ClientPayloadHandler {
        void handle(CustomPacketPayload payload, IPayloadContext context);
    }

    private static final Set<net.minecraft.resources.ResourceLocation> WARNED = ConcurrentHashMap.newKeySet();
    private static volatile ClientPayloadHandler handler;

    private ClientPayloadBridge() {
    }

    /** Installs the client-side dispatcher (called once from the client entry point). */
    public static void setHandler(ClientPayloadHandler newHandler) {
        handler = newHandler;
    }

    /** Returns the currently installed handler, or {@code null} when the no-op bridge is active. */
    public static ClientPayloadHandler getHandler() {
        return handler;
    }

    /** Called from the {@code RegisterPayloadHandlersEvent} handler for every S2C payload type. */
    public static void handle(CustomPacketPayload payload, IPayloadContext context) {
        ClientPayloadHandler current = handler;
        if (current == null) {
            if (WARNED.add(payload.type().id())) {
                Constants.LOG.warn(
                    "[Sengoku] Received client-bound payload {} but no client handler is installed yet; dropping it (client stage pending).",
                    payload.type().id()
                );
            }
            return;
        }
        try {
            current.handle(payload, context);
        } catch (Throwable t) {
            Constants.LOG.error("[Sengoku] Client payload handler failed for {}", payload.type().id(), t);
        }
    }
}
