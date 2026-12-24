package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.client.model.SengokuTwoHandBlockPose;
import com.shioh.sengoku.entity.SengokuBlockingPoseEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.world.entity.monster.AbstractIllager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(IllagerModel.class)
public abstract class IllagerModelBlockPoseMixin<T extends AbstractIllager> {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/monster/AbstractIllager;FFFFF)V", at = @At("TAIL"))
    private void sengoku$applyBlockPose(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (entity instanceof SengokuBlockingPoseEntity b && b.sengoku$isBlockingPose()) {
            IllagerModelAccessor accessor = (IllagerModelAccessor)(Object)this;
            SengokuTwoHandBlockPose.apply(accessor.getRightArm(), accessor.getLeftArm(), entity.getMainArm());
        }
    }
}
