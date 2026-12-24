package com.shioh.sengoku.autotest;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.entity.UmiBozuEntity;
import com.shioh.sengoku.system.StealthCritCooldownManager;
import com.shioh.sengoku.util.ModAttachments;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Inert-by-default round-7 self-test. Launch a test client with
 * {@code JAVA_TOOL_OPTIONS=-Dsengoku.autotest=1}; after the first player joins, the server builds a
 * stone platform high above the normal world (no superflat needed, no generated structures), runs the
 * deterministic checks below and writes {@code sengoku-autotest-report.txt} to the game directory.
 * Nothing runs without the system property.
 */
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class SengokuAutoTest {
    private static final String PROPERTY = "sengoku.autotest";
    private static final int PLATFORM_X = 100;
    private static final int PLATFORM_Y = 200;
    private static final int PLATFORM_Z = 100;
    private static final List<String> LINES = new ArrayList<>();
    private static boolean started;
    private static boolean finished;
    private static int failures;
    private static int umiTicks;
    private static UmiBozuEntity umi;
    private static ServerPlayer testPlayer;
    private static GameType previousGameMode;

    private SengokuAutoTest() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (System.getProperty(PROPERTY) == null || finished) {
            return;
        }
        MinecraftServer server = event.getServer();
        if (server.getPlayerList().getPlayers().isEmpty()) {
            return;
        }
        ServerPlayer player = server.getPlayerList().getPlayers().get(0);
        if (player.tickCount < 80) {
            return;
        }
        if (!started) {
            started = true;
            testPlayer = player;
            try {
                begin(server, player);
            } catch (Throwable t) {
                fail("autotest setup", t.toString());
                finish(server);
            }
            return;
        }
        if (umi != null) {
            umiTicks++;
            if (umiTicks < 80) {
                return;
            }
            try {
                check("UmiBozu summoned by day gets the player target", umi.getTarget() == player, "target=" + umi.getTarget() + " creative=" + player.isCreative() + " removed=" + umi.isRemoved());
                check("UmiBozu carries the summoned-aggressive tag", umi.getTags().contains("sengoku_summoned_aggressive"), "tags=" + umi.getTags());
            } catch (Throwable t) {
                fail("UmiBozu check", t.toString());
            } finally {
                if (!umi.isRemoved()) {
                    umi.discard();
                }
                umi = null;
                try {
                    player.setInvulnerable(false);
                    player.heal(player.getMaxHealth());
                    if (previousGameMode != null) {
                        player.setGameMode(previousGameMode);
                    }
                } catch (Throwable ignored) {
                }
                finish(server);
            }
        }
    }

    private static void begin(MinecraftServer server, ServerPlayer player) throws Exception {
        ServerLevel level = player.serverLevel();
        previousGameMode = player.gameMode.getGameModeForPlayer();
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                level.setBlockAndUpdate(new BlockPos(PLATFORM_X + dx, PLATFORM_Y - 1, PLATFORM_Z + dz), Blocks.STONE.defaultBlockState());
            }
        }
        for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(PLATFORM_X - 24, PLATFORM_Y - 8, PLATFORM_Z - 24, PLATFORM_X + 24, PLATFORM_Y + 24, PLATFORM_Z + 24))) {
            mob.discard();
        }
        // A stray item entity would trigger UmiBozu's OfferingDistractGoal and clear its target.
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(PLATFORM_X - 48, PLATFORM_Y - 8, PLATFORM_Z - 48, PLATFORM_X + 48, PLATFORM_Y + 24, PLATFORM_Z + 48))) {
            item.discard();
        }
        player.teleportTo(level, PLATFORM_X + 0.5, PLATFORM_Y, PLATFORM_Z + 0.5, 0.0F, 0.0F);
        player.setInvulnerable(true);
        player.heal(player.getMaxHealth());
        player.removeAllEffects();

        runDurability(level);
        runAwareness(level, player);
        runBackstabYaw(level, player);
        runKodama(level, player);
        runTanuki(level, player);
        runKeneo(level, player, server);
        runAttachment(server, player, level);
        startUmi(level, player);
    }

    private static void runDurability(ServerLevel level) {
        try {
            ItemStack pick = new ItemStack(Items.IRON_PICKAXE);
            int stackMax = pick.getMaxDamage();
            int itemMax = pick.getItem().getMaxDamage(pick);
            check("iron pickaxe stack/item max damage agree", stackMax == itemMax, "stack=" + stackMax + " item=" + itemMax);
            check("iron pickaxe effective durability is 2x (500)", stackMax == 500, "max=" + stackMax);
            pick.setDamageValue(250);
            int width = pick.getItem().getBarWidth(pick);
            check("iron pickaxe at 250/500 has half bar (7)", width == 7, "width=" + width);
            ItemStack diamond = new ItemStack(Items.DIAMOND_PICKAXE);
            check("diamond pickaxe durability untouched (1561)", diamond.getMaxDamage() == 1561 && diamond.getMaxDamage() == diamond.getItem().getMaxDamage(diamond), "max=" + diamond.getMaxDamage());
            ItemStack loot = new ItemStack(Items.IRON_SWORD);
            loot.setDamageValue(Math.round(0.75F * loot.getMaxDamage()));
            int lootWidth = loot.getItem().getBarWidth(loot);
            check("loot-style iron sword at 75% damage shows ~25% bar (3)", lootWidth == 3, "damage=" + loot.getDamageValue() + " max=" + loot.getMaxDamage() + " width=" + lootWidth);
        } catch (Throwable t) {
            fail("durability", t.toString());
        }
    }

    private static void runAwareness(ServerLevel level, ServerPlayer player) {
        Zombie zombie = null;
        try {
            zombie = EntityType.ZOMBIE.create(level);
            zombie.moveTo(PLATFORM_X + 4.5, PLATFORM_Y, PLATFORM_Z + 0.5, 0.0F, 0.0F);
            zombie.setPersistenceRequired();
            level.addFreshEntity(zombie);
            check("unaware mob is not in combat", !StealthCritCooldownManager.isInCombatOrAware(zombie), "target=" + zombie.getTarget());
            zombie.setTarget(player);
            check("mob targeting a player is in combat", StealthCritCooldownManager.isInCombatOrAware(zombie), "");
            zombie.setTarget(null);
            zombie.setLastHurtByMob(player);
            check("mob hurt by a player is in combat", StealthCritCooldownManager.isInCombatOrAware(zombie), "");
        } catch (Throwable t) {
            fail("awareness helper", t.toString());
        } finally {
            if (zombie != null) {
                zombie.discard();
            }
        }
    }

    private static void runBackstabYaw(ServerLevel level, ServerPlayer player) {
        Zombie zombie = null;
        Vec3 oldPos = player.position();
        float oldYaw = player.getYRot();
        float oldHeadYaw = player.getYHeadRot();
        try {
            zombie = EntityType.ZOMBIE.create(level);
            zombie.setNoAi(true);
            zombie.setPos(PLATFORM_X + 0.5, PLATFORM_Y, PLATFORM_Z + 0.5);
            zombie.setYRot(0.0F);
            zombie.yBodyRot = 0.0F;
            zombie.setYHeadRot(0.0F);
            zombie.yHeadRot = 0.0F;
            level.addFreshEntity(zombie);

            player.setPos(PLATFORM_X + 0.5, PLATFORM_Y, PLATFORM_Z - 0.5);
            boolean north = StealthCritCooldownManager.isBehindTarget(player, zombie);
            check("backstab: player north of body yaw 0 is behind", north, "north=" + north);

            player.setPos(PLATFORM_X + 0.5, PLATFORM_Y, PLATFORM_Z + 1.5);
            boolean south = StealthCritCooldownManager.isBehindTarget(player, zombie);
            check("backstab: player south (front) of body yaw 0 is not behind", !south, "south=" + south);

            zombie.setYHeadRot(180.0F);
            zombie.yHeadRot = 180.0F;
            player.setPos(PLATFORM_X + 0.5, PLATFORM_Y, PLATFORM_Z - 0.5);
            boolean headTurnedBehind = StealthCritCooldownManager.isBehindTarget(player, zombie);
            check("backstab uses body yaw, not turned head yaw (behind body => true)", headTurnedBehind, "body=0 head=180 player=north result=" + headTurnedBehind);

            player.setPos(PLATFORM_X + 0.5, PLATFORM_Y, PLATFORM_Z + 1.5);
            boolean headTurnedFront = StealthCritCooldownManager.isBehindTarget(player, zombie);
            check("backstab uses body yaw, not turned head yaw (front body => false)", !headTurnedFront, "body=0 head=180 player=south result=" + headTurnedFront);

            // Round 8: the body-yaw/in-combat rules now live in the original mod (no sjw_fixes needed).
            zombie.setYHeadRot(0.0F);
            zombie.yHeadRot = 0.0F;
            player.setPos(PLATFORM_X + 0.5, PLATFORM_Y, PLATFORM_Z + 1.5);
            boolean frontRejected = !StealthCritCooldownManager.getInstance().tryConsume(player, zombie, 100L);
            check("original stealth: attack from the front is rejected", frontRejected, "frontRejected=" + frontRejected);

            player.setPos(PLATFORM_X + 0.5, PLATFORM_Y, PLATFORM_Z - 0.5);
            boolean behindAccepted = StealthCritCooldownManager.getInstance().tryConsume(player, zombie, 100L);
            check("original stealth: unaware target from behind is accepted", behindAccepted, "behindAccepted=" + behindAccepted);

            zombie.setTarget(player);
            boolean awareRejected = !StealthCritCooldownManager.getInstance().tryConsume(player, zombie, 100L);
            check("original stealth: target already in combat is rejected from behind", awareRejected, "awareRejected=" + awareRejected);
        } catch (Throwable t) {
            fail("backstab body yaw", t.toString());
        } finally {
            if (zombie != null) {
                zombie.discard();
            }
            player.setPos(oldPos.x, oldPos.y, oldPos.z);
            player.setYRot(oldYaw);
            player.setYHeadRot(oldHeadYaw);
        }
    }

    private static void runKodama(ServerLevel level, ServerPlayer player) {
        Allay allay = null;
        try {
            allay = EntityType.ALLAY.create(level);
            allay.moveTo(PLATFORM_X + 3.5, PLATFORM_Y, PLATFORM_Z + 0.5, 180.0F, 0.0F);
            level.addFreshEntity(allay);
            Brain<?> brain = allay.getBrain();
            brain.setMemory(MemoryModuleType.LIKED_PLAYER, player.getUUID());
            float before = allay.getHealth();
            boolean hurt = allay.hurt(player.damageSources().playerAttack(player), 2.0F);
            check("Kodama (Allay) ignores damage from liked player (vanilla logic restored)", !hurt && allay.getHealth() == before, "hurt=" + hurt + " before=" + before + " after=" + allay.getHealth());
        } catch (Throwable t) {
            fail("Kodama liked-player damage", t.toString());
        } finally {
            if (allay != null) {
                allay.discard();
            }
        }
    }

    private static void runTanuki(ServerLevel level, ServerPlayer player) {
        Panda panda = null;
        Zombie victim = null;
        try {
            panda = EntityType.PANDA.create(level);
            panda.setMainGene(Panda.Gene.NORMAL);
            panda.setHiddenGene(Panda.Gene.NORMAL);
            panda.moveTo(PLATFORM_X - 3.5, PLATFORM_Y, PLATFORM_Z + 0.5, 0.0F, 0.0F);
            panda.setPersistenceRequired();
            level.addFreshEntity(panda);
            victim = EntityType.ZOMBIE.create(level);
            victim.setNoAi(true);
            victim.moveTo(PLATFORM_X - 2.2, PLATFORM_Y, PLATFORM_Z + 0.5, 0.0F, 0.0F);
            victim.setPersistenceRequired();
            level.addFreshEntity(victim);
            check("Tanuki test uses a non-aggressive panda", !panda.isAggressive(), "gene=" + panda.getMainGene());

            panda.setLastHurtByMob(victim);
            panda.setTarget(victim);
            panda.doHurtTarget(victim);
            Field didBite = Panda.class.getDeclaredField("didBite");
            didBite.setAccessible(true);
            check("vanilla Tanuki bite sets didBite=true", didBite.getBoolean(panda), "");

            Class<?> goalClass = Class.forName("net.minecraft.world.entity.animal.Panda$PandaHurtByTargetGoal");
            Constructor<?> ctor = goalClass.getDeclaredConstructor(Panda.class, Class[].class);
            ctor.setAccessible(true);
            Goal goal = (Goal) ctor.newInstance(panda, new Class<?>[0]);
            goal.start();
            boolean continues = goal.canContinueToUse();
            check("Tanuki stops after first bite (vanilla logic restored)", !continues && panda.getTarget() == null, "continues=" + continues + " didBite=" + didBite.getBoolean(panda) + " target=" + panda.getTarget());
        } catch (Throwable t) {
            fail("Tanuki vanilla one-bite logic", t.toString());
        } finally {
            if (panda != null) {
                panda.discard();
            }
            if (victim != null) {
                victim.discard();
            }
        }
    }

    private static void runKeneo(ServerLevel level, ServerPlayer player, MinecraftServer server) {
        Piglin piglin = null;
        try {
            piglin = EntityType.PIGLIN.create(level);
            piglin.moveTo(PLATFORM_X + 5.5, PLATFORM_Y, PLATFORM_Z + 4.5, 180.0F, 0.0F);
            piglin.setPersistenceRequired();
            piglin.setCanPickUpLoot(true);
            level.addFreshEntity(piglin);
            Scoreboard scoreboard = server.getScoreboard();
            PlayerTeam team = scoreboard.getPlayerTeam("keneo");
            if (team == null) {
                team = scoreboard.addPlayerTeam("keneo");
            }
            scoreboard.addPlayerToTeam(piglin.getScoreboardName(), team);
            check("Keneo test piglin is in team keneo", piglin.getTeam() == team, "team=" + (piglin.getTeam() == null ? "null" : piglin.getTeam().getName()));
            check("Keneo wants gold ingot", piglin.wantsToPickUp(new ItemStack(Items.GOLD_INGOT)), "");
            check("Keneo rejects golden helmet", !piglin.wantsToPickUp(new ItemStack(Items.GOLDEN_HELMET)), "");
            check("Keneo rejects golden nugget", !piglin.wantsToPickUp(new ItemStack(Items.GOLD_NUGGET)), "");
            Item kabuto = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("sengoku", "golden_kabuto"));
            if (kabuto != null && kabuto != Items.AIR) {
                check("Keneo rejects sengoku golden kabuto", !piglin.wantsToPickUp(new ItemStack(kabuto)), "");
            }
        } catch (Throwable t) {
            fail("Keneo pickup", t.toString());
        } finally {
            if (piglin != null) {
                try {
                    PlayerTeam team = server.getScoreboard().getPlayerTeam("keneo");
                    if (team != null) {
                        server.getScoreboard().removePlayerFromTeam(piglin.getScoreboardName(), team);
                    }
                } catch (Throwable ignored) {
                }
                piglin.discard();
            }
        }
    }

    private static void runAttachment(MinecraftServer server, ServerPlayer player, ServerLevel level) {
        try {
            check("FALLBACK_SPAWN attachment type registered", ModAttachments.FALLBACK_SPAWN != null, "type=null");
            if (ModAttachments.FALLBACK_SPAWN != null) {
                player.setData(ModAttachments.FALLBACK_SPAWN, GlobalPos.of(level.dimension(), player.blockPosition()));
                boolean saved = server.saveEverything(false, false, true);
                check("saveEverything with FALLBACK_SPAWN attachment succeeds", saved, "saveEverything=" + saved);
            }
        } catch (Throwable t) {
            fail("attachment save", t.toString());
        }
    }

    private static void startUmi(ServerLevel level, ServerPlayer player) {
        try {
            level.setDayTime(1000L);
            player.setGameMode(GameType.SURVIVAL);
            player.setInvulnerable(true);
            player.heal(player.getMaxHealth());
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("sengoku", "umi_bozu"));
            if (type == null) {
                fail("UmiBozu entity type", "not registered");
                finish(level.getServer());
                return;
            }
            UmiBozuEntity entity = (UmiBozuEntity) type.create(level);
            entity.moveTo(PLATFORM_X + 4.5, PLATFORM_Y, PLATFORM_Z + 0.5, 180.0F, 0.0F);
            entity.finalizeSpawn(level, level.getCurrentDifficultyAt(entity.blockPosition()), MobSpawnType.COMMAND, null);
            level.addFreshEntity(entity);
            umi = entity;
            umiTicks = 0;
        } catch (Throwable t) {
            fail("UmiBozu summon", t.toString());
            finish(level.getServer());
        }
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            line("PASS " + name);
        } else {
            failures++;
            line("FAIL " + name + " :: " + detail);
        }
    }

    private static void fail(String name, String detail) {
        failures++;
        line("FAIL " + name + " :: " + detail);
    }

    private static void line(String text) {
        LINES.add(text);
        Constants.LOG.info("[SENGOKU-AUTOTEST] {}", text);
    }

    private static void finish(MinecraftServer server) {
        if (finished) {
            return;
        }
        finished = true;
        LINES.add(failures == 0 ? "RESULT PASS" : "RESULT FAIL " + failures);
        try {
            Path dir = server.getServerDirectory();
            Files.createDirectories(dir);
            Files.write(dir.resolve("sengoku-autotest-report.txt"), LINES, StandardCharsets.UTF_8);
        } catch (Throwable t) {
            Constants.LOG.error("[SENGOKU-AUTOTEST] cannot write report", t);
        }
        Constants.LOG.info("[SENGOKU-AUTOTEST] {} ({} lines)", failures == 0 ? "RESULT PASS" : "RESULT FAIL " + failures, LINES.size());
    }
}
