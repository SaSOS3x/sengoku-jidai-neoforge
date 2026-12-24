package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.client.model.SengokuTwoHandBlockPose;
import com.shioh.sengoku.client.model.SengokuWindupPose;
import com.shioh.sengoku.entity.SengokuBlockingPoseEntity;
import com.shioh.sengoku.entity.SengokuWindupPoseEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.monster.AbstractIllager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(IllagerModel.class)
public abstract class IllagerModelTwoHandMixin<T extends AbstractIllager> {
    @Shadow
    private ModelPart rightArm;
    @Shadow
    private ModelPart leftArm;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/monster/AbstractIllager;FFFFF)V", at = @At("TAIL"))
    private void sengoku$applyCombatTelegraphPose(
        T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci
    ) {
        if (entity instanceof SengokuBlockingPoseEntity blockable && blockable.sengoku$isBlockingPose()) {
            SengokuTwoHandBlockPose.apply(this.rightArm, this.leftArm, entity.getMainArm());
        } else {
            if (entity instanceof SengokuWindupPoseEntity windup && windup.sengoku$isWindupPose()) {
                SengokuWindupPose.apply(this.rightArm, this.leftArm, entity.getMainArm());
            }
        }
    }
}
