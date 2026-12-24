package com.shioh.sengoku.registry;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.entity.AkugyoEntity;
import com.shioh.sengoku.entity.BanditEntity;
import com.shioh.sengoku.entity.CrowEntity;
import com.shioh.sengoku.entity.DragonArmsEntity;
import com.shioh.sengoku.entity.DragonHeadEntity;
import com.shioh.sengoku.entity.DragonNeckEntity;
import com.shioh.sengoku.entity.DragonPartEndEntity;
import com.shioh.sengoku.entity.DragonPartEntity;
import com.shioh.sengoku.entity.DragonPartThinEntity;
import com.shioh.sengoku.entity.DragonTailEntity;
import com.shioh.sengoku.entity.GakiEntity;
import com.shioh.sengoku.entity.GoryoEntity;
import com.shioh.sengoku.entity.HitotsumeNyudoEntity;
import com.shioh.sengoku.entity.IkuchiEndEntity;
import com.shioh.sengoku.entity.IkuchiEntity;
import com.shioh.sengoku.entity.IkuchiPartEntity;
import com.shioh.sengoku.entity.KamiikeHimeEntity;
import com.shioh.sengoku.entity.KobayakawaAshigaruEntity;
import com.shioh.sengoku.entity.KobayakawaSamuraiEntity;
import com.shioh.sengoku.entity.KobayakawaSoheiEntity;
import com.shioh.sengoku.entity.KojinEntity;
import com.shioh.sengoku.entity.KunaiEntity;
import com.shioh.sengoku.entity.MacaqueEntity;
import com.shioh.sengoku.entity.MaikubiEntity;
import com.shioh.sengoku.entity.NingyoEntity;
import com.shioh.sengoku.entity.OmukadeEndEntity;
import com.shioh.sengoku.entity.OmukadeEntity;
import com.shioh.sengoku.entity.OmukadePartEntity;
import com.shioh.sengoku.entity.OniBruteEntity;
import com.shioh.sengoku.entity.OnikumaEntity;
import com.shioh.sengoku.entity.RedCrownedCraneEntity;
import com.shioh.sengoku.entity.RoninEntity;
import com.shioh.sengoku.entity.SarugamiEntity;
import com.shioh.sengoku.entity.SatomiAshigaruEntity;
import com.shioh.sengoku.entity.SatomiSamuraiEntity;
import com.shioh.sengoku.entity.SatomiSoheiEntity;
import com.shioh.sengoku.entity.ShinobiLordEntity;
import com.shioh.sengoku.entity.ShiryoEntity;
import com.shioh.sengoku.entity.TakedaAshigaruEntity;
import com.shioh.sengoku.entity.TakedaSamuraiEntity;
import com.shioh.sengoku.entity.TakedaSoheiEntity;
import com.shioh.sengoku.entity.UmiBozuEntity;
import com.shioh.sengoku.entity.UmiInuEntity;
import com.shioh.sengoku.entity.UmiNyoboEntity;
import com.shioh.sengoku.entity.WarlordEntity;
import com.shioh.sengoku.entity.YukiOnnaEntity;
import com.shioh.sengoku.registry.helper.Reggie;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation;

/**
 * Entity types of the mod, ported to NeoForge deferred registration.
 *
 * <p>In the Fabric original every {@code EntityType} was built and passed to
 * {@code Registry.register(BuiltInRegistries.ENTITY_TYPE, ...)} in a static initializer. NeoForge
 * freezes the registries before mod construction, so {@link #register()} only queues one supplier per
 * entity on the mod's {@code DeferredRegister} (via {@link Reggie}); the builders run later, during
 * {@code RegisterEvent}, and assign the public fields. Entities must not be resolved before that
 * (never call {@code .get()} from the {@code @Mod} constructor). Ids, categories, dimensions, tracking
 * ranges, update intervals and fire immunity are kept 1:1 with the 2.1.5 reference (46 entries).</p>
 *
 * <p>Attributes and spawn placements are registered by the mod-bus event handlers below:</p>
 * <ul>
 *   <li>{@link EntityAttributeCreationEvent}: {@code FabricDefaultAttributeRegistry.register} for
 *       all 45 living sengoku entity types (same {@code createAttributes()} suppliers as the original);</li>
 *   <li>{@link EntityAttributeModificationEvent}: the two vanilla overrides of the original, ZOMBIE
 *       (from {@code ModEntities.register()}) and AXOLOTL (from {@code sengokuFabric.onInitialize()}).
 *       NeoForge rejects a second {@code EntityAttributeCreationEvent.put} for a vanilla type, so
 *       they are applied as attribute overrides on top of the vanilla suppliers instead;</li>
 *   <li>{@link RegisterSpawnPlacementsEvent}: replaces the original reflective
 *       {@code SpawnPlacements.register(...)} block with direct typed registrations.</li>
 * </ul>
 */
@EventBusSubscriber(modid = Constants.MOD_ID)
public class ModEntities {
    public static EntityType<KunaiEntity> KUNAI;
    public static EntityType<BanditEntity> BANDIT;
    public static EntityType<RoninEntity> RONIN;
    public static EntityType<GoryoEntity> GORYO;
    public static EntityType<ShiryoEntity> SHIRYO;
    public static EntityType<UmiNyoboEntity> UMI_NYOBO;
    public static EntityType<OniBruteEntity> ONI_BRUTE;
    public static EntityType<MaikubiEntity> MAIKUBI;
    public static EntityType<WarlordEntity> WARLORD;
    public static EntityType<ShinobiLordEntity> SHINOBI_LORD;
    public static EntityType<KobayakawaAshigaruEntity> KOBAYAKAWA_ASHIGARU;
    public static EntityType<KobayakawaSamuraiEntity> KOBAYAKAWA_SAMURAI;
    public static EntityType<KobayakawaSoheiEntity> KOBAYAKAWA_SOHEI;
    public static EntityType<TakedaAshigaruEntity> TAKEDA_ASHIGARU;
    public static EntityType<TakedaSamuraiEntity> TAKEDA_SAMURAI;
    public static EntityType<TakedaSoheiEntity> TAKEDA_SOHEI;
    public static EntityType<SatomiAshigaruEntity> SATOMI_ASHIGARU;
    public static EntityType<SatomiSamuraiEntity> SATOMI_SAMURAI;
    public static EntityType<SatomiSoheiEntity> SATOMI_SOHEI;
    public static EntityType<YukiOnnaEntity> YUKI_ONNA;
    public static EntityType<OnikumaEntity> ONIKUMA;
    public static EntityType<GakiEntity> GAKI;
    public static EntityType<KojinEntity> KOJIN;
    public static EntityType<NingyoEntity> NINGYO;
    public static EntityType<KamiikeHimeEntity> KAMIIKE_HIME;
    public static EntityType<AkugyoEntity> AKUGYO;
    public static EntityType<UmiInuEntity> UMI_INU;
    public static EntityType<IkuchiEntity> IKUCHI;
    public static EntityType<IkuchiPartEntity> IKUCHI_PART;
    public static EntityType<IkuchiEndEntity> IKUCHI_END;
    public static EntityType<UmiBozuEntity> UMI_BOZU;
    public static EntityType<SarugamiEntity> SARUGAMI;
    public static EntityType<HitotsumeNyudoEntity> HITOTSUME_NYUDO;
    public static EntityType<RedCrownedCraneEntity> RED_CROWNED_CRANE;
    public static EntityType<MacaqueEntity> MACAQUE;
    public static EntityType<CrowEntity> CROW;
    public static EntityType<OmukadeEntity> OMUKADE;
    public static EntityType<OmukadePartEntity> OMUKADE_PART;
    public static EntityType<OmukadeEndEntity> OMUKADE_END;
    public static EntityType<DragonPartEntity> DRAGON_PART;
    public static EntityType<DragonHeadEntity> DRAGON_HEAD;
    public static EntityType<DragonPartThinEntity> DRAGON_PART_THIN;
    public static EntityType<DragonNeckEntity> DRAGON_NECK;
    public static EntityType<DragonArmsEntity> DRAGON_ARMS;
    public static EntityType<DragonPartEndEntity> DRAGON_PART_END;
    public static EntityType<DragonTailEntity> DRAGON_TAIL;

    private static final int ENTITY_TYPE_COUNT = 46;

    /**
     * Queues all 46 sengoku entity types on the {@code sengoku:entity_type} {@code DeferredRegister}.
     * Must be called from the {@code @Mod} constructor after {@code REGISTRARS.init(modBus)}; the
     * fields stay {@code null} until {@code RegisterEvent} runs the suppliers. Safe to call once.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void register() {
        Reggie registrar = SengokuNeoForge.REGISTRARS.get(Registries.ENTITY_TYPE);
        registrar.register("kunai", () -> (KUNAI = Builder.<KunaiEntity>of(KunaiEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(4)
            .updateInterval(20)
            .build("sengoku:kunai")));
        registrar.register("bandit", () -> (BANDIT = Builder.<BanditEntity>of(BanditEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:bandit")));
        registrar.register("ronin", () -> (RONIN = Builder.<RoninEntity>of(RoninEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:ronin")));
        registrar.register("goryo", () -> (GORYO = Builder.<GoryoEntity>of(GoryoEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .fireImmune()
            .build("sengoku:goryo")));
        registrar.register("shiryo", () -> (SHIRYO = Builder.<ShiryoEntity>of(ShiryoEntity::new, MobCategory.CREATURE)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .fireImmune()
            .build("sengoku:shiryo")));
        registrar.register("umi_nyobo", () -> (UMI_NYOBO = Builder.<UmiNyoboEntity>of(UmiNyoboEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:umi_nyobo")));
        registrar.register("oni_brute", () -> (ONI_BRUTE = Builder.<OniBruteEntity>of(OniBruteEntity::new, MobCategory.MONSTER)
            .sized(1.2F, 3.6F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:oni_brute")));
        registrar.register("maikubi", () -> (MAIKUBI = Builder.<MaikubiEntity>of(MaikubiEntity::new, MobCategory.MONSTER)
            .sized(0.9F, 3.5F)
            .clientTrackingRange(10)
            .updateInterval(3)
            .fireImmune()
            .build("sengoku:maikubi")));
        registrar.register("warlord", () -> (WARLORD = Builder.<WarlordEntity>of(WarlordEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:warlord")));
        registrar.register("shinobi_lord", () -> (SHINOBI_LORD = Builder.<ShinobiLordEntity>of(ShinobiLordEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:shinobi_lord")));
        registrar.register("kobayakawa_ashigaru", () -> (KOBAYAKAWA_ASHIGARU = Builder.<KobayakawaAshigaruEntity>of(KobayakawaAshigaruEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:kobayakawa_ashigaru")));
        registrar.register("kobayakawa_samurai", () -> (KOBAYAKAWA_SAMURAI = Builder.<KobayakawaSamuraiEntity>of(KobayakawaSamuraiEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:kobayakawa_samurai")));
        registrar.register("kobayakawa_sohei", () -> (KOBAYAKAWA_SOHEI = Builder.<KobayakawaSoheiEntity>of(KobayakawaSoheiEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:kobayakawa_sohei")));
        registrar.register("takeda_ashigaru", () -> (TAKEDA_ASHIGARU = Builder.<TakedaAshigaruEntity>of(TakedaAshigaruEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:takeda_ashigaru")));
        registrar.register("takeda_samurai", () -> (TAKEDA_SAMURAI = Builder.<TakedaSamuraiEntity>of(TakedaSamuraiEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:takeda_samurai")));
        registrar.register("takeda_sohei", () -> (TAKEDA_SOHEI = Builder.<TakedaSoheiEntity>of(TakedaSoheiEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:takeda_sohei")));
        registrar.register("satomi_ashigaru", () -> (SATOMI_ASHIGARU = Builder.<SatomiAshigaruEntity>of(SatomiAshigaruEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:satomi_ashigaru")));
        registrar.register("satomi_samurai", () -> (SATOMI_SAMURAI = Builder.<SatomiSamuraiEntity>of(SatomiSamuraiEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:satomi_samurai")));
        registrar.register("satomi_sohei", () -> (SATOMI_SOHEI = Builder.<SatomiSoheiEntity>of(SatomiSoheiEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:satomi_sohei")));
        registrar.register("yuki_onna", () -> (YUKI_ONNA = Builder.<YukiOnnaEntity>of(YukiOnnaEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.8F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:yuki_onna")));
        registrar.register("onikuma", () -> (ONIKUMA = Builder.<OnikumaEntity>of(OnikumaEntity::new, MobCategory.MONSTER)
            .sized(1.2F, 2.8F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:onikuma")));
        registrar.register("gaki", () -> (GAKI = Builder.<GakiEntity>of(GakiEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:gaki")));
        registrar.register("kojin", () -> (KOJIN = Builder.<KojinEntity>of(KojinEntity::new, MobCategory.WATER_CREATURE)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:kojin")));
        registrar.register("ningyo", () -> (NINGYO = Builder.<NingyoEntity>of(NingyoEntity::new, MobCategory.WATER_CREATURE)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:ningyo")));
        registrar.register("kamiike_hime", () -> (KAMIIKE_HIME = Builder.<KamiikeHimeEntity>of(KamiikeHimeEntity::new, MobCategory.WATER_CREATURE)
            .sized(0.85F, 0.85F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:kamiike_hime")));
        registrar.register("akugyo", () -> (AKUGYO = Builder.<AkugyoEntity>of(AkugyoEntity::new, MobCategory.WATER_CREATURE)
            .sized(4.2F, 4.2F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:akugyo")));
        registrar.register("umi_inu", () -> (UMI_INU = Builder.<UmiInuEntity>of(UmiInuEntity::new, MobCategory.WATER_CREATURE)
            .sized(0.85F, 0.85F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:umi_inu")));
        registrar.register("ikuchi", () -> (IKUCHI = Builder.<IkuchiEntity>of(IkuchiEntity::new, MobCategory.WATER_CREATURE)
            .sized(3.0F, 3.0F)
            .clientTrackingRange(10)
            .updateInterval(3)
            .build("sengoku:ikuchi")));
        registrar.register("ikuchi_part", () -> (IKUCHI_PART = Builder.<IkuchiPartEntity>of(IkuchiPartEntity::new, MobCategory.WATER_CREATURE)
            .sized(2.4F, 2.0F)
            .clientTrackingRange(10)
            .updateInterval(3)
            .build("sengoku:ikuchi_part")));
        registrar.register("ikuchi_end", () -> (IKUCHI_END = Builder.<IkuchiEndEntity>of(IkuchiEndEntity::new, MobCategory.WATER_CREATURE)
            .sized(2.4F, 1.8F)
            .clientTrackingRange(10)
            .updateInterval(3)
            .build("sengoku:ikuchi_end")));
        registrar.register("umi_bozu", () -> (UMI_BOZU = Builder.<UmiBozuEntity>of(UmiBozuEntity::new, MobCategory.WATER_CREATURE)
            .sized(3.5F, 8.0F)
            .clientTrackingRange(12)
            .updateInterval(3)
            .build("sengoku:umi_bozu")));
        registrar.register("sarugami", () -> (SARUGAMI = Builder.<SarugamiEntity>of(SarugamiEntity::new, MobCategory.MONSTER)
            .sized(0.65F, 2.05F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:sarugami")));
        registrar.register("hitotsume_nyudo", () -> (HITOTSUME_NYUDO = Builder.<HitotsumeNyudoEntity>of(HitotsumeNyudoEntity::new, MobCategory.MONSTER)
            .sized(1.8F, 4.5F)
            .clientTrackingRange(10)
            .updateInterval(3)
            .build("sengoku:hitotsume_nyudo")));
        registrar.register("red_crowned_crane", () -> (RED_CROWNED_CRANE = Builder.<RedCrownedCraneEntity>of(RedCrownedCraneEntity::new, MobCategory.CREATURE)
            .sized(0.7F, 1.4F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:red_crowned_crane")));
        registrar.register("macaque", () -> (MACAQUE = Builder.<MacaqueEntity>of(MacaqueEntity::new, MobCategory.CREATURE)
            .sized(0.6F, 0.9F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:macaque")));
        registrar.register("crow", () -> (CROW = Builder.<CrowEntity>of(CrowEntity::new, MobCategory.CREATURE)
            .sized(0.5F, 0.9F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("sengoku:crow")));
        registrar.register("omukade", () -> (OMUKADE = Builder.<OmukadeEntity>of(OmukadeEntity::new, MobCategory.MONSTER)
            .sized(2.15F, 1.3F)
            .clientTrackingRange(10)
            .updateInterval(3)
            .build("sengoku:omukade")));
        registrar.register("omukade_part", () -> (OMUKADE_PART = Builder.<OmukadePartEntity>of(OmukadePartEntity::new, MobCategory.MONSTER)
            .sized(1.6F, 1.0F)
            .clientTrackingRange(10)
            .updateInterval(3)
            .build("sengoku:omukade_part")));
        registrar.register("omukade_end", () -> (OMUKADE_END = Builder.<OmukadeEndEntity>of(OmukadeEndEntity::new, MobCategory.MONSTER)
            .sized(1.6F, 1.0F)
            .clientTrackingRange(10)
            .updateInterval(3)
            .build("sengoku:omukade_end")));
        registrar.register("dragon_part", () -> (DRAGON_PART = Builder.<DragonPartEntity>of(DragonPartEntity::new, MobCategory.MONSTER)
            .sized(2.0F, 1.0F)
            .clientTrackingRange(12)
            .updateInterval(1)
            .build("sengoku:dragon_part")));
        registrar.register("dragon_head", () -> (DRAGON_HEAD = Builder.<DragonHeadEntity>of(DragonHeadEntity::new, MobCategory.MONSTER)
            .sized(2.8F, 1.2F)
            .clientTrackingRange(12)
            .updateInterval(1)
            .build("sengoku:dragon_head")));
        registrar.register("dragon_part_thin", () -> (DRAGON_PART_THIN = Builder.<DragonPartThinEntity>of(DragonPartThinEntity::new, MobCategory.MONSTER)
            .sized(1.6F, 0.8F)
            .clientTrackingRange(12)
            .updateInterval(1)
            .build("sengoku:dragon_part_thin")));
        registrar.register("dragon_neck", () -> (DRAGON_NECK = Builder.<DragonNeckEntity>of(DragonNeckEntity::new, MobCategory.MONSTER)
            .sized(1.6F, 0.9F)
            .clientTrackingRange(12)
            .updateInterval(1)
            .build("sengoku:dragon_neck")));
        registrar.register("dragon_arms", () -> (DRAGON_ARMS = Builder.<DragonArmsEntity>of(DragonArmsEntity::new, MobCategory.MONSTER)
            .sized(2.4F, 1.0F)
            .clientTrackingRange(12)
            .updateInterval(1)
            .build("sengoku:dragon_arms")));
        registrar.register("dragon_part_end", () -> (DRAGON_PART_END = Builder.<DragonPartEndEntity>of(DragonPartEndEntity::new, MobCategory.MONSTER)
            .sized(1.4F, 0.9F)
            .clientTrackingRange(12)
            .updateInterval(1)
            .build("sengoku:dragon_part_end")));
        registrar.register("dragon_tail", () -> (DRAGON_TAIL = Builder.<DragonTailEntity>of(DragonTailEntity::new, MobCategory.MONSTER)
            .sized(1.1F, 0.7F)
            .clientTrackingRange(12)
            .updateInterval(1)
            .build("sengoku:dragon_tail")));
        Constants.LOG.info("Queued {} sengoku entity types for deferred registration", ENTITY_TYPE_COUNT);
    }

    // ------------------------------------------------------------------------------------------------
    // Attributes: NeoForge replacement for FabricDefaultAttributeRegistry.register(...).
    // The event is posted on the mod bus after RegisterEvent and before common setup, i.e. after the
    // entity fields above have been populated by the DeferredRegister suppliers.
    // ------------------------------------------------------------------------------------------------

    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(BANDIT, BanditEntity.createAttributes().build());
        event.put(RONIN, RoninEntity.createAttributes().build());
        event.put(GORYO, GoryoEntity.createAttributes().build());
        event.put(SHIRYO, Villager.createAttributes().build());
        event.put(UMI_NYOBO, UmiNyoboEntity.createAttributes().build());
        event.put(MAIKUBI, MaikubiEntity.createAttributes().build());
        event.put(WARLORD, WarlordEntity.createAttributes().build());
        event.put(SHINOBI_LORD, ShinobiLordEntity.createAttributes().build());
        event.put(ONI_BRUTE, OniBruteEntity.createAttributes().build());
        event.put(KOBAYAKAWA_ASHIGARU, Pillager.createAttributes().build());
        event.put(KOBAYAKAWA_SAMURAI, Vindicator.createAttributes().add(Attributes.MAX_HEALTH, 40.0).build());
        event.put(KOBAYAKAWA_SOHEI, Evoker.createAttributes().build());
        event.put(TAKEDA_ASHIGARU, Pillager.createAttributes().build());
        event.put(TAKEDA_SAMURAI, Vindicator.createAttributes().add(Attributes.MAX_HEALTH, 40.0).build());
        event.put(TAKEDA_SOHEI, Evoker.createAttributes().build());
        event.put(SATOMI_ASHIGARU, Pillager.createAttributes().build());
        event.put(SATOMI_SAMURAI, Vindicator.createAttributes().add(Attributes.MAX_HEALTH, 40.0).build());
        event.put(SATOMI_SOHEI, Evoker.createAttributes().build());
        event.put(YUKI_ONNA, YukiOnnaEntity.createAttributes().build());
        event.put(ONIKUMA, OnikumaEntity.createAttributes().build());
        event.put(GAKI, GakiEntity.createAttributes().build());
        event.put(KOJIN, KojinEntity.createAttributes().build());
        event.put(NINGYO, NingyoEntity.createAttributes().build());
        event.put(KAMIIKE_HIME, KamiikeHimeEntity.createAttributes().build());
        event.put(AKUGYO, AkugyoEntity.createAttributes().build());
        event.put(UMI_INU, UmiInuEntity.createAttributes().build());
        event.put(IKUCHI, IkuchiEntity.createAttributes().build());
        event.put(IKUCHI_PART, IkuchiPartEntity.createAttributes().build());
        event.put(IKUCHI_END, IkuchiEndEntity.createAttributes().build());
        event.put(UMI_BOZU, UmiBozuEntity.createAttributes().build());
        event.put(SARUGAMI, SarugamiEntity.createAttributes().build());
        event.put(HITOTSUME_NYUDO, HitotsumeNyudoEntity.createAttributes().build());
        event.put(RED_CROWNED_CRANE, RedCrownedCraneEntity.createAttributes().build());
        // The original wrapped the macaque registration in try/catch (Throwable); keep it non-fatal.
        try {
            event.put(MACAQUE, MacaqueEntity.createAttributes().build());
        } catch (Throwable t) {
            Constants.LOG.warn("Failed to register Macaque attributes", t);
        }
        event.put(CROW, CrowEntity.createAttributes().build());
        event.put(OMUKADE, OmukadeEntity.createAttributes().build());
        event.put(OMUKADE_PART, OmukadePartEntity.createAttributes().build());
        // Note: the original registers OMUKADE_END with OmukadePartEntity.createAttributes() as well.
        event.put(OMUKADE_END, OmukadePartEntity.createAttributes().build());
        event.put(DRAGON_PART, DragonPartEntity.createAttributes().build());
        event.put(DRAGON_HEAD, DragonPartEntity.createAttributes().build());
        event.put(DRAGON_PART_THIN, DragonPartEntity.createAttributes().build());
        event.put(DRAGON_NECK, DragonPartEntity.createAttributes().build());
        event.put(DRAGON_ARMS, DragonPartEntity.createAttributes().build());
        event.put(DRAGON_PART_END, DragonPartEntity.createAttributes().build());
        event.put(DRAGON_TAIL, DragonPartEntity.createAttributes().build());
    }

    /**
     * Vanilla-entity attribute overrides of the original mod. In Fabric they replaced the whole
     * {@code AttributeSupplier}; NeoForge's {@link EntityAttributeCreationEvent#put} rejects vanilla
     * types as duplicates, so the same base values are overridden with
     * {@link EntityAttributeModificationEvent#add}. NeoForge combines the overrides on top of the
     * vanilla suppliers (new base values replace the defaults), which gives the same final values.
     */
    @SubscribeEvent
    public static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        // ModEntities.register(): zombie gets MOVEMENT_SPEED 0.25 (vanilla base is 0.23).
        event.add(EntityType.ZOMBIE, Attributes.MOVEMENT_SPEED, 0.25);
        // sengokuFabric.onInitialize(): axolotl ambush tuning (vanilla base: 1.0, 16.0, 2.0).
        event.add(EntityType.AXOLOTL, Attributes.MOVEMENT_SPEED, 0.12);
        event.add(EntityType.AXOLOTL, Attributes.FOLLOW_RANGE, 6.0);
        event.add(EntityType.AXOLOTL, Attributes.ATTACK_DAMAGE, 4.0);
    }

    // ------------------------------------------------------------------------------------------------
    // Spawn placements: NeoForge replacement for the original reflective SpawnPlacements.register(...)
    // calls. 19 placements total: 12 ON_GROUND (11 with MOTION_BLOCKING_NO_LEAVES, CROW with
    // MOTION_BLOCKING) and 7 IN_WATER with OCEAN_FLOOR. The aquatic original also required water at
    // both the spawn position and the block below; that extra check is kept in hasWaterAtAndBelow.
    // ------------------------------------------------------------------------------------------------

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public static void onRegisterSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ONIKUMA, SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, OnikumaEntity::checkOnikumaSpawnRules, Operation.REPLACE);
        event.register(UMI_NYOBO, SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, UmiNyoboEntity::checkUmiNyoboSpawnRules, Operation.REPLACE);
        event.register(GAKI, SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, GakiEntity::checkGakiSpawnRules, Operation.REPLACE);
        event.register(SARUGAMI, SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, SarugamiEntity::checkSarugamiSpawnRules, Operation.REPLACE);
        event.register(HITOTSUME_NYUDO, SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, HitotsumeNyudoEntity::checkHitotsumeNyudoSpawnRules, Operation.REPLACE);
        event.register(RED_CROWNED_CRANE, SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, RedCrownedCraneEntity::checkRedCrownedCraneSpawnRules, Operation.REPLACE);
        event.register(OMUKADE, SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkOmukadeSpawnRules, Operation.REPLACE);
        // CROW keeps the wider MOTION_BLOCKING heightmap; checkCrowSpawnRules is declared against
        // EntityType<Parrot> because CrowEntity extends Parrot (the original cast the type too).
        event.register(CROW, SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING, (type, level, spawnType, pos, random) -> CrowEntity.checkCrowSpawnRules((EntityType<Parrot>) (EntityType<?>) type, level, spawnType, pos, random), Operation.REPLACE);
        event.register(MACAQUE, SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, MacaqueEntity::checkMacaqueSpawnRules, Operation.REPLACE);
        event.register(GORYO, SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, GoryoEntity::checkGoryoSpawnRules, Operation.REPLACE);
        event.register(SHIRYO, SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, (type, level, spawnType, pos, random) -> ShiryoEntity.checkShiryoSpawnRules(type, level, spawnType, pos, random), Operation.REPLACE);

        event.register(KOJIN, SpawnPlacementTypes.IN_WATER, Types.OCEAN_FLOOR, (type, level, spawnType, pos, random) -> hasWaterAtAndBelow(level, pos) && KojinEntity.checkKojinSpawnRules(type, level, spawnType, pos, random), Operation.REPLACE);
        event.register(NINGYO, SpawnPlacementTypes.IN_WATER, Types.OCEAN_FLOOR, (type, level, spawnType, pos, random) -> hasWaterAtAndBelow(level, pos) && NingyoEntity.checkNingyoSpawnRules(type, level, spawnType, pos, random), Operation.REPLACE);
        event.register(KAMIIKE_HIME, SpawnPlacementTypes.IN_WATER, Types.OCEAN_FLOOR, (type, level, spawnType, pos, random) -> hasWaterAtAndBelow(level, pos) && KamiikeHimeEntity.checkKamiikeHimeSpawnRules(type, level, spawnType, pos, random), Operation.REPLACE);
        event.register(AKUGYO, SpawnPlacementTypes.IN_WATER, Types.OCEAN_FLOOR, (type, level, spawnType, pos, random) -> hasWaterAtAndBelow(level, pos) && AkugyoEntity.checkAkugyoSpawnRules(type, level, spawnType, pos, random), Operation.REPLACE);
        event.register(IKUCHI, SpawnPlacementTypes.IN_WATER, Types.OCEAN_FLOOR, (type, level, spawnType, pos, random) -> hasWaterAtAndBelow(level, pos) && IkuchiEntity.checkIkuchiSpawnRules(type, level, spawnType, pos, random), Operation.REPLACE);
        event.register(UMI_INU, SpawnPlacementTypes.IN_WATER, Types.OCEAN_FLOOR, (type, level, spawnType, pos, random) -> hasWaterAtAndBelow(level, pos) && UmiInuEntity.checkUmiInuSpawnRules(type, level, spawnType, pos, random), Operation.REPLACE);
        event.register(UMI_BOZU, SpawnPlacementTypes.IN_WATER, Types.OCEAN_FLOOR, (type, level, spawnType, pos, random) -> hasWaterAtAndBelow(level, pos) && UmiBozuEntity.checkUmiBozuSpawnRules(type, level, spawnType, pos, random), Operation.REPLACE);

        event.register(ONI_BRUTE, SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, OniBruteEntity::checkOniBruteSpawnRules, Operation.REPLACE);

        // Original biome overrides bring spawn entries for these types without placements. For
        // MAIKUBI the Fabric original deliberately had no placement (the reflective block skipped
        // it); for the five vanilla types NeoForge's default is NO_RESTRICTIONS as well. Register
        // them explicitly so NeoForge's startup validation is satisfied and behaviour is unchanged.
        event.register(MAIKUBI, SpawnPlacementTypes.NO_RESTRICTIONS, Types.MOTION_BLOCKING_NO_LEAVES, (type, level, spawnType, pos, random) -> true, Operation.REPLACE);
        event.register(EntityType.CAMEL, SpawnPlacementTypes.NO_RESTRICTIONS, Types.MOTION_BLOCKING_NO_LEAVES, (type, level, spawnType, pos, random) -> true, Operation.REPLACE);
        event.register(EntityType.BREEZE, SpawnPlacementTypes.NO_RESTRICTIONS, Types.MOTION_BLOCKING_NO_LEAVES, (type, level, spawnType, pos, random) -> true, Operation.REPLACE);
        event.register(EntityType.ALLAY, SpawnPlacementTypes.NO_RESTRICTIONS, Types.MOTION_BLOCKING_NO_LEAVES, (type, level, spawnType, pos, random) -> true, Operation.REPLACE);
        event.register(EntityType.ZOGLIN, SpawnPlacementTypes.NO_RESTRICTIONS, Types.MOTION_BLOCKING_NO_LEAVES, (type, level, spawnType, pos, random) -> true, Operation.REPLACE);
        event.register(EntityType.SNIFFER, SpawnPlacementTypes.NO_RESTRICTIONS, Types.MOTION_BLOCKING_NO_LEAVES, (type, level, spawnType, pos, random) -> true, Operation.REPLACE);
    }

    /**
     * Extra aquatic predicate of the original: the fluid at the spawn position AND below it must be
     * water. Any failure while reading the fluid state counts as "not spawnable" (as in the original
     * try/catch around the fluid checks).
     */
    private static boolean hasWaterAtAndBelow(LevelAccessor level, BlockPos pos) {
        try {
            return level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.below()).is(FluidTags.WATER);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Original OMUKADE predicate (inline Proxy in the reference): the block below must be non-air and
     * non-fluid with a non-empty collision shape; then the vanilla mob spawn rules are applied.
     */
    private static boolean checkOmukadeSpawnRules(EntityType<OmukadeEntity> type, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        try {
            BlockState ground = level.getBlockState(pos.below());
            if (ground.isAir()) {
                return false;
            }
            if (!ground.getFluidState().isEmpty()) {
                return false;
            }
            if (ground.getCollisionShape(level, pos.below()).isEmpty()) {
                return false;
            }
        } catch (Throwable t) {
            return false;
        }
        return Mob.checkMobSpawnRules(type, level, spawnType, pos, random);
    }
}
