package com.shioh.sengoku;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shioh.sengoku.client.BlockClashParticle;
import com.shioh.sengoku.client.MistWeatherClientHandler;
import com.shioh.sengoku.client.MusicController;
import com.shioh.sengoku.client.model.*;
import com.shioh.sengoku.client.render.MistWallRenderer;
import com.shioh.sengoku.client.renderer.*;
import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.entity.YukiOnnaEntity;
import com.shioh.sengoku.init.KenseiItemReg;
import com.shioh.sengoku.init.TansuBlockReg;
import com.shioh.sengoku.network.*;
import com.shioh.sengoku.particle.*;
import com.shioh.sengoku.registry.ModDataComponents;
import com.shioh.sengoku.registry.ModEntities;
import com.shioh.sengoku.registry.ParticleRegistry;
import com.shioh.sengoku.registry.SengokuBlocks;
import com.shioh.sengoku.registry.WeaponRegistry;
import com.shioh.sengoku.struct.WeaponType;
import com.shioh.sengoku.system.MistWeatherSystem;
import com.shioh.sengoku.util.BedShapeState;
import java.awt.Color;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforgespi.language.IModInfo;
import org.joml.AxisAngle4d;
import org.joml.Quaternionf;

/**
 * Client-side logic of Sengoku Jidai, ported from Fabric 2.1.5 ({@code sengokuClient implements
 * ClientModInitializer}) to NeoForge 21.1.
 *
 * <p>The Fabric entry points were replaced as follows (the event handlers themselves live in
 * {@link com.shioh.sengoku.client.SengokuClientNeoForge} and delegate to the {@code public static}
 * methods below):
 * <ul>
 *   <li>{@code EntityModelLayerRegistry.registerModelLayer} → {@link EntityRenderersEvent.RegisterLayerDefinitions}</li>
 *   <li>{@code EntityRendererRegistry.register} → {@link EntityRenderersEvent.RegisterRenderers}</li>
 *   <li>{@code ParticleFactoryRegistry} → {@link RegisterParticleProvidersEvent}</li>
 *   <li>{@code ColorProviderRegistry.BLOCK} → {@link RegisterColorHandlersEvent.Block}</li>
 *   <li>{@code HudRenderCallback.EVENT} → {@link RegisterGuiLayersEvent} (above all layers)</li>
 *   <li>{@code ClientTickEvents.END_CLIENT_TICK} → {@link ClientTickEvent.Post}</li>
 *   <li>{@code ItemTooltipCallback.EVENT} → {@link ItemTooltipEvent}</li>
 *   <li>{@code WorldRenderEvents.START} fog → {@link ViewportEvent.ComputeFogColor} + {@link ViewportEvent.RenderFog}</li>
 *   <li>{@code ClientPlayNetworking.registerGlobalReceiver} → one {@link ClientPayloadBridge} dispatcher</li>
 *   <li>{@code ResourceManagerHelper} reload listener → {@link RegisterClientReloadListenersEvent}</li>
 *   <li>built-in resource packs → {@link AddPackFindersEvent}</li>
 * </ul>
 *
 * <p>Kept API used outside this class: {@link #isWarmWaterAt(Level, BlockPos)},
 * {@link #invalidateWarmWaterCache()}, {@link #getWarmWaterColor()}, {@link #getWarmWaterOpacity()},
 * {@link #isPlayerInWarmWater()} (FluidRendererMixin, ModMenuIntegration, ModMenuIntegrationAlt).
 */
@OnlyIn(Dist.CLIENT)
public class sengokuClient {
    private static final ResourceLocation BLOCKING = ResourceLocation.withDefaultNamespace("blocking");
    // Unused in the Fabric original as well; kept for parity.
    private static final ResourceLocation YUKI_ONNA_VIGNETTE = ResourceLocation.withDefaultNamespace("textures/misc/vignette.png");
    private static final ResourceLocation STEALTH_VIGNETTE = Constants.ID("textures/misc/stealth_vignette.png");
    private static boolean stealthVignetteLogged = false;
    private static float yukiOnnaStalkOverlayStrength = 0.0F;
    private static boolean yukiOnnaStalkActive = false;
    private static float concealVignetteStrength = 0.0F;
    private static boolean concealVignetteActive = false;
    private static float playerPoiseCurrent = 0.0F;
    private static float playerPoiseMax = 20.0F;
    private static final List<String> DEBUG_LINES = new ArrayList<>();
    private static boolean DEBUG_ENABLED = false;
    private static final boolean SHOW_POISE_WHEN_DAMAGED_ONLY = true;
    private static final int MAGMA_DETECTION_RADIUS = 3;
    private static boolean isPlayerInWarmWater = false;
    private static int warmWaterCheckCooldown = 0;
    private static volatile Set<Long> warmWaterSurfaceCache = Collections.emptySet();
    private static BlockPos warmWaterCacheCenter = null;
    private static int warmWaterCacheCountdown = 0;
    private static final int WARM_WATER_CACHE_REFRESH_TICKS = 40;
    private static final int WARM_WATER_CACHE_INVALIDATE_SQ = 256;

    /** Keys of the HUD layers registered above all vanilla layers (formerly HudRenderCallback registrations). */
    public static final ResourceLocation DEBUG_OVERLAY_LAYER = Constants.ID("debug_overlay");
    public static final ResourceLocation YUKI_ONNA_STALK_LAYER = Constants.ID("yuki_onna_stalk_overlay");
    public static final ResourceLocation CONCEAL_LAYER = Constants.ID("conceal_overlay");
    public static final ResourceLocation POISE_METER_LAYER = Constants.ID("poise_meter");

    private sengokuClient() {
    }

    // ----------------------------------------------------------------------------------------
    // Client setup (called from FMLClientSetupEvent on the client main thread)
    // ----------------------------------------------------------------------------------------

    /**
     * Non-registry client initialisation: installs the S2C payload dispatcher and registers the
     * vanilla "blocking" item model property. Registry-driven things (renderers, layers, particles,
     * colours, HUD, reload listeners, resource packs, ticks, tooltips, fog) are registered through
     * {@code @SubscribeEvent} methods in {@code SengokuClientNeoForge}.
     */
    public static void clientSetup() {
        installPayloadHandler();
        registerBlockingProperties();
        registerBlockRenderLayers();
    }

    /**
     * NeoForge replacement for the Fabric BlockRenderLayerMap reflection block in the original.
     * Crop/reeds/shide/fishing-net blocks render in cutout; plain/checkered/paly shoji frames in
     * translucent (covered frames keep the default solid layer, exactly as before).
     */
    private static void registerBlockRenderLayers() {
        ItemBlockRenderTypes.setRenderLayer(TansuBlockReg.TEA_CROP, RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(TansuBlockReg.RICE_CROP, RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(TansuBlockReg.RAMIE_CROP, RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(TansuBlockReg.FISHING_NET, RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(SengokuBlocks.PALE_REEDS_BLOCK, RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(SengokuBlocks.DARK_REEDS_BLOCK, RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(SengokuBlocks.SHIDE, RenderType.cutout());
        for (java.util.Map.Entry<String, net.minecraft.world.level.block.Block> entry : SengokuBlocks.SHOJI_FRAMES.entrySet()) {
            String key = entry.getKey();
            boolean isFrame = key.endsWith("_shoji_frame")
                || key.endsWith("_checkered_shoji_frame")
                || key.endsWith("_paly_shoji_frame");
            boolean isCovered = key.endsWith("_covered_shoji_frame");
            if (isFrame && !isCovered && entry.getValue() != null) {
                ItemBlockRenderTypes.setRenderLayer(entry.getValue(), RenderType.translucent());
            }
        }
    }

    // ----------------------------------------------------------------------------------------
    // S2C payloads: single dispatcher installed into the common ClientPayloadBridge (done once)
    // ----------------------------------------------------------------------------------------

    /**
     * Installs the client handler for all 18 S2C payloads registered by {@code SengokuNetwork}.
     * The payload types are NOT registered here (NeoForge requires one shared registration in
     * {@code RegisterPayloadHandlersEvent}); this only mirrors the 17
     * {@code ClientPlayNetworking.registerGlobalReceiver(...)} callbacks of the Fabric original
     * plus an explicit no-op for {@code StealthCooldownPayload}, which the original declared but
     * never handled.
     */
    public static void installPayloadHandler() {
        ClientPayloadBridge.setHandler((payload, context) -> {
            Minecraft client = Minecraft.getInstance();
            // Order mirrors the original registrations: Village, Castle, Raid, YukiOnna, Shinobi,
            // ShinobiLord, Warlord, CastleCombat, CombatBasic, CombatYomi, CombatRyugu,
            // Tatarigami, Patrol, WarmWaterConfig, PlayerPoise, DebugToggle, DebugData.
            if (payload instanceof VillageMusicPayload p) {
                boolean flag = p.inside();
                client.execute(() -> MusicController.setVillageStructureFlag(flag));
            } else if (payload instanceof CastleMusicPayload p) {
                boolean flag = p.inside();
                client.execute(() -> MusicController.setCastleStructureFlag(flag));
            } else if (payload instanceof RaidMusicPayload p) {
                int state = p.state();
                client.execute(() -> MusicController.setRaidState(state));
            } else if (payload instanceof YukiOnnaMusicPayload p) {
                boolean flag = p.active();
                client.execute(() -> MusicController.setYukiOnnaServerActive(flag));
            } else if (payload instanceof ShinobiMusicPayload p) {
                boolean flag = p.active();
                client.execute(() -> MusicController.setShinobiServerActive(flag));
            } else if (payload instanceof ShinobiLordMusicPayload p) {
                int phase = p.phase();
                client.execute(() -> MusicController.setShinobiLordServerPhase(phase));
            } else if (payload instanceof WarlordMusicPayload p) {
                int phase = p.phase();
                client.execute(() -> MusicController.setWarlordServerPhase(phase));
            } else if (payload instanceof CastleCombatMusicPayload p) {
                boolean flag = p.active();
                client.execute(() -> MusicController.setCastleCombatServerActive(flag));
            } else if (payload instanceof CombatBasicMusicPayload p) {
                boolean flag = p.active();
                client.execute(() -> MusicController.setCombatBasicServerActive(flag));
            } else if (payload instanceof CombatYomiMusicPayload p) {
                boolean flag = p.active();
                client.execute(() -> MusicController.setCombatYomiServerActive(flag));
            } else if (payload instanceof CombatRyuguMusicPayload p) {
                boolean flag = p.active();
                client.execute(() -> MusicController.setCombatRyuguServerActive(flag));
            } else if (payload instanceof TatarigamiMusicPayload p) {
                boolean flag = p.active();
                client.execute(() -> MusicController.setTatarigamiServerActive(flag));
            } else if (payload instanceof PatrolMusicPayload p) {
                boolean flag = p.active();
                client.execute(() -> MusicController.setPatrolServerActive(flag));
            } else if (payload instanceof WarmWaterConfigPayload p) {
                boolean enabled = p.enabled();
                client.execute(() -> {
                    try {
                        SengokuConfig.getInstance().warmWaterEnabled = enabled;
                    } catch (Throwable ignored) {
                    }
                });
            } else if (payload instanceof PlayerPoisePayload p) {
                client.execute(() -> {
                    playerPoiseCurrent = Math.max(0.0F, p.current());
                    playerPoiseMax = Math.max(0.001F, p.max());
                });
            } else if (payload instanceof DebugTogglePayload p) {
                client.execute(() -> DEBUG_ENABLED = p.enabled());
            } else if (payload instanceof DebugDataPayload p) {
                client.execute(() -> {
                    synchronized (DEBUG_LINES) {
                        DEBUG_LINES.clear();
                        DEBUG_LINES.addAll(p.lines());
                    }
                });
            } else if (payload instanceof StealthCooldownPayload) {
                // Declared/registered for completeness; the Fabric original never handled it either.
            }
        });
    }

    // ----------------------------------------------------------------------------------------
    // Entity model layers (32, same order/registrations as the Fabric original; Ronin uses
    // WarlordModel's layer definition like the original does)
    // ----------------------------------------------------------------------------------------

    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(KunaiModel.LAYER_LOCATION, KunaiModel::createBodyLayer);
        event.registerLayerDefinition(MacaqueModel.LAYER_LOCATION, MacaqueModel::createBodyLayer);
        event.registerLayerDefinition(YukiOnnaModel.LAYER_LOCATION, YukiOnnaModel::createBodyLayer);
        event.registerLayerDefinition(OnikumaModel.LAYER_LOCATION, OnikumaModel::createBodyLayer);
        event.registerLayerDefinition(SarugamiModel.LAYER_LOCATION, SarugamiModel::createBodyLayer);
        event.registerLayerDefinition(HitotsumeNyudoModel.LAYER_LOCATION, HitotsumeNyudoModel::createBodyLayer);
        event.registerLayerDefinition(UmiNyoboModel.LAYER_LOCATION, UmiNyoboModel::createBodyLayer);
        event.registerLayerDefinition(UmiInuModel.LAYER_LOCATION, UmiInuModel::createBodyLayer);
        event.registerLayerDefinition(IkuchiModel.LAYER_LOCATION, IkuchiModel::createBodyLayer);
        event.registerLayerDefinition(IkuchiPartModel.LAYER_LOCATION, IkuchiPartModel::createBodyLayer);
        event.registerLayerDefinition(IkuchiEndModel.LAYER_LOCATION, IkuchiEndModel::createBodyLayer);
        event.registerLayerDefinition(OmukadeModel.LAYER_LOCATION, OmukadeModel::createBodyLayer);
        event.registerLayerDefinition(OmukadePartModel.LAYER_LOCATION, OmukadePartModel::createBodyLayer);
        event.registerLayerDefinition(OmukadeEndModel.LAYER_LOCATION, OmukadeEndModel::createBodyLayer);
        event.registerLayerDefinition(DragonPartModel.LAYER_LOCATION, DragonPartModel::createBodyLayer);
        event.registerLayerDefinition(DragonHeadModel.LAYER_LOCATION, DragonHeadModel::createBodyLayer);
        event.registerLayerDefinition(DragonPartThinModel.LAYER_LOCATION, DragonPartThinModel::createBodyLayer);
        event.registerLayerDefinition(DragonPartEndModel.LAYER_LOCATION, DragonPartEndModel::createBodyLayer);
        event.registerLayerDefinition(DragonNeckModel.LAYER_LOCATION, DragonNeckModel::createBodyLayer);
        event.registerLayerDefinition(DragonArmsModel.LAYER_LOCATION, DragonArmsModel::createBodyLayer);
        event.registerLayerDefinition(DragonTailModel.LAYER_LOCATION, DragonTailModel::createBodyLayer);
        event.registerLayerDefinition(WarlordModel.LAYER_LOCATION, WarlordModel::createBodyLayer);
        event.registerLayerDefinition(RoninModel.LAYER_LOCATION, WarlordModel::createBodyLayer);
        event.registerLayerDefinition(GoryoModel.LAYER_LOCATION, GoryoModel::createBodyLayer);
        event.registerLayerDefinition(SamuraiModel.LAYER_LOCATION, SamuraiModel::createBodyLayer);
        event.registerLayerDefinition(UmiBozuModel.LAYER_LOCATION, UmiBozuModel::createBodyLayer);
        event.registerLayerDefinition(KojinModel.LAYER_LOCATION, KojinModel::createBodyLayer);
        event.registerLayerDefinition(NingyoModel.LAYER_LOCATION, NingyoModel::createBodyLayer);
        event.registerLayerDefinition(AkugyoModel.LAYER_LOCATION, AkugyoModel::createBodyLayer);
        event.registerLayerDefinition(OniBruteModel.LAYER_LOCATION, OniBruteModel::createBodyLayer);
        event.registerLayerDefinition(RedCrownedCraneModel.LAYER_LOCATION, RedCrownedCraneModel::createBodyLayer);
        event.registerLayerDefinition(MaikubiModel.LAYER_LOCATION, MaikubiModel::createBodyLayer);
    }

    // ----------------------------------------------------------------------------------------
    // Entity renderers (46; one per registered ModEntities constant, same as the Fabric original)
    // ----------------------------------------------------------------------------------------

    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.KUNAI, KunaiRenderer::new);
        event.registerEntityRenderer(ModEntities.IKUCHI, IkuchiRenderer::new);
        event.registerEntityRenderer(ModEntities.IKUCHI_PART, IkuchiPartRenderer::new);
        event.registerEntityRenderer(ModEntities.IKUCHI_END, IkuchiEndRenderer::new);
        event.registerEntityRenderer(ModEntities.UMI_BOZU, UmiBozuRenderer::new);
        event.registerEntityRenderer(ModEntities.BANDIT, BanditRenderer::new);
        event.registerEntityRenderer(ModEntities.RONIN, RoninRenderer::new);
        event.registerEntityRenderer(ModEntities.GORYO, GoryoRenderer::new);
        event.registerEntityRenderer(ModEntities.SHIRYO, ShiryoRenderer::new);
        event.registerEntityRenderer(ModEntities.UMI_NYOBO, UmiNyoboRenderer::new);
        event.registerEntityRenderer(ModEntities.UMI_INU, UmiInuRenderer::new);
        event.registerEntityRenderer(ModEntities.MAIKUBI, MaikubiRenderer::new);
        event.registerEntityRenderer(ModEntities.WARLORD, WarlordRenderer::new);
        event.registerEntityRenderer(ModEntities.SHINOBI_LORD, ShinobiLordRenderer::new);
        event.registerEntityRenderer(ModEntities.YUKI_ONNA, YukiOnnaRenderer::new);
        event.registerEntityRenderer(ModEntities.KOBAYAKAWA_ASHIGARU, KobayakawaAshigaruRenderer::new);
        event.registerEntityRenderer(ModEntities.KOBAYAKAWA_SAMURAI, KobayakawaSamuraiRenderer::new);
        event.registerEntityRenderer(ModEntities.KOBAYAKAWA_SOHEI, KobayakawaSoheiRenderer::new);
        event.registerEntityRenderer(ModEntities.TAKEDA_ASHIGARU, TakedaAshigaruRenderer::new);
        event.registerEntityRenderer(ModEntities.TAKEDA_SAMURAI, TakedaSamuraiRenderer::new);
        event.registerEntityRenderer(ModEntities.TAKEDA_SOHEI, TakedaSoheiRenderer::new);
        event.registerEntityRenderer(ModEntities.SATOMI_ASHIGARU, SatomiAshigaruRenderer::new);
        event.registerEntityRenderer(ModEntities.SATOMI_SAMURAI, SatomiSamuraiRenderer::new);
        event.registerEntityRenderer(ModEntities.SATOMI_SOHEI, SatomiSoheiRenderer::new);
        event.registerEntityRenderer(ModEntities.ONIKUMA, OnikumaRenderer::new);
        event.registerEntityRenderer(ModEntities.GAKI, GakiRenderer::new);
        event.registerEntityRenderer(ModEntities.KOJIN, KojinRenderer::new);
        event.registerEntityRenderer(ModEntities.NINGYO, NingyoRenderer::new);
        event.registerEntityRenderer(ModEntities.KAMIIKE_HIME, KamiikeHimeRenderer::new);
        event.registerEntityRenderer(ModEntities.AKUGYO, AkugyoRenderer::new);
        event.registerEntityRenderer(ModEntities.ONI_BRUTE, OniBruteRenderer::new);
        event.registerEntityRenderer(ModEntities.SARUGAMI, SarugamiRenderer::new);
        event.registerEntityRenderer(ModEntities.HITOTSUME_NYUDO, HitotsumeNyudoRenderer::new);
        event.registerEntityRenderer(ModEntities.RED_CROWNED_CRANE, RedCrownedCraneRenderer::new);
        event.registerEntityRenderer(ModEntities.MACAQUE, MacaqueRenderer::new);
        event.registerEntityRenderer(ModEntities.CROW, CrowRenderer::new);
        event.registerEntityRenderer(ModEntities.OMUKADE, OmukadeRenderer::new);
        event.registerEntityRenderer(ModEntities.OMUKADE_PART, OmukadePartRenderer::new);
        event.registerEntityRenderer(ModEntities.OMUKADE_END, OmukadeEndRenderer::new);
        event.registerEntityRenderer(ModEntities.DRAGON_PART, DragonPartRenderer::new);
        event.registerEntityRenderer(ModEntities.DRAGON_HEAD, DragonHeadRenderer::new);
        event.registerEntityRenderer(ModEntities.DRAGON_PART_THIN, DragonPartThinRenderer::new);
        event.registerEntityRenderer(ModEntities.DRAGON_PART_END, DragonPartEndRenderer::new);
        event.registerEntityRenderer(ModEntities.DRAGON_NECK, DragonNeckRenderer::new);
        event.registerEntityRenderer(ModEntities.DRAGON_ARMS, DragonArmsRenderer::new);
        event.registerEntityRenderer(ModEntities.DRAGON_TAIL, DragonTailRenderer::new);
    }

    // ----------------------------------------------------------------------------------------
    // Particle providers (16 explicit registrations). FOG_MIST, MistWallRenderer and the
    // Butterfly/Firefly spawners are owned by the client-env port (auto-subscribed there); their
    // legacy register hooks are still invoked here as harmless no-ops, like the original calls.
    // ----------------------------------------------------------------------------------------

    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ParticleRegistry.POSTURE_SPARK, sengokuClient.SparkParticleProvider::new);
        event.registerSpriteSet(ParticleRegistry.BLOCK_PARTICLE, BlockClashParticle.Provider::new);
        MistWallRenderer.register();
        event.registerSpriteSet(ParticleRegistry.FOG, sengokuClient.FogParticleProvider::new);
        MistWeatherClientHandler.registerParticleFactory();
        event.registerSpriteSet(ParticleRegistry.FOG_FLAT, sengokuClient.FogFlatParticleProvider::new);
        event.registerSpriteSet(ModParticles.MUSKET_SMOKE, MusketSmokeParticle.Provider::new);

        try {
            event.registerSpriteSet(ModParticles.DRAGON_SPLASH, DragonSplashParticle.Provider::new);
            Constants.LOG.info("Registered DRAGON_SPLASH particle factory");
        } catch (Throwable ignored) {
        }

        event.registerSpriteSet(ModParticles.GUNFIRE_FLASH, GunfireFlashParticle.Provider::new);
        event.registerSpriteSet(ParticleRegistry.BLOOD_PARTICLE, BloodParticle.Provider::new);

        try {
            event.registerSpriteSet(ParticleRegistry.DETECTION_PARTICLE, sengokuClient.DetectionParticle.Provider::new);
        } catch (Throwable ignored) {
        }

        event.registerSpriteSet(ParticleRegistry.FLOWING_LEAVES, FlowingLeavesParticle.Provider::new);
        event.registerSpriteSet(ParticleRegistry.BUTTERFLY_YELLOW, ButterflyParticle.Provider::new);
        event.registerSpriteSet(ParticleRegistry.MOTH, ButterflyParticle.Provider::new);
        event.registerSpriteSet(ParticleRegistry.BUTTERFLY_ORANGE, ButterflyParticle.Provider::new);
        event.registerSpriteSet(ParticleRegistry.BUTTERFLY_BLACK, ButterflyParticle.Provider::new);
        event.registerSpriteSet(ParticleRegistry.BUTTERFLY_BLUE, ButterflyParticle.Provider::new);
        event.registerSpriteSet(ParticleRegistry.FIREFLY, FireflyParticle.Provider::new);
        FireflyParticleSpawner.init();
        ButterflyParticleSpawner.init();
    }

    // ----------------------------------------------------------------------------------------
    // Block colour handlers: warm water next to magma
    // ----------------------------------------------------------------------------------------

    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, view, pos, tintIndex) -> {
            if (view != null && pos != null) {
                try {
                    if (view instanceof Level lvl && isNearMagmaBlock(lvl, pos)) {
                        return getWarmWaterColor();
                    }

                    return BiomeColors.getAverageWaterColor(view, pos);
                } catch (Throwable ignored) {
                }
            }

            return 4159204;
        }, Blocks.WATER);
    }

    // ----------------------------------------------------------------------------------------
    // HUD layers (formerly HudRenderCallback.EVENT): debug overlay, yuki-onna stalk vignette,
    // conceal vignette, poise meter. All above every vanilla layer, in the original order.
    // ----------------------------------------------------------------------------------------

    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(DEBUG_OVERLAY_LAYER, (guiGraphics, deltaTracker) -> renderDebugOverlay(guiGraphics));
        event.registerAboveAll(YUKI_ONNA_STALK_LAYER, (guiGraphics, deltaTracker) -> renderYukiOnnaStalkOverlay(guiGraphics));
        event.registerAboveAll(CONCEAL_LAYER, (guiGraphics, deltaTracker) -> renderConcealOverlay(guiGraphics));
        event.registerAboveAll(POISE_METER_LAYER, (guiGraphics, deltaTracker) -> renderPoiseMeter(guiGraphics));
    }

    private static void renderDebugOverlay(GuiGraphics guiGraphics) {
        if (DEBUG_ENABLED) {
            Minecraft mc = Minecraft.getInstance();
            int left = 14;
            int maxWidth = mc.getWindow().getGuiScaledWidth() - left - 8;
            int y = 10;
            synchronized (DEBUG_LINES) {
                for (String s : DEBUG_LINES) {
                    for (FormattedCharSequence line : mc.font.split(Component.literal(s), maxWidth)) {
                        guiGraphics.drawString(mc.font, line, left, y, 16777215);
                        y += 9 + 2;
                    }
                }
            }

            String musicCategory = MusicController.getCurrentMusicCategoryLabel();
            guiGraphics.drawString(mc.font, "Music: " + musicCategory, 10, y, 16777215);
        }
    }

    // ----------------------------------------------------------------------------------------
    // Item tooltips: weapon posture damage (formerly ItemTooltipCallback.EVENT)
    // ----------------------------------------------------------------------------------------

    public static void onItemTooltip(ItemTooltipEvent event) {
        // Delegate to a method with the same name/signature as the lambda generated by the Fabric
        // original, so sjw_client's SengokuPostureTooltipMixin (@ModifyArg on the translatable call)
        // has its target and can replace the displayed posture damage with its real per-hit value.
        lambda$registerWeaponPostureTooltips$0(event.getItemStack(), event.getContext(), event.getFlags(), event.getToolTip());
    }

    private static void lambda$registerWeaponPostureTooltips$0(ItemStack stack, Item.TooltipContext context, TooltipFlag type, List<Component> tooltip) {
        int postureDamage = 0;
        Integer componentValue = stack.get(ModDataComponents.WEAPON_POSTURE_DAMAGE);
        if (componentValue != null && componentValue > 0) {
            postureDamage = componentValue;
        } else if (stack.getItem() instanceof SwordItem
            || stack.getItem() instanceof AxeItem
            || stack.getItem() instanceof TridentItem
            || stack.getItem() instanceof MaceItem) {
            String namespace = BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace();
            if ("minecraft".equals(namespace)) {
                postureDamage = getVanillaWeaponPostureDamage(stack);
            }
        }

        if (postureDamage > 0) {
            tooltip.add(Component.translatable("item.sengoku.posture_damage", new Object[]{postureDamage}).withStyle(ChatFormatting.GREEN));
        }
    }

    private static int getVanillaWeaponPostureDamage(ItemStack stack) {
        if (stack.getItem() instanceof TridentItem) {
            return 34;
        }

        if (stack.getItem() instanceof MaceItem) {
            return 58;
        }

        if (stack.getItem() instanceof TieredItem tieredItem) {
            int base = getTierBasePosture(tieredItem.getTier());
            if (base <= 0) {
                return 0;
            } else {
                return stack.getItem() instanceof AxeItem ? base + 6 : base;
            }
        } else {
            return 0;
        }
    }

    private static int getTierBasePosture(Tier tier) {
        if (tier == Tiers.WOOD || tier == Tiers.GOLD) {
            return 12;
        } else if (tier == Tiers.STONE) {
            return 18;
        } else if (tier == Tiers.IRON) {
            return 24;
        } else if (tier == Tiers.DIAMOND) {
            return 30;
        } else {
            return tier == Tiers.NETHERITE ? 36 : 0;
        }
    }

    // ----------------------------------------------------------------------------------------
    // Client tick (formerly ClientTickEvents.END_CLIENT_TICK)
    // ----------------------------------------------------------------------------------------

    public static void clientTick() {
        warmWaterClientTick();
        MistWeatherClientHandler.clientTick();
        yukiOnnaStalkClientTick();
        concealClientTick();
        MusicController.clientTick();
    }

    // ----------------------------------------------------------------------------------------
    // Fog (formerly WorldRenderEvents.START setting RenderSystem fog start/end/colour).
    // In 1.21.1 vanilla recomputes fog in FogRenderer.setupFog AFTER Fabric's START event, so the
    // old hook was overwritten; NeoForge's ViewportEvent hooks are the native equivalent:
    // ComputeFogColor changes the fog colour and a cancelled RenderFog applies the distances.
    // ----------------------------------------------------------------------------------------

    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) {
            return;
        }
        if (p.isInWater() && isPlayerInWarmWater()) {
            event.setRed(0.91F);
            event.setGreen(0.96F);
            event.setBlue(0.97F);
        } else if (MistWeatherSystem.isMisty(p.level())) {
            event.setRed(0.85F);
            event.setGreen(0.85F);
            event.setBlue(0.85F);
        }
    }

    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) {
            return;
        }
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) {
            return;
        }
        if (p.isInWater() && isPlayerInWarmWater()) {
            event.setNearPlaneDistance(0.0F);
            event.setFarPlaneDistance(3.0F);
            event.setCanceled(true);
        } else if (MistWeatherSystem.isMisty(p.level())) {
            float end = 32.0F;
            event.setNearPlaneDistance(end * 0.15F);
            event.setFarPlaneDistance(end);
            event.setCanceled(true);
        }
    }

    // ----------------------------------------------------------------------------------------
    // Resource reload listener (formerly Fabric IdentifiableResourceReloadListener registered on
    // PackType.CLIENT_RESOURCES): after any client resource reload, beds must be re-shaped.
    // ----------------------------------------------------------------------------------------

    private static final PreparableReloadListener BED_SHAPE_RELOAD_LISTENER = new PreparableReloadListener() {
        @Override
        public CompletableFuture<Void> reload(
            PreparationBarrier preparationBarrier,
            ResourceManager resourceManager,
            ProfilerFiller preparationsProfiler,
            ProfilerFiller reloadProfiler,
            Executor backgroundExecutor,
            Executor gameExecutor
        ) {
            return CompletableFuture.runAsync(() -> {}, backgroundExecutor)
                .thenCompose(preparationBarrier::wait)
                .thenRunAsync(() -> BedShapeState.needsToBeChecked = true, gameExecutor);
        }

        @Override
        public String getName() {
            return Constants.ID("resource_reload_listener").toString();
        }
    };

    public static void registerClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(BED_SHAPE_RELOAD_LISTENER);
    }

    // ----------------------------------------------------------------------------------------
    // Built-in resource packs (formerly ResourceManagerHelper.registerBuiltinResourcePack).
    // The 2.1.5 jar ships five optional packs under resources/resourcepacks/; the other three
    // names referenced by the original code (enhanced-beds-lighting-fix,
    // more-pillowed-bed-variants, more-pillowed-connected-bed-variants) are not present in the
    // 2.1.5 reference jar, so there is nothing to register for them.
    // ----------------------------------------------------------------------------------------

    public static void registerBuiltinResourcePacks(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        addBuiltinResourcePack(event, "for_sodium_users", Component.literal("For Sodium Users"), false);
        addBuiltinResourcePack(event, "sengoku_optimizer", Component.literal("Optimized Leaves"), false);
        addBuiltinResourcePack(event, "sengoku_old_leaf_color", Component.literal("Pre 2.1.5 Leaf Colors"), false);
        addBuiltinResourcePack(event, "sengoku_glowing_ore", Component.literal("Glowing Ore"), false);
        addBuiltinResourcePack(event, "sengoku_msg_alert_sound", Component.literal("MSG Alert Sound (For Fun)"), false);
    }

    private static void addBuiltinResourcePack(AddPackFindersEvent event, String path, Component displayName, boolean alwaysActive) {
        try {
            IModInfo modInfo = ModList.get().getModContainerById(Constants.MOD_ID).map(container -> container.getModInfo()).orElse(null);
            if (modInfo == null) {
                return;
            }
            Path packPath = modInfo.getOwningFile().getFile().findResource("resourcepacks", path);
            if (!Files.isRegularFile(packPath.resolve("pack.mcmeta"))) {
                Constants.LOG.warn("[Sengoku] Built-in resource pack '{}' not found at {}; skipping", path, packPath);
                return;
            }
            event.addPackFinders(
                Constants.ID("resourcepacks/" + path),
                PackType.CLIENT_RESOURCES,
                displayName,
                PackSource.BUILT_IN,
                alwaysActive,
                Pack.Position.TOP
            );
        } catch (Throwable t) {
            Constants.LOG.warn("[Sengoku] Failed to register built-in resource pack '{}'", path, t);
        }
    }

    // ----------------------------------------------------------------------------------------
    // "blocking" item model property (vanilla ItemProperties; unchanged from the original)
    // ----------------------------------------------------------------------------------------

    public static void registerBlockingProperties() {
        registerBlocking(Items.DIAMOND_SWORD);
        registerBlocking(Items.NETHERITE_SWORD);
        registerBlocking(Items.STONE_SWORD);
        registerBlocking(Items.WOODEN_SWORD);
        registerBlocking(Items.IRON_SWORD);
        registerBlocking(Items.GOLDEN_SWORD);
        registerBlocking(Items.MACE);
        registerBlocking(Items.DIAMOND_AXE);
        registerBlocking(Items.NETHERITE_AXE);
        registerBlocking(Items.STONE_AXE);
        registerBlocking(Items.WOODEN_AXE);
        registerBlocking(Items.IRON_AXE);
        registerBlocking(Items.GOLDEN_AXE);
        registerBlocking(Items.DIAMOND_HOE);
        registerBlocking(Items.NETHERITE_HOE);
        registerBlocking(Items.STONE_HOE);
        registerBlocking(Items.WOODEN_HOE);
        registerBlocking(Items.IRON_HOE);
        registerBlocking(Items.GOLDEN_HOE);

        for (Item odachi : WeaponRegistry.getItemsByType(WeaponType.ODACHI)) {
            registerBlocking(odachi);
        }

        for (Item yari : WeaponRegistry.getItemsByType(WeaponType.YARI)) {
            registerBlocking(yari);
        }

        for (Item naginata : WeaponRegistry.getItemsByType(WeaponType.NAGINATA)) {
            registerBlocking(naginata);
        }

        for (Item tanto : WeaponRegistry.getItemsByType(WeaponType.TANTO)) {
            registerBlocking(tanto);
        }

        for (Item kanabo : WeaponRegistry.getItemsByType(WeaponType.KANABO)) {
            registerBlocking(kanabo);
        }

        for (Item tetsubo : WeaponRegistry.getItemsByType(WeaponType.TETSUBO)) {
            registerBlocking(tetsubo);
        }

        registerBlocking(KenseiItemReg.BLADE_OF_THE_KENSEI);
        registerBlocking(KenseiItemReg.NETHERITE_BLADE_OF_THE_KENSEI);
        registerBlocking(KenseiItemReg.SPLITTING_AXE_OF_KINTARO);
        registerBlocking(KenseiItemReg.NETHERITE_SPLITTING_AXE_OF_KINTARO);
        registerBlocking(KenseiItemReg.NAGINATA_OF_THE_NOBUSHI);
        registerBlocking(KenseiItemReg.NETHERITE_NAGINATA_OF_THE_NOBUSHI);
        registerBlocking(KenseiItemReg.KANABO_OF_OTAKEMARU);
        registerBlocking(KenseiItemReg.NETHERITE_KANABO_OF_OTAKEMARU);
        registerBlocking(KenseiItemReg.TETSUBO_OF_THE_HATAMOTO);
        registerBlocking(KenseiItemReg.NETHERITE_TETSUBO_OF_THE_HATAMOTO);
        registerBlocking(KenseiItemReg.ODACHI_OF_THE_SHUGODAI);
        registerBlocking(KenseiItemReg.NETHERITE_ODACHI_OF_THE_SHUGODAI);
        registerBlocking(KenseiItemReg.YARI_OF_THE_TAISHO);
        registerBlocking(KenseiItemReg.NETHERITE_YARI_OF_THE_TAISHO);
        registerBlocking(KenseiItemReg.TANTO_OF_TAMATORI_HIME);
        registerBlocking(KenseiItemReg.NETHERITE_TANTO_OF_TAMATORI_HIME);
    }

    private static void registerBlocking(Item item) {
        if (item == null) {
            // Registration order: Kensei items are assigned by their DeferredRegister suppliers
            // during RegisterEvent, which has completed before FMLClientSetupEvent runs.
            Constants.LOG.warn("[Sengoku] Skipping 'blocking' item property for an unregistered item");
            return;
        }
        ItemProperties.register(
            item, BLOCKING, (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
        );
    }

    // ----------------------------------------------------------------------------------------
    // Full-screen vignette overlays
    // ----------------------------------------------------------------------------------------

    private static void renderFullScreenOverlay(GuiGraphics guiGraphics, ResourceLocation texture, float r, float g, float b, float alpha) {
        Minecraft client = Minecraft.getInstance();
        int width = client.getWindow().getGuiScaledWidth();
        int height = client.getWindow().getGuiScaledHeight();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShaderColor(r, g, b, alpha);

        try {
            if (texture.equals(STEALTH_VIGNETTE) && !stealthVignetteLogged) {
                stealthVignetteLogged = true;

                try {
                    Constants.LOG.info("[sengoku] Using STEALTH_VIGNETTE for conceal overlay");
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }

        guiGraphics.blit(texture, 0, 0, -90, 0.0F, 0.0F, width, height, width, height);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    // ----------------------------------------------------------------------------------------
    // Yuki-onna stalk overlay
    // ----------------------------------------------------------------------------------------

    private static void yukiOnnaStalkClientTick() {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        float target = 0.0F;
        if (!client.isPaused() && player != null && isPlayerBeingStalked(player)) {
            target = 1.0F;
        }

        boolean shouldBeActive = target > 0.0F;
        if (shouldBeActive && !yukiOnnaStalkActive) {
            MusicController.setYukiOnnaLocalStalk(true);
        } else if (!shouldBeActive && yukiOnnaStalkActive) {
            MusicController.setYukiOnnaLocalStalk(false);
        }

        yukiOnnaStalkActive = shouldBeActive;
        float lerpSpeed = target > yukiOnnaStalkOverlayStrength ? 0.12F : 0.08F;
        yukiOnnaStalkOverlayStrength = Mth.lerp(lerpSpeed, yukiOnnaStalkOverlayStrength, target);
        if (yukiOnnaStalkOverlayStrength < 0.01F) {
            yukiOnnaStalkOverlayStrength = 0.0F;
        }
    }

    private static boolean isPlayerBeingStalked(LocalPlayer player) {
        if (player.level() instanceof ClientLevel clientLevel) {
            UUID var7 = player.getUUID();
            double searchRadius = 96.0;

            for (YukiOnnaEntity entity : clientLevel.getEntitiesOfClass(YukiOnnaEntity.class, player.getBoundingBox().inflate(searchRadius))) {
                if (!entity.isRemoved() && entity.isCreepy() && entity.getStalkingTargetUuid().filter(var7::equals).isPresent()) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private static void renderYukiOnnaStalkOverlay(GuiGraphics guiGraphics) {
        if (!(yukiOnnaStalkOverlayStrength <= 0.001F)) {
            Minecraft client = Minecraft.getInstance();
            LocalPlayer player = client.player;
            if (player != null && !player.isSpectator() && !client.options.hideGui) {
                int width = client.getWindow().getGuiScaledWidth();
                int height = client.getWindow().getGuiScaledHeight();
                float alpha = yukiOnnaStalkOverlayStrength * 0.35F;
                renderFullScreenOverlay(guiGraphics, STEALTH_VIGNETTE, 0.92F, 0.92F, 0.92F, alpha);
            }
        }
    }

    // ----------------------------------------------------------------------------------------
    // Conceal vignette
    // ----------------------------------------------------------------------------------------

    private static void concealClientTick() {
        Minecraft client = Minecraft.getInstance();
        if (!client.isPaused()) {
            LocalPlayer player = client.player;
            if (player != null) {
                SengokuConfig cfg = SengokuConfig.getInstance();
                if (!cfg.concealmentVignetteEnabled) {
                    concealVignetteStrength = 0.0F;
                    concealVignetteActive = false;
                } else {
                    float target = 0.0F;
                    if (!player.isSpectator()) {
                        Level level = player.level();
                        BlockPos foot = player.blockPosition();
                        BlockPos head = foot.above();
                        boolean strong = false;

                        try {
                            strong = level.getBlockState(foot).is(Blocks.LILAC)
                                || level.getBlockState(head).is(Blocks.LILAC)
                                || level.getBlockState(foot).is(Blocks.PEONY)
                                || level.getBlockState(head).is(Blocks.PEONY)
                                || level.getBlockState(foot).is(Blocks.ROSE_BUSH)
                                || level.getBlockState(head).is(Blocks.ROSE_BUSH)
                                || level.getBlockState(foot).is(Blocks.SUNFLOWER)
                                || level.getBlockState(head).is(Blocks.SUNFLOWER)
                                || level.getBlockState(foot).is(Blocks.TALL_GRASS)
                                || level.getBlockState(head).is(Blocks.TALL_GRASS)
                                || level.getBlockState(foot).is(Blocks.LARGE_FERN)
                                || level.getBlockState(head).is(Blocks.LARGE_FERN);
                        } catch (Throwable ignored) {
                            strong = false;
                        }

                        if (strong) {
                            target = 1.0F;
                        } else {
                            boolean medium = false;

                            try {
                                medium = level.getBlockState(foot).is(Blocks.LILY_OF_THE_VALLEY)
                                    || level.getBlockState(head).is(Blocks.LILY_OF_THE_VALLEY)
                                    || level.getBlockState(foot).is(Blocks.BLUE_ORCHID)
                                    || level.getBlockState(head).is(Blocks.BLUE_ORCHID);
                            } catch (Throwable ignored) {
                                medium = false;
                            }

                            if (medium) {
                                target = 0.9F;
                            }
                        }
                    }

                    try {
                        if (player.isInvisible()) {
                            target = Math.max(target, 1.0F);
                        }
                    } catch (Throwable ignored) {
                    }

                    boolean shouldBeActive = target > 0.0F;
                    concealVignetteActive = shouldBeActive;
                    float lerpSpeed = target > concealVignetteStrength ? 0.12F : 0.08F;
                    concealVignetteStrength = Mth.lerp(lerpSpeed, concealVignetteStrength, target);
                    if (concealVignetteStrength < 0.01F) {
                        concealVignetteStrength = 0.0F;
                    }
                }
            }
        }
    }

    private static void renderConcealOverlay(GuiGraphics guiGraphics) {
        if (SengokuConfig.getInstance().concealmentVignetteEnabled) {
            if (!(concealVignetteStrength <= 0.001F)) {
                Minecraft client = Minecraft.getInstance();
                LocalPlayer player = client.player;
                if (player != null && !player.isSpectator() && !client.options.hideGui) {
                    int width = client.getWindow().getGuiScaledWidth();
                    int height = client.getWindow().getGuiScaledHeight();
                    float maskAlpha = concealVignetteStrength * 0.18F;
                    renderFullScreenOverlay(guiGraphics, STEALTH_VIGNETTE, 1.0F, 1.0F, 1.0F, maskAlpha);
                }
            }
        }
    }

    // ----------------------------------------------------------------------------------------
    // Poise meter
    // ----------------------------------------------------------------------------------------

    private static void renderPoiseMeter(GuiGraphics guiGraphics) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player != null && !player.isSpectator() && !client.options.hideGui) {
            float damageRatio = Mth.clamp(playerPoiseCurrent / Math.max(playerPoiseMax, 0.001F), 0.0F, 1.0F);
            float ratio = damageRatio;
            if (!(damageRatio <= 0.001F)) {
                int width = client.getWindow().getGuiScaledWidth();
                int height = client.getWindow().getGuiScaledHeight();
                int centerX = width / 2;
                int barY = height - 54;
                int barHeight = 4;
                int halfBarWidth = 44;
                int minHalfFill = 2;
                int filledHalfWidth = minHalfFill + Math.round((halfBarWidth - minHalfFill) * ratio);
                int bgColor = -1879048192;
                int fillColor = -1445387;
                int centerColor = -590849;
                guiGraphics.fill(centerX - halfBarWidth, barY, centerX + halfBarWidth + 1, barY + barHeight, bgColor);
                if (filledHalfWidth > 0) {
                    guiGraphics.fill(centerX - filledHalfWidth, barY, centerX + filledHalfWidth + 1, barY + barHeight, fillColor);
                }

                guiGraphics.fill(centerX, barY - 1, centerX + 1, barY + barHeight + 1, centerColor);
            }
        }
    }

    // ----------------------------------------------------------------------------------------
    // Warm water cache / state (unchanged logic from the Fabric original)
    // ----------------------------------------------------------------------------------------

    public static void invalidateWarmWaterCache() {
        warmWaterCacheCenter = null;
        warmWaterSurfaceCache = Collections.emptySet();
    }

    private static void warmWaterClientTick() {
        Minecraft client = Minecraft.getInstance();
        if (SengokuConfig.getInstance().warmWaterEnabled) {
            if (!client.isPaused()) {
                LocalPlayer player = client.player;
                if (player != null) {
                    if (--warmWaterCheckCooldown <= 0) {
                        warmWaterCheckCooldown = 10;
                        ClientLevel level = (ClientLevel)player.level();
                        if (level.dimension() == Level.NETHER) {
                            isPlayerInWarmWater = false;
                            invalidateWarmWaterCache();
                        } else {
                            BlockPos playerPos = player.blockPosition();
                            boolean cacheStale = warmWaterCacheCenter == null
                                || warmWaterCacheCenter.distSqr(playerPos) > 256.0
                                || --warmWaterCacheCountdown <= 0;
                            if (cacheStale) {
                                warmWaterCacheCountdown = 40;
                                refreshWarmWaterCache(level, playerPos);
                            }

                            isPlayerInWarmWater = player.isInWater() && isNearMagmaBlock(level, playerPos);
                            spawnAmbientWarmWaterParticles(level, player);
                        }
                    }
                }
            }
        }
    }

    private static void refreshWarmWaterCache(ClientLevel level, BlockPos center) {
        if (level.dimension() == Level.NETHER) {
            warmWaterSurfaceCache = Collections.emptySet();
            warmWaterCacheCenter = center.immutable();
        } else {
            Set<Long> newCache = new HashSet<>();
            int scanRadius = Math.max(16, SengokuConfig.getInstance().warmWaterParticleRadius);
            int minY = Math.max(center.getY() - 30, level.getMinBuildHeight());
            int maxY = Math.min(center.getY() + 8, level.getMaxBuildHeight() - 1);
            List<BlockPos> magmaList = new ArrayList<>();

            for (int dx = -scanRadius; dx <= scanRadius; dx += 2) {
                for (int dz = -scanRadius; dz <= scanRadius; dz += 2) {
                    for (int y = minY; y <= maxY; y++) {
                        BlockPos p = new BlockPos(center.getX() + dx, y, center.getZ() + dz);
                        if (level.isLoaded(p) && level.getBlockState(p).is(Blocks.MAGMA_BLOCK)) {
                            magmaList.add(p.immutable());
                        }
                    }
                }
            }

            int det = 4;

            for (BlockPos magma : magmaList) {
                for (int dx = -4; dx <= 4; dx++) {
                    for (int dz = -4; dz <= 4; dz++) {
                        for (int dy = -2; dy <= 8; dy++) {
                            BlockPos check = magma.offset(dx, dy, dz);
                            if (level.isLoaded(check)
                                && level.getFluidState(check).getType() == Fluids.WATER
                                && level.getFluidState(check.above()).getType() != Fluids.WATER) {
                                newCache.add(check.asLong());
                            }
                        }
                    }
                }
            }

            warmWaterSurfaceCache = Collections.unmodifiableSet(newCache);
            warmWaterCacheCenter = center.immutable();
        }
    }

    private static boolean isNearMagmaBlock(Level level, BlockPos centerPos) {
        if (level.dimension() == Level.NETHER) {
            return false;
        }

        for (int x = -3; x <= 3; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -3; z <= 3; z++) {
                    BlockPos checkPos = centerPos.offset(x, y, z);
                    if (level.getBlockState(checkPos).is(Blocks.MAGMA_BLOCK)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static boolean isWarmWaterAt(Level level, BlockPos pos) {
        if (level.dimension() == Level.NETHER) {
            return false;
        } else {
            return !isPlayerInWarmWater ? false : warmWaterSurfaceCache.contains(pos.asLong());
        }
    }

    public static int getWarmWaterColor() {
        return 15267064;
    }

    public static float getWarmWaterOpacity() {
        return 0.85F;
    }

    public static boolean isPlayerInWarmWater() {
        return isPlayerInWarmWater;
    }

    private static void spawnAmbientWarmWaterParticles(ClientLevel level, LocalPlayer player) {
        Set<Long> cache = warmWaterSurfaceCache;
        if (!cache.isEmpty()) {
            double px = player.getX();
            double pz = player.getZ();
            long[] sorted = new long[cache.size()];
            int idx = 0;

            for (long packed : cache) {
                sorted[idx++] = packed;
            }

            for (int i = 1; i < idx; i++) {
                long key = sorted[i];
                BlockPos kp = BlockPos.of(key);
                double kd = (kp.getX() + 0.5 - px) * (kp.getX() + 0.5 - px) + (kp.getZ() + 0.5 - pz) * (kp.getZ() + 0.5 - pz);

                int j;
                for (j = i - 1; j >= 0; j--) {
                    BlockPos jp = BlockPos.of(sorted[j]);
                    double jd = (jp.getX() + 0.5 - px) * (jp.getX() + 0.5 - px) + (jp.getZ() + 0.5 - pz) * (jp.getZ() + 0.5 - pz);
                    if (jd <= kd) {
                        break;
                    }

                    sorted[j + 1] = sorted[j];
                }

                sorted[j + 1] = key;
            }

            int smokeSpawned = 0;
            int fogSpawned = 0;
            int fogFlatSpawned = 0;
            int maxSmokePerTick = 8;
            int maxFogPerTick = 20;
            int maxFogFlatPerTick = 12;

            for (int i = 0; i < idx && (smokeSpawned < 8 || fogSpawned < 20 || fogFlatSpawned < 12); i++) {
                BlockPos waterPos = BlockPos.of(sorted[i]);
                int hx = waterPos.getX();
                int hz = waterPos.getZ();
                double dxw = hx + 0.5 - px;
                double dzw = hz + 0.5 - pz;
                double dist2 = dxw * dxw + dzw * dzw;
                if (smokeSpawned < 8) {
                    int selector = Math.floorMod(hx * 734287 ^ hz * 91273, 6);
                    if (selector == 0 && level.random.nextInt(4) == 0) {
                        createCampfireSmokeAtSurfaceClient(level, waterPos);
                        smokeSpawned++;
                    }
                }

                if (fogSpawned < 20) {
                    int selector = Math.floorMod(hx * 193939 ^ hz * 75353, 3);
                    if (selector == 0) {
                        createMistyFogAtSurfaceClient(level, waterPos);
                        fogSpawned++;
                    }
                }

                if (fogFlatSpawned < 12) {
                    int selector = Math.floorMod(hx * 31337 ^ hz * 17239, 4);
                    if (selector == 0) {
                        createFlatFogAtSurfaceClient(level, waterPos);
                        fogFlatSpawned++;
                    }
                }
            }
        }
    }

    private static void createCampfireSmokeAtSurfaceClient(ClientLevel level, BlockPos waterPos) {
        BlockPos surfacePos = waterPos;

        for (int y = 0; y < 64; y++) {
            BlockPos checkPos = waterPos.offset(0, y, 0);
            if (level.getFluidState(checkPos).getType() != Fluids.WATER) {
                surfacePos = checkPos.below();
                break;
            }
        }

        double sx = surfacePos.getX() + 0.5;
        double sy = surfacePos.getY() + 3.0;
        double sz = surfacePos.getZ() + 0.5;
        int segments = 3;

        for (int s = 0; s < segments; s++) {
            double py = sy + s * 0.9;
            double jx = sx + (level.random.nextDouble() - 0.5) * 0.2;
            double jz = sz + (level.random.nextDouble() - 0.5) * 0.2;
            double vx = (level.random.nextDouble() - 0.5) * 0.005;
            double vz = (level.random.nextDouble() - 0.5) * 0.005;
            double vy = 0.05 + level.random.nextDouble() * 0.05;
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, jx, py, jz, vx, vy, vz);
        }

        if (level.random.nextInt(3) == 0) {
            double baseVy = 0.015 + level.random.nextDouble() * 0.02;
            double baseJx = sx + (level.random.nextDouble() - 0.5) * 0.2;
            double baseJz = sz + (level.random.nextDouble() - 0.5) * 0.2;
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, baseJx, sy, baseJz, 0.0, baseVy, 0.0);
        }
    }

    private static void createMistyFogAtSurfaceClient(ClientLevel level, BlockPos waterPos) {
        if (SengokuConfig.getInstance().fogParticlesEnabled) {
            double x = waterPos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.8;
            double y = waterPos.getY() + 0.9;
            double z = waterPos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.8;
            BlockPos center = new BlockPos((int)Math.floor(x), (int)Math.floor(y), (int)Math.floor(z));

            try {
                boolean foundLeaves = false;

                for (int dy = -1; dy <= 3; dy++) {
                    BlockState bs = level.getBlockState(center.offset(0, dy, 0));
                    if (bs.is(BlockTags.LEAVES) || bs.getBlock() instanceof LeavesBlock) {
                        foundLeaves = true;
                        break;
                    }
                }

                if (foundLeaves) {
                    return;
                }
            } catch (Throwable ignored) {
            }

            level.addParticle(ParticleRegistry.FOG, true, x, y, z, 0.0, 0.0, 0.0);
        }
    }

    private static void createFlatFogAtSurfaceClient(ClientLevel level, BlockPos waterPos) {
        if (SengokuConfig.getInstance().fogParticlesEnabled) {
            int surfaceHeight = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, waterPos.getX(), waterPos.getZ());
            double x = waterPos.getX() + level.random.nextFloat();
            double y = surfaceHeight + level.random.nextFloat();
            double z = waterPos.getZ() + level.random.nextFloat();
            BlockPos checkPos = new BlockPos((int)Math.floor(x), (int)Math.floor(y), (int)Math.floor(z));

            try {
                BlockState bs = level.getBlockState(checkPos);
                if (bs.is(BlockTags.LEAVES) || bs.getBlock() instanceof LeavesBlock) {
                    return;
                }
            } catch (Throwable ignored) {
            }

            level.addParticle(ParticleRegistry.FOG_FLAT, true, x, y, z, 0.0, 0.0, 0.0);
        }
    }

    // ----------------------------------------------------------------------------------------
    // Inner particle classes (kept in this class exactly as in the Fabric original)
    // ----------------------------------------------------------------------------------------

    @OnlyIn(Dist.CLIENT)
    public static class DetectionParticle extends TextureSheetParticle {
        private final SpriteSet sprites;
        protected double vyField;

        protected DetectionParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteSet) {
            super(world, x, y, z, 0.0, 0.0, 0.0);
            this.sprites = spriteSet;
            this.xd = 0.0;
            this.zd = 0.0;
            this.vyField = velocityY;
            this.gravity = 0.0F;
            this.lifetime = 20;
            this.quadSize = 0.6F;
            this.setSpriteFromAge(spriteSet);
            this.rCol = 1.0F;
            this.gCol = 1.0F;
            this.bCol = 1.0F;
        }

        public void tick() {
            if (this.age++ >= this.lifetime) {
                this.remove();
            } else {
                this.xo = this.x;
                this.yo = this.y;
                this.zo = this.z;
                this.y = this.y + this.vyField;
                this.vyField *= 0.96;
                this.setSpriteFromAge(this.sprites);
            }
        }

        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_LIT;
        }

        public int getLightColor(float partialTick) {
            return 15728880;
        }

        @OnlyIn(Dist.CLIENT)
        public static class Provider implements ParticleProvider<SimpleParticleType> {
            private final SpriteSet spriteSet;

            public Provider(SpriteSet spriteSet) {
                this.spriteSet = spriteSet;
            }

            public Particle createParticle(
                SimpleParticleType type, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ
            ) {
                return new sengokuClient.DetectionParticle(world, x, y, z, 0.0, velocityY, 0.0, this.spriteSet);
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class FogFlatParticle extends TextureSheetParticle {
        private final SpriteSet sprites;
        private float targetOpacity;
        private int animTicker = 0;
        private static final int ANIM_DELAY = 6;

        protected FogFlatParticle(ClientLevel world, double x, double y, double z, SpriteSet spriteSet) {
            super(world, x, y, z, 0.0, 0.0, 0.0);
            this.sprites = spriteSet;
            this.setSpriteFromAge(spriteSet);
            this.quadSize = 4.0F + this.random.nextFloat() * 2.0F;
            this.lifetime = 300 + this.random.nextInt(200);
            this.targetOpacity = 0.4F + this.random.nextFloat() * 0.2F;
            this.alpha = 0.0F;
            BlockPos pos = BlockPos.containing(x, y, z);
            Color color = new Color(world.getBiome(pos).value().getFogColor());
            this.rCol = color.getRed() / 255.0F;
            this.gCol = color.getGreen() / 255.0F;
            this.bCol = color.getBlue() / 255.0F;
            this.roll = (float) (Math.PI / 2) * world.random.nextInt(4);
            this.oRoll = this.roll;
            this.xd = 0.0;
            this.yd = 0.0;
            this.zd = 0.0;
            this.gravity = 0.0F;
        }

        public void tick() {
            super.tick();
            this.animTicker++;
            if (this.animTicker % 6 == 0) {
                this.setSpriteFromAge(this.sprites);
            }

            int halfLife = this.lifetime / 2;
            if (this.age < halfLife) {
                this.alpha = (float)this.age / halfLife * this.targetOpacity;
            } else {
                this.alpha = (float)(this.lifetime - this.age) / halfLife * this.targetOpacity;
            }

            this.xd = 0.0;
            this.yd = 0.0;
            this.zd = 0.0;
        }

        public void render(VertexConsumer vertexConsumer, Camera camera, float partialTicks) {
            Vec3 camPos = camera.getPosition();
            float x = (float)(Mth.lerp(partialTicks, this.xo, this.x) - camPos.x());
            float y = (float)(Mth.lerp(partialTicks, this.yo, this.y) - camPos.y());
            float z = (float)(Mth.lerp(partialTicks, this.zo, this.z) - camPos.z());
            Quaternionf quaternion = new Quaternionf(new AxisAngle4d((float) (Math.PI / 2), -1.0, 0.0, 0.0));
            quaternion.rotateZ(Mth.lerp(partialTicks, this.oRoll, this.roll));
            this.renderRotatedQuad(vertexConsumer, quaternion, x, y, z, partialTicks);
        }

        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class FogFlatParticleProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteSet;

        public FogFlatParticleProvider(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        public Particle createParticle(
            SimpleParticleType type, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ
        ) {
            return new sengokuClient.FogFlatParticle(world, x, y, z, this.spriteSet);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class FogParticle extends TextureSheetParticle {
        private final SpriteSet sprites;
        private float targetOpacity;

        protected FogParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteSet) {
            super(world, x, y, z, 0.0, 0.0, 0.0);
            this.sprites = spriteSet;
            this.y = (int)y + this.random.nextFloat();
            this.gravity = -0.005F;
            this.lifetime = 100 + this.random.nextInt(60);
            float size = 3.0F + this.random.nextFloat() * 2.0F;
            this.quadSize = size;
            this.targetOpacity = 0.5F + this.random.nextFloat() * 0.2F;
            this.alpha = 0.0F;
            this.setSpriteFromAge(spriteSet);
            BlockPos pos = BlockPos.containing(x, y, z);
            Color color = new Color(world.getBiome(pos).value().getFogColor());
            this.rCol = color.getRed() / 255.0F;
            this.gCol = color.getGreen() / 255.0F;
            this.bCol = color.getBlue() / 255.0F;
            this.roll = (float) (Math.PI / 2) * world.random.nextInt(4);
            this.oRoll = this.roll;
            this.xd = (this.random.nextFloat() - 0.5F) * 0.005F;
            this.zd = (this.random.nextFloat() - 0.5F) * 0.005F;
            this.yd = 0.002F;
        }

        public void tick() {
            super.tick();
            this.setSpriteFromAge(this.sprites);
            int halfLife = this.lifetime / 2;
            if (this.age < halfLife) {
                this.alpha = (float)this.age / halfLife * this.targetOpacity;
            } else {
                this.alpha = (float)(this.lifetime - this.age) / halfLife * this.targetOpacity;
            }
        }

        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class FogParticleProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteSet;

        public FogParticleProvider(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        public Particle createParticle(
            SimpleParticleType type, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ
        ) {
            return new sengokuClient.FogParticle(world, x, y, z, velocityX, velocityY, velocityZ, this.spriteSet);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class GlowParticle extends TextureSheetParticle {
        private final SpriteSet sprites;

        protected GlowParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteSet) {
            super(world, x, y, z, velocityX, velocityY, velocityZ);
            this.sprites = spriteSet;
            this.gravity = 0.4F;
            this.lifetime = 15 + this.random.nextInt(5);
            this.scale(0.3F + this.random.nextFloat() * 0.1F);
            this.setSpriteFromAge(spriteSet);
            this.rCol = 1.0F;
            this.gCol = 0.8F + this.random.nextFloat() * 0.2F;
            this.bCol = 0.3F + this.random.nextFloat() * 0.2F;
        }

        public void tick() {
            super.tick();
        }

        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_LIT;
        }

        public int getLightColor(float partialTick) {
            return 15728880;
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class SparkParticleProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteSet;

        public SparkParticleProvider(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        public Particle createParticle(
            SimpleParticleType type, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ
        ) {
            return new sengokuClient.GlowParticle(world, x, y, z, velocityX, velocityY, velocityZ, this.spriteSet);
        }
    }
}
