package com.shioh.sengoku.fabric;

import com.shioh.sengoku.block.ShojiFrameVariantBlock;
import com.shioh.sengoku.entity.AkugyoEntity;
import com.shioh.sengoku.entity.KamiikeHimeEntity;
import com.shioh.sengoku.entity.KojinEntity;
import com.shioh.sengoku.entity.NingyoEntity;
import com.shioh.sengoku.entity.WarlordEntity;
import com.shioh.sengoku.item.SweeplessItem;
import com.shioh.sengoku.registry.ParticleRegistry;
import com.shioh.sengoku.registry.SengokuBlocks;
import com.shioh.sengoku.registry.SoundRegistry;
import com.shioh.sengoku.system.PostureHandler;
import com.shioh.sengoku.system.WarmWaterSystem;
import com.shioh.sengoku.util.ShojiProperties;
import com.shioh.sengoku.util.TrapdoorStiffProperties;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@EventBusSubscriber(modid = com.shioh.sengoku.Constants.MOD_ID)
public class FabricEventManager {
    private static final ResourceLocation PERFECT_PARRY_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath("sengoku", "perfect_parry");
    private static final String PERFECT_PARRY_CRITERION = "land_perfect_parry";
    private static final Map<UUID, Long> WEAPON_USE_START_TICKS = new HashMap<>();
    private static final long IMMEDIATE_GUARD_GRACE_TICKS = 4L;
    private static final ResourceLocation PERFECT_PARRY_SPEED_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath("sengoku", "perfect_parry_speed_boost");
    private static final double PERFECT_PARRY_ATTACK_SPEED_MULTIPLIER = 2.0;
    private static final long PERFECT_PARRY_BOOST_DURATION_TICKS = 60L;
    private static final Map<UUID, Long> PERFECT_PARRY_BOOST_EXPIRY = new HashMap<>();
    private static final long PARTIAL_PARRY_OFFSET = 0L;
    private static final long PARTIAL_PARRY_DURATION = 12L;
    private static final float PARTIAL_PARRY_POSTURE_MULTIPLIER = 0.5F;

    private static boolean isWeaponBlockItem(ItemStack stack) {
        return !stack.isEmpty() && (stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem || stack.getItem() instanceof SweeplessItem);
    }

    private static boolean hasShieldEquipped(Player player) {
        return player.getMainHandItem().getItem() instanceof ShieldItem || player.getOffhandItem().getItem() instanceof ShieldItem;
    }

    private static boolean hasImmediateWeaponGuard(Player player) {
        if (player.level() != null && !PostureHandler.isGuardBroken(player) && !hasShieldEquipped(player)) {
            Long startTick = WEAPON_USE_START_TICKS.get(player.getUUID());
            if (startTick == null) {
                return false;
            }

            long elapsed = player.level().getGameTime() - startTick;
            return elapsed >= 0L && elapsed <= 4L && isWeaponBlockItem(player.getMainHandItem());
        } else {
            return false;
        }
    }

    private static ItemStack getBlockingItem(Player player) {
        ItemStack useItem = player.getUseItem();
        if (!useItem.isEmpty()) {
            return useItem;
        } else {
            return hasImmediateWeaponGuard(player) ? player.getMainHandItem() : ItemStack.EMPTY;
        }
    }

    private static boolean hasPartialParry(Player player, int perfectWindow) {
        if (player.level() == null || PostureHandler.isGuardBroken(player) || hasShieldEquipped(player)) {
            return false;
        }

        if (!isWeaponBlockItem(player.getMainHandItem())) {
            return false;
        }

        Long start = WEAPON_USE_START_TICKS.get(player.getUUID());
        if (start == null) {
            return false;
        }

        long elapsed = player.level().getGameTime() - start;
        long windowStart = perfectWindow + 0L;
        long windowEnd = windowStart + 12L;
        return elapsed >= windowStart && elapsed <= windowEnd;
    }

    private static void awardAdvancement(ServerPlayer player, ResourceLocation advancementId, String criterion) {
        AdvancementHolder holder = player.server.getAdvancements().get(advancementId);
        if (holder != null) {
            player.getAdvancements().award(holder, criterion);
        }
    }

    private static void grantPerfectParryAttackSpeedBoost(Player player) {
        try {
            AttributeInstance attackSpeedAttr = player.getAttribute(Attributes.ATTACK_SPEED);
            if (attackSpeedAttr == null) {
                return;
            }

            attackSpeedAttr.removeModifier(PERFECT_PARRY_SPEED_MODIFIER_ID);
            AttributeModifier boost = new AttributeModifier(PERFECT_PARRY_SPEED_MODIFIER_ID, 2.0, Operation.ADD_MULTIPLIED_TOTAL);
            attackSpeedAttr.addTransientModifier(boost);
            if (player.level() != null) {
                PERFECT_PARRY_BOOST_EXPIRY.put(player.getUUID(), player.level().getGameTime() + 60L);
            }
        } catch (Throwable var3) {
        }
    }

    private static void clearPerfectParryAttackSpeedBoost(Player player) {
        try {
            AttributeInstance attackSpeedAttr = player.getAttribute(Attributes.ATTACK_SPEED);
            if (attackSpeedAttr != null) {
                attackSpeedAttr.removeModifier(PERFECT_PARRY_SPEED_MODIFIER_ID);
            }
        } catch (Throwable var2) {
        }

        PERFECT_PARRY_BOOST_EXPIRY.remove(player.getUUID());
    }

    /**
     * Public entry point kept for the original call site. All hooks are registered automatically
     * through {@code @EventBusSubscriber}; calling this method is safe and only logs.
     */
    public static void init() {
        com.shioh.sengoku.Constants.LOG.info("FabricEventManager hooks active (NeoForge event bus)");
    }

    /**
     * Fabric {@code ServerLivingEntityEvents.ALLOW_DAMAGE} -> NeoForge {@link LivingIncomingDamageEvent}.
     * Returning {@code false} (cancel damage) maps to {@link LivingIncomingDamageEvent#setCanceled(boolean)}.
     * {@code originalAmount} maps to {@code event.getAmount()} (damage currently about to be applied).
     */
    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        DamageSource source = event.getSource();
        float originalAmount = event.getAmount();

                    try {
                        if (entity instanceof KojinEntity
                            || entity instanceof NingyoEntity
                            || entity instanceof KamiikeHimeEntity
                            || entity instanceof AkugyoEntity) {
                            try {
                                Method m = source.getClass().getMethod("getMsgId");
                                Object id = m.invoke(source);
                                if (id != null) {
                                    String sid = id.toString().toLowerCase();
                                    if (sid.contains("drown")) {
                                        event.setCanceled(true);
                            return;
                                    }
                                }
                            } catch (NoSuchMethodException nsme) {
                                try {
                                    String s = source.toString().toLowerCase();
                                    if (s.contains("drown")) {
                                        event.setCanceled(true);
                            return;
                                    }
                                } catch (Throwable var41) {
                                }
                            }
                        }
                    } catch (Throwable var49) {
                    }

                    if (entity instanceof Player player) {
                        boolean immediateWeaponGuard = hasImmediateWeaponGuard(player);
                        if (player.isBlocking() || immediateWeaponGuard) {
                            if (source.getDirectEntity() == null && source.getEntity() == null) {
                                return;
                            }

                            ItemStack blockingItem = getBlockingItem(player);
                            if (blockingItem.isEmpty()) {
                                return;
                            }

                            boolean isShield = blockingItem.getItem() instanceof ShieldItem;
                            boolean isWeaponBlock = isWeaponBlockItem(blockingItem);
                            LivingEntity attackerx = null;

                            try {
                                Entity direct = source.getDirectEntity();
                                Entity trueSource = source.getEntity();
                                if (direct instanceof LivingEntity directLiving) {
                                    attackerx = directLiving;
                                } else if (trueSource instanceof LivingEntity trueLiving) {
                                    attackerx = trueLiving;
                                }

                                if (attackerx != null) {
                                    try {
                                        int ticksUsing = 0;

                                        try {
                                            ticksUsing = player.getTicksUsingItem();
                                        } catch (Throwable var40) {
                                        }

                                        int BASE_PERFECT_WINDOW = 3;
                                        int PERFECT_WINDOW = !isShield && isWeaponBlock ? PostureHandler.getPerfectParryWindowTicks(blockingItem, 3) : 3;
                                        boolean perfect = false;

                                        try {
                                            Long start = WEAPON_USE_START_TICKS.get(player.getUUID());
                                            if (start != null && player.level() != null) {
                                                long now = player.level().getGameTime();
                                                if (now - start <= PERFECT_WINDOW) {
                                                    perfect = true;
                                                }
                                            }
                                        } catch (Throwable var39) {
                                        }

                                        if (!perfect && !isShield && isWeaponBlock && ticksUsing > 0 && ticksUsing <= PERFECT_WINDOW) {
                                            perfect = true;
                                        }

                                        if (perfect) {
                                            if (player instanceof ServerPlayer serverPlayer) {
                                                awardAdvancement(serverPlayer, PERFECT_PARRY_ADVANCEMENT, "land_perfect_parry");
                                            }

                                            boolean isWoodenParryWeapon = false;

                                            try {
                                                String parryItemId = blockingItem.getItem().toString().toLowerCase();
                                                isWoodenParryWeapon = parryItemId.contains("wooden_")
                                                    || parryItemId.contains("wood_")
                                                    || parryItemId.contains("_wood");
                                            } catch (Throwable var46) {
                                            }

                                            SoundEvent perfectParrySound = isWoodenParryWeapon ? SoundEvents.SHIELD_BLOCK : SoundRegistry.PERFECT_PARRY;
                                            float perfectParryPitch = isWoodenParryWeapon
                                                ? 1.5F + player.level().random.nextFloat() * 0.2F
                                                : 0.9F + player.level().random.nextFloat() * 0.2F;

                                            try {
                                                if (!player.level().isClientSide && player.level() instanceof ServerLevel serverLevel) {
                                                    serverLevel.playSound(
                                                        null, player.blockPosition(), perfectParrySound, SoundSource.PLAYERS, 1.0F, perfectParryPitch
                                                    );
                                                    double lookX = -Math.sin(Math.toRadians(player.getYRot())) * Math.cos(Math.toRadians(player.getXRot()));
                                                    double lookY = -Math.sin(Math.toRadians(player.getXRot()));
                                                    double lookZ = Math.cos(Math.toRadians(player.getYRot())) * Math.cos(Math.toRadians(player.getXRot()));
                                                    serverLevel.sendParticles(
                                                        ParticleRegistry.BLOCK_PARTICLE,
                                                        player.getX() + lookX * 1.5,
                                                        player.getEyeY() + lookY * 1.5,
                                                        player.getZ() + lookZ * 1.5,
                                                        1,
                                                        0.0,
                                                        0.0,
                                                        0.0,
                                                        0.0
                                                    );
                                                    serverLevel.sendParticles(
                                                        ParticleRegistry.POSTURE_SPARK,
                                                        player.getX(),
                                                        player.getY() + 1.5,
                                                        player.getZ(),
                                                        20,
                                                        0.4,
                                                        0.4,
                                                        0.4,
                                                        0.12
                                                    );
                                                } else {
                                                    try {
                                                        player.level()
                                                            .playSound(
                                                                null,
                                                                player.getX(),
                                                                player.getY(),
                                                                player.getZ(),
                                                                perfectParrySound,
                                                                SoundSource.PLAYERS,
                                                                1.0F,
                                                                perfectParryPitch
                                                            );
                                                    } catch (Throwable var38) {
                                                    }

                                                    try {
                                                        player.level()
                                                            .addParticle(
                                                                ParticleRegistry.POSTURE_SPARK,
                                                                player.getX(),
                                                                player.getY() + 1.5,
                                                                player.getZ(),
                                                                0.0,
                                                                0.0,
                                                                0.0
                                                            );
                                                    } catch (Throwable var37) {
                                                    }
                                                }
                                            } catch (Throwable var45) {
                                            }

                                            try {
                                                boolean isProjectileAttack = source.getDirectEntity() instanceof Projectile;
                                                if (!isProjectileAttack
                                                    && attackerx instanceof LivingEntity livingAttacker
                                                    && !(livingAttacker instanceof WarlordEntity)) {
                                                    Vec3 dir = new Vec3(livingAttacker.getX() - player.getX(), 0.0, livingAttacker.getZ() - player.getZ());
                                                    if (dir.length() > 1.0E-6) {
                                                        dir = dir.normalize();
                                                    } else {
                                                        dir = new Vec3(0.0, 0.0, 0.0);
                                                    }

                                                    livingAttacker.setDeltaMovement(livingAttacker.getDeltaMovement().add(dir.scale(1.2)));
                                                    livingAttacker.hurtMarked = true;

                                                    try {
                                                        livingAttacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 4, false, false, true));
                                                    } catch (Throwable var35) {
                                                    }
                                                }
                                            } catch (Throwable var36) {
                                            }

                                            try {
                                                if (attackerx instanceof LivingEntity livingAttacker) {
                                                    PostureHandler.redirectPerfectParryPostureDamage(livingAttacker, originalAmount, player);
                                                    PostureHandler.applyPerfectParryPostureDamage(player, originalAmount, livingAttacker);
                                                }
                                            } catch (Throwable var34) {
                                            }

                                            grantPerfectParryAttackSpeedBoost(player);
                                            event.setCanceled(true);
                            return;
                                        }

                                        if (!isShield && isWeaponBlock) {
                                            boolean partial = hasPartialParry(player, PERFECT_WINDOW);
                                            if (partial) {
                                                try {
                                                    boolean isWoodenPartialWeapon = false;

                                                    try {
                                                        String partialItemId = blockingItem.getItem().toString().toLowerCase();
                                                        isWoodenPartialWeapon = partialItemId.contains("wooden_")
                                                            || partialItemId.contains("wood_")
                                                            || partialItemId.contains("_wood");
                                                    } catch (Throwable var43) {
                                                    }

                                                    SoundEvent partialParrySound = isWoodenPartialWeapon
                                                        ? SoundEvents.SHIELD_BLOCK
                                                        : SoundRegistry.PARTIAL_PARRY;
                                                    if (!player.level().isClientSide && player.level() instanceof ServerLevel serverLevel) {
                                                        serverLevel.playSound(
                                                            null,
                                                            player.blockPosition(),
                                                            partialParrySound,
                                                            SoundSource.PLAYERS,
                                                            1.0F,
                                                            0.85F + player.level().random.nextFloat() * 0.2F
                                                        );
                                                    } else {
                                                        try {
                                                            player.level()
                                                                .playSound(
                                                                    null,
                                                                    player.getX(),
                                                                    player.getY(),
                                                                    player.getZ(),
                                                                    partialParrySound,
                                                                    SoundSource.PLAYERS,
                                                                    1.0F,
                                                                    0.85F + player.level().random.nextFloat() * 0.2F
                                                                );
                                                        } catch (Throwable var33) {
                                                        }
                                                    }
                                                } catch (Throwable var44) {
                                                }

                                                try {
                                                    PostureHandler.applyPartialParryPostureDamage(player, originalAmount * 0.5F, attackerx);
                                                } catch (Throwable var32) {
                                                }

                                                try {
                                                    double attackerPower = 0.0;

                                                    try {
                                                        AttributeInstance attr = attackerx.getAttribute(Attributes.ATTACK_DAMAGE);
                                                        if (attr != null) {
                                                            attackerPower = attr.getValue();
                                                        }
                                                    } catch (Throwable var30) {
                                                    }

                                                    double damageForScale = Math.max(originalAmount, attackerPower);
                                                    double attackerPushScale = Math.min(0.25 * damageForScale, 1.0);
                                                    Vec3 dir = new Vec3(player.getX() - attackerx.getX(), 0.0, player.getZ() - attackerx.getZ()).normalize();
                                                    attackerx.setDeltaMovement(attackerx.getDeltaMovement().add(dir.scale(attackerPushScale)));
                                                    attackerx.hurtMarked = true;
                                                } catch (Throwable var31) {
                                                }

                                                event.setCanceled(true);
                            return;
                                            }
                                        }
                                    } catch (Throwable var47) {
                                    }

                                    try {
                                        double attackerPower = 0.0;

                                        try {
                                            if (attackerx instanceof LivingEntity le) {
                                                AttributeInstance attr = le.getAttribute(Attributes.ATTACK_DAMAGE);
                                                if (attr != null) {
                                                    attackerPower = attr.getValue();
                                                }
                                            }
                                        } catch (Throwable var28) {
                                        }

                                        double damageForScale = Math.max(originalAmount, attackerPower);
                                        double attackerPushScale = Math.min(0.25 * damageForScale, 1.0);
                                        Vec3 dir = new Vec3(player.getX() - attackerx.getX(), 0.0, player.getZ() - attackerx.getZ()).normalize();
                                        attackerx.setDeltaMovement(attackerx.getDeltaMovement().add(dir.scale(attackerPushScale)));
                                        attackerx.hurtMarked = true;
                                    } catch (Throwable var29) {
                                    }
                                }

                                try {
                                    double attackerPower = 0.0;

                                    try {
                                        if (attackerx instanceof LivingEntity le) {
                                            AttributeInstance attr = le.getAttribute(Attributes.ATTACK_DAMAGE);
                                            if (attr != null) {
                                                attackerPower = attr.getValue();
                                            }
                                        }
                                    } catch (Throwable var26) {
                                    }

                                    double damageForScale = Math.max(originalAmount, attackerPower);
                                    double scale = Math.min(0.12 * damageForScale, 0.5);
                                    if (attackerx != null) {
                                        Vec3 pushTo = new Vec3(player.getX() - attackerx.getX(), 0.0, player.getZ() - attackerx.getZ());
                                        if (pushTo.length() > 1.0E-4) {
                                            pushTo = pushTo.normalize().scale(scale);
                                        } else {
                                            pushTo = new Vec3(0.0, 0.0, 0.0);
                                        }

                                        player.setDeltaMovement(player.getDeltaMovement().add(pushTo));
                                        player.hurtMarked = true;
                                    } else {
                                        Vec3 look = player.getLookAngle();
                                        Vec3 back = new Vec3(-look.x, 0.0, -look.z);
                                        if (back.length() < 1.0E-6) {
                                            back = new Vec3(0.0, 0.0, 1.0);
                                        }

                                        back = back.normalize().scale(Math.max(0.06, scale * 0.9));
                                        player.setDeltaMovement(player.getDeltaMovement().add(back));
                                        player.hurtMarked = true;
                                    }
                                } catch (Throwable var27) {
                                }
                            } catch (Throwable var48) {
                            }

                            boolean broken = false;
                            if (!isShield) {
                                broken = PostureHandler.applyPostureDamage(player, originalAmount, attackerx);
                            } else {
                                try {
                                    if (!blockingItem.isEmpty()) {
                                        int durabilityLoss = 1 + Mth.floor(originalAmount * 0.5F);
                                        durabilityLoss = Math.min(durabilityLoss, 2);
                                        EquipmentSlot slot = EquipmentSlot.MAINHAND;
                                        if (player.getItemInHand(InteractionHand.OFF_HAND) == blockingItem) {
                                            slot = EquipmentSlot.OFFHAND;
                                        } else if (player.getItemInHand(InteractionHand.MAIN_HAND) == blockingItem) {
                                            slot = EquipmentSlot.MAINHAND;
                                        } else {
                                            slot = EquipmentSlot.OFFHAND;
                                        }

                                        blockingItem.hurtAndBreak(durabilityLoss, player, slot);
                                    }
                                } catch (Throwable var25) {
                                }
                            }

                            playBlockEffects(player, source);
                            if (broken) {
                                player.disableShield();
                            }

                            event.setCanceled(true);
                            return;
                        }
                    }

                    return;
    }

    /**
     * Fabric {@code UseItemCallback} -> NeoForge {@link PlayerInteractEvent.RightClickItem}.
     * The callback always passed; not cancelling the event keeps vanilla {@code Item#use} behaviour.
     */
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        Level world = event.getLevel();
        InteractionHand hand = event.getHand();

                    try {
                        ItemStack stack = player.getItemInHand(hand);
                        boolean isWeapon = stack != null
                            && !stack.isEmpty()
                            && (stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem || stack.getItem() instanceof SweeplessItem);
                        if (isWeapon && !hasShieldEquipped(player)) {
                            try {
                                player.startUsingItem(hand);
                            } catch (Throwable var8) {
                            }

                            try {
                                if (!world.isClientSide) {
                                    try {
                                        WEAPON_USE_START_TICKS.put(player.getUUID(), world.getGameTime());
                                    } catch (Throwable var6) {
                                    }
                                }
                            } catch (Throwable var7) {
                            }
                        }
                    } catch (Throwable var9) {
                    }

                    return;
    }

    /**
     * Fabric {@code UseBlockCallback} -> NeoForge {@link PlayerInteractEvent.RightClickBlock}.
     * Non-PASS results cancel the event with the same {@code InteractionResult} as cancellation result.
     */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        Level world = event.getLevel();
        InteractionHand hand = event.getHand();
        BlockHitResult hitResult = event.getHitVec();

                    try {
                        BlockPos pos = hitResult.getBlockPos();
                        BlockState state = world.getBlockState(pos);

                        try {
                            if (state.getBlock() instanceof ShojiFrameVariantBlock) {
                                ItemStack stack = player.getItemInHand(hand);
                                if (stack != null && !stack.isEmpty() && stack.getItem() == Items.SHEARS) {
                                    int current = (Integer)state.getValue(ShojiProperties.DAMAGED);
                                    if (!world.isClientSide && current < 3) {
                                        world.setBlock(pos, (BlockState)state.setValue(ShojiProperties.DAMAGED, current + 1), 3);
                                        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                                        stack.hurtAndBreak(1, player, slot);
                                        world.playSound(
                                            null,
                                            pos.getX() + 0.5,
                                            pos.getY() + 0.5,
                                            pos.getZ() + 0.5,
                                            SoundEvents.PAINTING_BREAK,
                                            SoundSource.BLOCKS,
                                            1.0F,
                                            1.0F
                                        );
                                    }

                                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.sidedSuccess(world.isClientSide));
                    return;
                                }

                                if (stack != null && !stack.isEmpty() && stack.getItem() == Items.PAPER) {
                                    int current = (Integer)state.getValue(ShojiProperties.DAMAGED);
                                    if (!world.isClientSide && current > 1) {
                                        world.setBlock(pos, (BlockState)state.setValue(ShojiProperties.DAMAGED, current - 1), 3);
                                        if (!player.isCreative()) {
                                            stack.shrink(1);
                                        }

                                        world.playSound(
                                            null,
                                            pos.getX() + 0.5,
                                            pos.getY() + 0.5,
                                            pos.getZ() + 0.5,
                                            SoundEvents.PAINTING_PLACE,
                                            SoundSource.BLOCKS,
                                            1.0F,
                                            1.0F
                                        );
                                    }

                                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.sidedSuccess(world.isClientSide));
                    return;
                                }

                                if (stack != null && !stack.isEmpty() && stack.getItem() == Items.YELLOW_DYE) {
                                    if (!world.isClientSide && !(Boolean)state.getValue(ShojiProperties.AGED)) {
                                        world.setBlock(pos, (BlockState)state.setValue(ShojiProperties.AGED, true), 3);
                                        if (!player.isCreative()) {
                                            stack.shrink(1);
                                        }

                                        world.playSound(
                                            null,
                                            pos.getX() + 0.5,
                                            pos.getY() + 0.5,
                                            pos.getZ() + 0.5,
                                            SoundEvents.PAINTING_PLACE,
                                            SoundSource.BLOCKS,
                                            1.0F,
                                            1.0F
                                        );
                                    }

                                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.sidedSuccess(world.isClientSide));
                    return;
                                }

                                if (stack != null && !stack.isEmpty() && stack.getItem() == Items.WHITE_DYE) {
                                    if (!world.isClientSide && (Boolean)state.getValue(ShojiProperties.AGED)) {
                                        world.setBlock(pos, (BlockState)state.setValue(ShojiProperties.AGED, false), 3);
                                        if (!player.isCreative()) {
                                            stack.shrink(1);
                                        }

                                        world.playSound(
                                            null,
                                            pos.getX() + 0.5,
                                            pos.getY() + 0.5,
                                            pos.getZ() + 0.5,
                                            SoundEvents.PAINTING_BREAK,
                                            SoundSource.BLOCKS,
                                            1.0F,
                                            1.0F
                                        );
                                    }

                                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.sidedSuccess(world.isClientSide));
                    return;
                                }
                            }
                        } catch (Exception var12) {
                        }

                        try {
                            ItemStack held = player.getItemInHand(hand);
                            if (held != null && !held.isEmpty() && held.getItem() == Items.SLIME_BALL) {
                                FabricEventManager.ConversionTarget target = getLacqueredConversion(state.getBlock());
                                if (target != null) {
                                    Block lacquered = target.isLog
                                        ? SengokuBlocks.LACQUERED_LOGS.get("lacquered_" + target.woodName + "_log")
                                        : SengokuBlocks.LACQUERED_WOODS.get("lacquered_" + target.woodName + "_wood");
                                    if (lacquered != null) {
                                        if (!world.isClientSide) {
                                            Axis axis = state.hasProperty(RotatedPillarBlock.AXIS) ? (Axis)state.getValue(RotatedPillarBlock.AXIS) : Axis.Y;
                                            BlockState newState = lacquered.defaultBlockState();
                                            if (newState.hasProperty(RotatedPillarBlock.AXIS)) {
                                                newState = (BlockState)newState.setValue(RotatedPillarBlock.AXIS, axis);
                                            }

                                            world.setBlock(pos, newState, 3);
                                            if (!player.isCreative()) {
                                                held.shrink(1);
                                            }

                                            world.playSound(null, pos, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                                        }

                                        event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.sidedSuccess(world.isClientSide));
                    return;
                                    }
                                }
                            }
                        } catch (Exception var11) {
                        }

                        if (!(state.getBlock() instanceof TrapDoorBlock)) {
                            return;
                        }

                        ItemStack stack = player.getItemInHand(hand);
                        boolean holdingDebug = stack != null && !stack.isEmpty() && stack.getItem() == Items.DEBUG_STICK;
                        if (stack != null && !stack.isEmpty() && stack.getItem() == Items.SLIME_BALL) {
                            if (!world.isClientSide) {
                                boolean curr = (Boolean)state.getValue(TrapdoorStiffProperties.STIFF);
                                if (!curr) {
                                    world.setBlock(pos, (BlockState)state.setValue(TrapdoorStiffProperties.STIFF, true), 3);
                                    if (!player.isCreative()) {
                                        stack.shrink(1);
                                    }

                                    world.playSound(null, pos, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                                }
                            }

                            event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.sidedSuccess(world.isClientSide));
                    return;
                        }

                        if (holdingDebug) {
                            if (!world.isClientSide) {
                                boolean curr = (Boolean)state.getValue(TrapdoorStiffProperties.STIFF);
                                world.setBlock(pos, (BlockState)state.setValue(TrapdoorStiffProperties.STIFF, !curr), 3);
                            }

                            event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.sidedSuccess(world.isClientSide));
                    return;
                        }

                        if ((Boolean)state.getValue(TrapdoorStiffProperties.STIFF)) {
                            event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.FAIL);
                    return;
                        }
                    } catch (Exception var13) {
                    }

                    return;
    }

    /** Fabric END_SERVER_TICK: warm water for players + ice melting near magma. */
    @SubscribeEvent
    public static void onServerTickWarmWater(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                try {
                    if (isNether(player.serverLevel())) {
                        continue;
                    }
                } catch (Throwable var5) {
                }

                WarmWaterSystem.handlePlayerInWater(player);
            }

            for (ServerLevel level : server.getAllLevels()) {
                try {
                    if (isNether(level)) {
                        continue;
                    }
                } catch (Throwable var4) {
                }

                WarmWaterSystem.meltIceNearMagma(level);
            }
    }

    /** Fabric END_SERVER_TICK: expire old weapon-use timestamps. */
    @SubscribeEvent
    public static void onServerTickWeaponUse(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();

            long now = server.overworld().getGameTime();
            WEAPON_USE_START_TICKS.entrySet().removeIf(entry -> now - entry.getValue() > 40L);
    }

    /** Fabric {@code AttackEntityCallback} -> NeoForge {@link AttackEntityEvent}; clears the parry speed boost on attack. */
    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        Level world = player.level();

            if (!world.isClientSide && PERFECT_PARRY_BOOST_EXPIRY.containsKey(player.getUUID())) {
                clearPerfectParryAttackSpeedBoost(player);
            }

            return;
    }

    /** Fabric END_SERVER_TICK: expire the perfect-parry attack-speed boost. */
    @SubscribeEvent
    public static void onServerTickParryBoost(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();

            long now = server.overworld().getGameTime();
            PERFECT_PARRY_BOOST_EXPIRY.entrySet().removeIf(entry -> {
                if (now >= entry.getValue()) {
                    ServerPlayer p = server.getPlayerList().getPlayer(entry.getKey());
                    if (p != null) {
                        try {
                            AttributeInstance attr = p.getAttribute(Attributes.ATTACK_SPEED);
                            if (attr != null) {
                                attr.removeModifier(PERFECT_PARRY_SPEED_MODIFIER_ID);
                            }
                        } catch (Throwable var6) {
                        }
                    }

                    return true;
                } else {
                    return false;
                }
            });
    }


    private static boolean isNether(Level level) {
        try {
            ResourceLocation loc = level.dimension().location();
            if (loc != null) {
                return "the_nether".equals(loc.getPath());
            }
        } catch (Throwable var2) {
        }

        return false;
    }

    private static FabricEventManager.ConversionTarget getLacqueredConversion(Block source) {
        if (source == Blocks.OAK_LOG) {
            return new FabricEventManager.ConversionTarget("oak", true);
        } else if (source == Blocks.OAK_WOOD) {
            return new FabricEventManager.ConversionTarget("oak", false);
        } else if (source == Blocks.BIRCH_LOG) {
            return new FabricEventManager.ConversionTarget("birch", true);
        } else if (source == Blocks.BIRCH_WOOD) {
            return new FabricEventManager.ConversionTarget("birch", false);
        } else if (source == Blocks.SPRUCE_LOG) {
            return new FabricEventManager.ConversionTarget("black_pine", true);
        } else if (source == Blocks.SPRUCE_WOOD) {
            return new FabricEventManager.ConversionTarget("black_pine", false);
        } else if (source == Blocks.DARK_OAK_LOG) {
            return new FabricEventManager.ConversionTarget("dark_cedar", true);
        } else if (source == Blocks.DARK_OAK_WOOD) {
            return new FabricEventManager.ConversionTarget("dark_cedar", false);
        } else if (source == Blocks.ACACIA_LOG) {
            return new FabricEventManager.ConversionTarget("keyaki", true);
        } else if (source == Blocks.ACACIA_WOOD) {
            return new FabricEventManager.ConversionTarget("keyaki", false);
        } else if (source == Blocks.JUNGLE_LOG) {
            return new FabricEventManager.ConversionTarget("kiso", true);
        } else if (source == Blocks.JUNGLE_WOOD) {
            return new FabricEventManager.ConversionTarget("kiso", false);
        } else if (source == Blocks.MANGROVE_LOG) {
            return new FabricEventManager.ConversionTarget("mangrove", true);
        } else if (source == Blocks.MANGROVE_WOOD) {
            return new FabricEventManager.ConversionTarget("mangrove", false);
        } else if (source == Blocks.BAMBOO_BLOCK) {
            return new FabricEventManager.ConversionTarget("bamboo", true);
        } else if (source == Blocks.CRIMSON_STEM) {
            return new FabricEventManager.ConversionTarget("bloodgood", true);
        } else if (source == Blocks.CRIMSON_HYPHAE) {
            return new FabricEventManager.ConversionTarget("bloodgood", false);
        } else if (source == Blocks.WARPED_STEM) {
            return new FabricEventManager.ConversionTarget("weeping_willow", true);
        } else if (source == Blocks.WARPED_HYPHAE) {
            return new FabricEventManager.ConversionTarget("weeping_willow", false);
        } else if (source == Blocks.CHERRY_LOG) {
            return new FabricEventManager.ConversionTarget("sakura", true);
        } else {
            return source == Blocks.CHERRY_WOOD ? new FabricEventManager.ConversionTarget("sakura", false) : null;
        }
    }

    private static void playBlockEffects(Player player, DamageSource source) {
        ItemStack blockingItem = player.getUseItem();
        boolean isWeaponBlock = blockingItem.getItem() instanceof SwordItem
            || blockingItem.getItem() instanceof AxeItem
            || blockingItem.getItem() instanceof SweeplessItem;
        boolean isWoodenWeapon = false;

        try {
            String itemId = blockingItem.getItem().toString().toLowerCase();
            isWoodenWeapon = itemId.contains("wooden_") || itemId.contains("wood_") || itemId.contains("_wood");
        } catch (Throwable var6) {
        }

        if (isWeaponBlock && isWoodenWeapon) {
            player.level()
                .playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.SHIELD_BLOCK,
                    SoundSource.PLAYERS,
                    1.0F,
                    0.8F + player.level().random.nextFloat() * 0.4F
                );
        } else if (isWeaponBlock) {
            player.level()
                .playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundRegistry.WEAPON_PARRY,
                    SoundSource.PLAYERS,
                    1.0F,
                    0.8F + player.level().random.nextFloat() * 0.4F
                );
        } else {
            player.level()
                .playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.SHIELD_BLOCK,
                    SoundSource.PLAYERS,
                    1.0F,
                    0.8F + player.level().random.nextFloat() * 0.4F
                );
        }
    }

    private static class ConversionTarget {
        final String woodName;
        final boolean isLog;

        ConversionTarget(String woodName, boolean isLog) {
            this.woodName = woodName;
            this.isLog = isLog;
        }
    }
}
