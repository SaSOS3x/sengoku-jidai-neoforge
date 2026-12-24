package com.shioh.sengoku.client;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.sengokuClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Client entry point of the NeoForge port: replaces Fabric's {@code ClientModInitializer}
 * ({@code sengokuClient.onInitializeClient} in 2.1.5) plus the {@code @Environment(CLIENT)}
 * registration block.
 *
 * <p>{@code @EventBusSubscriber(value = Dist.CLIENT)} keeps this class from loading on a dedicated
 * server. NeoForge 21.1 routes every {@code @SubscribeEvent} method individually: events that
 * implement {@code IModBusEvent} (renderers, layers, particles, colours, GUI layers, reload
 * listeners, pack finders, client setup) are registered on the mod bus, the rest
 * ({@code ClientTickEvent.Post}, {@code ItemTooltipEvent}, {@code ViewportEvent}) on the game bus.
 *
 * <p>All actual logic lives in {@link sengokuClient} (static port of the Fabric class); this class
 * only wires the events. Menu screens are registered by {@code screen.ModScreens}, payload types by
 * {@code network.SengokuNetwork}; neither is registered here. {@code FOG_MIST},
 * {@code MistWallRenderer} and the butterfly/firefly spawners are owned by the client-env port.
 */
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public final class SengokuClientNeoForge {
    private SengokuClientNeoForge() {
    }

    // ---------------------------------------------------------------------------------------
    // Mod bus: client setup + registry events
    // ---------------------------------------------------------------------------------------

    /**
     * Replaces the body of Fabric's {@code onInitializeClient()} that does not need a registry
     * event: installs the S2C payload dispatcher on {@code ClientPayloadBridge} and registers the
     * vanilla {@code blocking} item model property. Item stacks are already registered here
     * (RegisterEvent has completed), so Kensei/weapon item fields are non-null.
     */
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(sengokuClient::clientSetup);
        Constants.LOG.info("Sengoku Jidai (NeoForge port) client setup");
    }

    /** 46 entity renderers for all {@code ModEntities} constants (Fabric: EntityRendererRegistry.register). */
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        sengokuClient.registerEntityRenderers(event);
    }

    /** 32 entity model layers, Kunai..Maikubi (Fabric: EntityModelLayerRegistry.registerModelLayer). */
    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        sengokuClient.registerLayerDefinitions(event);
    }

    /** 16 particle providers (Fabric: ParticleFactoryRegistry.getInstance().register). */
    @SubscribeEvent
    public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        sengokuClient.registerParticleProviders(event);
    }

    /** Water block colour handler for warm water near magma (Fabric: ColorProviderRegistry.BLOCK). */
    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        sengokuClient.registerBlockColors(event);
    }

    /**
     * Four HUD overlays registered above all layers (Fabric: HudRenderCallback.EVENT):
     * debug overlay, yuki-onna stalk vignette, conceal vignette, poise meter.
     */
    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        sengokuClient.registerGuiLayers(event);
    }

    /**
     * Replaces Fabric's IdentifiableResourceReloadListener on PackType.CLIENT_RESOURCES:
     * sets {@code BedShapeState.needsToBeChecked = true} after every client resource reload.
     */
    @SubscribeEvent
    public static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
        sengokuClient.registerClientReloadListeners(event);
    }

    /**
     * Replaces Fabric's ResourceManagerHelper.registerBuiltinResourcePack for the five optional
     * packs shipped in resources/resourcepacks/.
     */
    @SubscribeEvent
    public static void onAddPackFinders(AddPackFindersEvent event) {
        sengokuClient.registerBuiltinResourcePacks(event);
    }

    // ---------------------------------------------------------------------------------------
    // Game bus: per-tick, tooltip and fog hooks
    // ---------------------------------------------------------------------------------------

    /**
     * Replaces ClientTickEvents.END_CLIENT_TICK: warm water cache/particles, mist weather,
     * yuki-onna stalk overlay, conceal vignette, MusicController.
     */
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        sengokuClient.clientTick();
    }

    /**
     * Replaces ItemTooltipCallback.EVENT: appends "item.sengoku.posture_damage" for weapons
     * carrying WEAPON_POSTURE_DAMAGE or vanilla swords/axes/tridents/maces (minecraft namespace).
     */
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        sengokuClient.onItemTooltip(event);
    }

    /**
     * Replaces the colour part of the Fabric WorldRenderEvents.START fog block: warm water while
     * swimming in it (0.91, 0.96, 0.97), mist weather otherwise (0.85, 0.85, 0.85).
     */
    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        sengokuClient.onComputeFogColor(event);
    }

    /**
     * Replaces the distance part of the Fabric WorldRenderEvents.START fog block: warm water
     * 0..3 blocks, mist 4.8..32 blocks. Native equivalent of overriding
     * RenderSystem.setShaderFogStart/End; applies to the terrain fog pass.
     */
    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        sengokuClient.onRenderFog(event);
    }
}
