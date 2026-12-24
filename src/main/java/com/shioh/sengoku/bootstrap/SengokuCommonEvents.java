package com.shioh.sengoku.bootstrap;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.entity.BanditEntity;
import com.shioh.sengoku.entity.RoninEntity;
import com.shioh.sengoku.entity.ai.BanditPatrolSpawner;
import com.shioh.sengoku.entity.ai.ClanPatrolSpawner;
import com.shioh.sengoku.entity.ai.KuchisakaOnnaPatrolSpawner;
import com.shioh.sengoku.entity.ai.NightZombiePatrolSpawner;
import com.shioh.sengoku.entity.ai.ShinobiPatrolSpawner;
import com.shioh.sengoku.entity.ai.YukiOnnaPatrolSpawner;
import com.shioh.sengoku.fabric.HorsePatrolManager;
import com.shioh.sengoku.init.KenseiItemReg;
import com.shioh.sengoku.init.TansuBlockReg;
import com.shioh.sengoku.init.TansuItemReg;
import com.shioh.sengoku.network.CastleCombatMusicSync;
import com.shioh.sengoku.network.CastleMusicSync;
import com.shioh.sengoku.network.CombatBasicMusicSync;
import com.shioh.sengoku.network.CombatRyuguMusicSync;
import com.shioh.sengoku.network.CombatYomiMusicSync;
import com.shioh.sengoku.network.PatrolMusicSync;
import com.shioh.sengoku.network.PigRetaliationManager;
import com.shioh.sengoku.network.RaidMusicSync;
import com.shioh.sengoku.network.ShinobiMusicSync;
import com.shioh.sengoku.network.TatarigamiMusicSync;
import com.shioh.sengoku.network.VillageMusicSync;
import com.shioh.sengoku.network.WarlordMusicSync;
import com.shioh.sengoku.network.WarmWaterConfigSync;
import com.shioh.sengoku.network.YukiOnnaMusicSync;
import com.shioh.sengoku.platform.NeoForgePlatformHelper;
import com.shioh.sengoku.registry.ModEntities;
import com.shioh.sengoku.registry.SengokuBlocks;
import com.shioh.sengoku.system.CoralProtectionSystem;
import com.shioh.sengoku.system.MistWeatherSystem;
import com.shioh.sengoku.util.BedShapeState;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Native NeoForge equivalent of the event/registration tail of the original {@code sengokuFabric}
 * entry point: server lifecycle state, periodic patrol/music/weather systems, warden-like load-time
 * equipment (Warlord, Oni Brute, raid horses), beehive shears interaction and post-registration
 * data hooks (POI replacement, composter values, warm-water default).
 *
 * <p>Game-bus hooks are picked up automatically via {@link EventBusSubscriber}; the mod-bus
 * {@link FMLCommonSetupEvent} hook is picked up the same way.
 */
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class SengokuCommonEvents {
    private SengokuCommonEvents() {
    }

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        NeoForgePlatformHelper.setCurrentMinecraftServer(event.getServer());
        try {
            // The original initializer clears stale mist state on both server starting and stopping.
            MistWeatherSystem.clearAll();
        } catch (Throwable t) {
            Constants.LOG.warn("MistWeatherSystem startup cleanup failed", t);
        }
        try {
            if (event.getServer().isDedicatedServer()) {
                BedShapeState.ServerConfig.checkServerConfig();
            }
        } catch (Throwable t) {
            Constants.LOG.warn("BedShapeState server config check failed", t);
        }
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        NeoForgePlatformHelper.setCurrentMinecraftServer(event.getServer());
        BedShapeState.needsToBeChecked = true;
        BedShapeState.silent = false;
        logRegistryAudit();
        try {
            HorsePatrolManager.register();
        } catch (Throwable t) {
            Constants.LOG.warn("HorsePatrolManager registration failed", t);
        }
    }

    /**
     * Opt-in runtime registry audit, enabled with -Dsengoku.registryAudit=true. It writes namespace
     * counts of the registries populated by this mod so integration runs can compare them with the
     * original 2.1.5 data without keeping temporary probe classes in the mod.
     */
    private static void logRegistryAudit() {
        if (!Boolean.getBoolean("sengoku.registryAudit")) {
            return;
        }
        audit("block", BuiltInRegistries.BLOCK);
        audit("item", BuiltInRegistries.ITEM);
        audit("entity_type", BuiltInRegistries.ENTITY_TYPE);
        audit("mob_effect", BuiltInRegistries.MOB_EFFECT);
        audit("particle_type", BuiltInRegistries.PARTICLE_TYPE);
        audit("sound_event", BuiltInRegistries.SOUND_EVENT);
        audit("menu", BuiltInRegistries.MENU);
        audit("block_entity_type", BuiltInRegistries.BLOCK_ENTITY_TYPE);
        audit("recipe_serializer", BuiltInRegistries.RECIPE_SERIALIZER);
        audit("feature", BuiltInRegistries.FEATURE);
        audit("tree_decorator_type", BuiltInRegistries.TREE_DECORATOR_TYPE);
        audit("structure_type", BuiltInRegistries.STRUCTURE_TYPE);
        audit("structure_pool_element", BuiltInRegistries.STRUCTURE_POOL_ELEMENT);
        audit("data_component_type", BuiltInRegistries.DATA_COMPONENT_TYPE);
        audit("attachment_type", NeoForgeRegistries.ATTACHMENT_TYPES);
        long customArmor = BuiltInRegistries.ARMOR_MATERIAL.keySet().stream()
            .filter(key -> key.getNamespace().equals("minecraft"))
            .filter(key -> !java.util.Set.of("leather", "chainmail", "iron", "gold", "diamond", "turtle", "netherite", "armadillo").contains(key.getPath()))
            .count();
        Constants.LOG.info("REGISTRY-AUDIT armor_material custom-minecraft={}", customArmor);
    }

    private static void audit(String name, Registry<?> registry) {
        long sengoku = registry.keySet().stream().filter(key -> key.getNamespace().equals("sengoku")).count();
        Constants.LOG.info("REGISTRY-AUDIT {} total={} sengoku={}", name, registry.size(), sengoku);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        NeoForgePlatformHelper.clearCurrentMinecraftServer();
        try {
            MistWeatherSystem.clearAll();
        } catch (Throwable t) {
            Constants.LOG.warn("MistWeatherSystem cleanup failed", t);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        for (ServerLevel level : server.getAllLevels()) {
            boolean natural = false;
            try {
                natural = level.dimensionType().natural();
            } catch (Throwable ignored) {
            }
            if (natural) {
                try {
                    BanditPatrolSpawner.INSTANCE.tick(level, true, false);
                } catch (Throwable t) {
                    logTickFailure("BanditPatrolSpawner", t);
                }
                try {
                    YukiOnnaPatrolSpawner.INSTANCE.tick(level, true, false);
                } catch (Throwable t) {
                    logTickFailure("YukiOnnaPatrolSpawner", t);
                }
                try {
                    clearYukiOnnaInDryWeather(level);
                } catch (Throwable t) {
                    logTickFailure("YukiOnna dry-weather cleanup", t);
                }
                try {
                    ClanPatrolSpawner.INSTANCE.tick(level, true, false);
                } catch (Throwable t) {
                    logTickFailure("ClanPatrolSpawner", t);
                }
                try {
                    NightZombiePatrolSpawner.INSTANCE.tick(level, true, false);
                } catch (Throwable t) {
                    logTickFailure("NightZombiePatrolSpawner", t);
                }
                try {
                    KuchisakaOnnaPatrolSpawner.INSTANCE.tick(level, true, false);
                } catch (Throwable t) {
                    logTickFailure("KuchisakaOnnaPatrolSpawner", t);
                }
                try {
                    ShinobiPatrolSpawner.INSTANCE.tick(level, true, false);
                } catch (Throwable t) {
                    logTickFailure("ShinobiPatrolSpawner", t);
                }
                try {
                    MistWeatherSystem.serverTick(level);
                } catch (Throwable t) {
                    logTickFailure("MistWeatherSystem", t);
                }
                safeTick("VillageMusicSync", () -> VillageMusicSync.serverTick(level));
                safeTick("WarmWaterConfigSync", () -> WarmWaterConfigSync.serverTick(level));
                safeTick("CastleMusicSync", () -> CastleMusicSync.serverTick(level));
                safeTick("CastleCombatMusicSync", () -> CastleCombatMusicSync.serverTick(level));
                safeTick("RaidMusicSync", () -> RaidMusicSync.serverTick(level));
                safeTick("YukiOnnaMusicSync", () -> YukiOnnaMusicSync.serverTick(level));
                safeTick("ShinobiMusicSync", () -> ShinobiMusicSync.serverTick(level));
                safeTick("WarlordMusicSync", () -> WarlordMusicSync.serverTick(level));
                safeTick("PatrolMusicSync", () -> PatrolMusicSync.serverTick(level));
                safeTick("CombatBasicMusicSync", () -> CombatBasicMusicSync.serverTick(level));
                safeTick("PigRetaliationManager", () -> PigRetaliationManager.serverTick(level));
            }
            safeTick("TatarigamiMusicSync", () -> TatarigamiMusicSync.serverTick(level));
            if (level.dimension() == Level.NETHER) {
                safeTick("CombatYomiMusicSync", () -> CombatYomiMusicSync.serverTick(level));
            }
            if (level.dimension() == Level.END) {
                safeTick("CombatRyuguMusicSync", () -> CombatRyuguMusicSync.serverTick(level));
                safeTick("CoralProtectionSystem", () -> CoralProtectionSystem.serverTick(level));
            }
        }
    }

    private static void clearYukiOnnaInDryWeather(ServerLevel level) {
        if (level.isRaining() || level.isThundering()) {
            return;
        }
        level.players().forEach(player -> {
            try {
                net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(player.blockPosition()).inflate(256.0);
                for (Entity entity : level.getEntities(
                        (Entity) null,
                        box,
                        candidate -> candidate.getType() == ModEntities.YUKI_ONNA
                            && !(candidate instanceof Mob mob && mob.isPersistenceRequired()))) {
                    try {
                        entity.discard();
                    } catch (Throwable ignored) {
                    }
                }
            } catch (Throwable ignored) {
            }
        });
    }

    private static void safeTick(String name, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            logTickFailure(name, t);
        }
    }

    private static void logTickFailure(String name, Throwable t) {
        // Keep the integration log readable: the original swallowed most tick exceptions.
        Constants.LOG.debug("[Sengoku] {} tick failed: {}", name, t.toString());
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }
        Entity entity = event.getEntity();
        try {
            if (entity.getType() == ModEntities.WARLORD && entity instanceof Mob mob) {
                equipWarlord(mob);
            }
            if (entity.getType() == ModEntities.ONI_BRUTE && entity instanceof Mob oniMob) {
                equipOniBrute(oniMob);
            }
            spawnRaidHorseIfNeeded(entity, level);
        } catch (Throwable t) {
            Constants.LOG.debug("[Sengoku] entity-join equipment hook failed: {}", t.toString());
        }
    }

    private static void equipWarlord(Mob mob) {
        mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(KenseiItemReg.DAIMYO_KABUTO));
        mob.setDropChance(EquipmentSlot.HEAD, 0.0F);
        mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(KenseiItemReg.DAIMYO_DO));
        mob.setDropChance(EquipmentSlot.CHEST, 0.0F);
        mob.setItemSlot(EquipmentSlot.LEGS, new ItemStack(KenseiItemReg.DAIMYO_HAIDATE));
        mob.setDropChance(EquipmentSlot.LEGS, 0.0F);
        mob.setItemSlot(EquipmentSlot.FEET, new ItemStack(KenseiItemReg.DAIMYO_KUSAZURI));
        mob.setDropChance(EquipmentSlot.FEET, 0.0F);
        mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(KenseiItemReg.BLADE_OF_THE_KENSEI));
        mob.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    private static void equipOniBrute(Mob oniMob) {
        try {
            oniMob.setBaby(false);
        } catch (Throwable ignored) {
        }
        try {
            Random random = new Random();
            if (random.nextDouble() < 0.25) {
                Item item = BuiltInRegistries.ITEM.get(Constants.ID("stone_kanabo"));
                if (item != null && item != Items.AIR) {
                    oniMob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item));
                    oniMob.setDropChance(EquipmentSlot.MAINHAND, 0.5F);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void spawnRaidHorseIfNeeded(Entity entity, Level level) {
        if (!(entity instanceof BanditEntity) && !(entity instanceof RoninEntity)) {
            return;
        }
        if (!(entity instanceof Mob raider) || !(raider instanceof Raider raiderEntity)) {
            return;
        }
        if (!raiderEntity.hasActiveRaid() || level.getRandom().nextFloat() >= 0.6F) {
            return;
        }
        Horse horse = (Horse) net.minecraft.world.entity.EntityType.HORSE.create(level);
        if (horse == null) {
            return;
        }
        horse.moveTo(raider.getX(), raider.getY(), raider.getZ(), raider.getYRot(), 0.0F);
        var speed = horse.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.setBaseValue(0.35);
        }
        horse.setTamed(true);
        horse.equipSaddle(new ItemStack(Items.SADDLE), SoundSource.NEUTRAL);
        if (level.getRandom().nextFloat() < 0.7F) {
            horse.setBodyArmorItem(new ItemStack(Items.IRON_HORSE_ARMOR));
        } else {
            horse.setBodyArmorItem(new ItemStack(Items.LEATHER_HORSE_ARMOR));
        }
        level.addFreshEntity(horse);
        raider.startRiding(horse, true);
        Constants.LOG.debug("Spawned raid horse for {}", raider.getClass().getSimpleName());
    }

    // Fabric UseBlockCallback in sengokuFabric: shears on a honey-filled beehive drop paper instead
    // of honeycomb; glass bottles are blocked from collecting honey. Runs on both logical sides.
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        try {
            Level level = event.getLevel();
            BlockPos pos = event.getPos();
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof BeehiveBlock)) {
                return;
            }
            Player player = event.getEntity();
            ItemStack stack = event.getItemStack();
            if (stack.isEmpty()) {
                return;
            }
            if (stack.getItem() == Items.GLASS_BOTTLE) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
                return;
            }
            if (stack.getItem() == Items.SHEARS) {
                int honey;
                try {
                    honey = state.getValue(BeehiveBlock.HONEY_LEVEL);
                } catch (Exception e) {
                    return;
                }
                if (honey >= 5) {
                    if (!level.isClientSide) {
                        ItemStack drop = new ItemStack(Items.PAPER, 3);
                        ItemEntity itemEntity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
                        level.addFreshEntity(itemEntity);
                        stack.hurtAndBreak(1, player, net.minecraft.world.entity.LivingEntity.getSlotForHand(event.getHand()));
                        level.setBlock(pos, state.setValue(BeehiveBlock.HONEY_LEVEL, 0), 3);
                    }
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                }
            }
        } catch (Throwable t) {
            Constants.LOG.debug("[Sengoku] beehive interaction hook failed: {}", t.toString());
        }
    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // POIReplacer has its own @EventBusSubscriber(FMLCommonSetupEvent) hook after registration.
            registerComposterItems();
            registerVillagerPlantableItems();
            try {
                SengokuConfig cfg = SengokuConfig.getInstance();
                cfg.warmWaterEnabled = true;
                cfg.save();
            } catch (Throwable t) {
                Constants.LOG.warn("Could not persist warmWaterEnabled default", t);
            }
        });
    }

    private static void registerComposterItems() {
        try {
            putCompost(TansuItemReg.TEA_LEAF, 0.3F);
            putCompost(TansuItemReg.TEA_SEEDS, 0.3F);
            putCompost(TansuItemReg.RAMIE_I, 0.3F);
            putCompost(TansuItemReg.RAMIE_FIBER, 0.5F);
            putCompost(TansuItemReg.RICE_I, 0.5F);
            putCompost(Items.HONEYCOMB, 0.3F);
            putCompost(SengokuBlocks.BLOODGOOD_LEAVES.asItem(), 0.3F);
            putCompost(SengokuBlocks.WEEPING_WILLOW_LEAVES.asItem(), 0.3F);
            putCompost(SengokuBlocks.MAPLE_SAPLING.asItem(), 0.3F);
            putCompost(SengokuBlocks.GINKGO_SAPLING.asItem(), 0.3F);
            Constants.LOG.info("Registered tea, ramie, rice, honeycomb and custom leaves/saplings for composters");
        } catch (Throwable t) {
            Constants.LOG.warn("Composter registration failed", t);
        }
    }

    @SuppressWarnings("deprecation")
    private static void putCompost(Item item, float chance) {
        if (item != null && item != Items.AIR) {
            ComposterBlock.COMPOSTABLES.put(item, chance);
        }
    }

    private static void registerVillagerPlantableItems() {
        // Fabric's VillagerInteractionRegistries mutates private immutable maps in Villager.
        // Not required for server startup; a small accessor/mixin will restore the farming pickups.
        Constants.LOG.info("Villager plantable/food interaction items are pending a native Villager hook (tea/ramie/rice)");
    }
}
