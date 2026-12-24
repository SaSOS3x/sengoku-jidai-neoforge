package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.PatrolHorseAccess;
import com.shioh.sengoku.fabric.HorsePatrolManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Horse.class)
public class HorsePatrolDespawnMixin implements PatrolHorseAccess {
    @Unique
    private boolean sengoku$needsDespawn = false;
    @Unique
    private long sengoku$patrolSpawnTime = 0L;

    @Inject(method = "mobInteract", at = @At("HEAD"))
    private void onPlayerInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        this.sengoku$needsDespawn = false;

        try {
            Horse horse = (Horse)(Object)this;
            HorsePatrolManager.onPlayerInteracted(horse);
            if (horse.getTags().contains("sengoku_needs_despawn")) {
                horse.removeTag("sengoku_needs_despawn");
            }
        } catch (Throwable var5) {
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void onSaveData(CompoundTag tag, CallbackInfo ci) {
        if (this.sengoku$needsDespawn) {
            tag.putBoolean("NeedsDespawn", true);
            tag.putLong("PatrolSpawnTime", this.sengoku$patrolSpawnTime);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void onLoadData(CompoundTag tag, CallbackInfo ci) {
        this.sengoku$needsDespawn = tag.getBoolean("NeedsDespawn");
        this.sengoku$patrolSpawnTime = tag.getLong("PatrolSpawnTime");
        Horse horse = (Horse)(Object)this;

        try {
            if (!this.sengoku$needsDespawn && horse.getTags().contains("sengoku_needs_despawn")) {
                this.sengoku$needsDespawn = true;
                this.sengoku$patrolSpawnTime = horse.level().getGameTime();
            }
        } catch (Throwable var5) {
        }
    }

    @Unique
    @Override
    public void sengoku$setNeedsDespawn(boolean value, long spawnTime) {
        this.sengoku$needsDespawn = value;
        this.sengoku$patrolSpawnTime = spawnTime;
    }
}
