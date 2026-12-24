package com.shioh.sengoku.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shioh.sengoku.entity.SengokuBlockingPoseEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(LivingEntityRenderer.class)
public abstract class VindicatorAlwaysShowWeaponMixin<T extends LivingEntity, M extends EntityModel<T>> {
    @Shadow
    protected M model;

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V", ordinal = 0))
    private void sengoku$forceRenderWeapon(
        T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci
    ) {
        if (entity instanceof Vindicator vindicator) {
            if (this.model instanceof IllagerModel) {
                if (vindicator.isUsingItem()) {
                    ItemStack stack = vindicator.getMainHandItem();
                    if (!stack.isEmpty()) {
                        IllagerModel<Vindicator> illagerModel = (IllagerModel<Vindicator>)this.model;
                        boolean blocking = vindicator instanceof SengokuBlockingPoseEntity b && b.sengoku$isBlockingPose();
                        poseStack.pushPose();
                        illagerModel.translateToHand(HumanoidArm.RIGHT, poseStack);
                        if (blocking) {
                            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
                            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                            poseStack.translate(0.007936508F, 0.125F, -0.625F);
                        } else {
                            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
                            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                            poseStack.translate(0.007936508F, 0.125F, -0.625F);
                        }

                        Minecraft.getInstance()
                            .gameRenderer
                            .itemInHandRenderer
                            .renderItem(vindicator, stack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, poseStack, buffer, packedLight);
                        poseStack.popPose();
                    }
                }
            }
        }
    }
}
