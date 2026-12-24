package com.shioh.sengoku.mixin.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@OnlyIn(Dist.CLIENT)
@Mixin(IllagerModel.class)
public interface IllagerModelAccessor {
    @Accessor("rightArm")
    ModelPart getRightArm();

    @Accessor("leftArm")
    ModelPart getLeftArm();
}
