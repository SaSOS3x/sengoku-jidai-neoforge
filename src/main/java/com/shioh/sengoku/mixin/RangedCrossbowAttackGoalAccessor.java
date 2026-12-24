package com.shioh.sengoku.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RangedCrossbowAttackGoal.class)
public interface RangedCrossbowAttackGoalAccessor {
    @Mutable
    @Accessor("attackRadiusSqr")
    void sengoku$setAttackRadiusSqr(float var1);

    @Accessor("mob")
    Mob sengoku$getMob();
}
