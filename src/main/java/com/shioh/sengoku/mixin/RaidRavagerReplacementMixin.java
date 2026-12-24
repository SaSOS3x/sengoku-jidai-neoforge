package com.shioh.sengoku.mixin;

import com.shioh.sengoku.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Variant;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Raid.class)
public abstract class RaidRavagerReplacementMixin {
    @Inject(method = "joinRaid", at = @At("HEAD"), cancellable = true)
    private void replaceWithMountedRaider(int wave, Raider raider, BlockPos pos, boolean placeRaider, CallbackInfo ci) {
        if (raider == null
            || raider.getType() != ModEntities.KOBAYAKAWA_ASHIGARU
                && raider.getType() != ModEntities.KOBAYAKAWA_SAMURAI
                && raider.getType() != ModEntities.KOBAYAKAWA_SOHEI
                && raider.getType() != ModEntities.TAKEDA_ASHIGARU
                && raider.getType() != ModEntities.TAKEDA_SAMURAI
                && raider.getType() != ModEntities.TAKEDA_SOHEI
                && raider.getType() != ModEntities.SATOMI_ASHIGARU
                && raider.getType() != ModEntities.SATOMI_SAMURAI
                && raider.getType() != ModEntities.SATOMI_SOHEI) {
            if (raider != null
                && (raider.getType() == EntityType.RAVAGER || raider.getType() == EntityType.WITCH)
                && raider.level() instanceof ServerLevel serverLevel
                && pos != null) {
                raider.discard();
                EntityType<? extends Raider> riderType = serverLevel.random.nextBoolean() ? ModEntities.BANDIT : ModEntities.RONIN;
                Raider newRaider = (Raider)riderType.create(serverLevel);
                if (newRaider != null) {
                    newRaider.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, serverLevel.random.nextFloat() * 360.0F, 0.0F);
                    newRaider.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
                    Horse horse = (Horse)EntityType.HORSE.create(serverLevel);
                    if (horse != null) {
                        horse.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, serverLevel.random.nextFloat() * 360.0F, 0.0F);
                        horse.setTamed(true);
                        horse.setAge(0);
                        int variant = serverLevel.random.nextInt(35);
                        horse.setVariant(Variant.byId(variant));
                        double speed;
                        if (riderType == ModEntities.RONIN) {
                            speed = 0.35 + serverLevel.random.nextDouble() * 0.05;
                        } else {
                            speed = 0.25 + serverLevel.random.nextDouble() * 0.05;
                        }

                        horse.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(speed);
                        horse.equipSaddle(new ItemStack(Items.SADDLE), SoundSource.NEUTRAL);
                        if (serverLevel.random.nextFloat() < 0.7F) {
                            horse.setBodyArmorItem(new ItemStack(Items.IRON_HORSE_ARMOR));
                        } else {
                            horse.setBodyArmorItem(new ItemStack(Items.LEATHER_HORSE_ARMOR));
                        }

                        serverLevel.addFreshEntity(horse);
                        newRaider.startRiding(horse, true);
                    }

                    serverLevel.addFreshEntity(newRaider);
                    ((Raid)(Object)this).joinRaid(wave, newRaider, pos, true);
                }

                ci.cancel();
            }
        } else {
            ci.cancel();
        }
    }
}
