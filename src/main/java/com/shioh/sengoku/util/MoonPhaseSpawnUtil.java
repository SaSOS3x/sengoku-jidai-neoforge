package com.shioh.sengoku.util;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;

public final class MoonPhaseSpawnUtil {
    private MoonPhaseSpawnUtil() {
    }

    public static boolean allowedByMoonPhase(LevelAccessor level, BlockPos pos, RandomSource random) {
        if (pos.getY() <= 62) {
            return true;
        } else if (!(level instanceof ServerLevelAccessor sla)) {
            return true;
        } else {
            if (!sla.getLevel().dimensionType().natural()) {
                return true;
            }

            int moonPhase = sla.getLevel().getMoonPhase();

            float cancelChance = switch (moonPhase) {
                case 0 -> 1.0F;
                case 1 -> 0.7F;
                case 2 -> 0.5F;
                case 3 -> 0.3F;
                case 4 -> 0.0F;
                case 5 -> 0.3F;
                case 6 -> 0.5F;
                case 7 -> 0.7F;
                default -> 0.0F;
            };
            return cancelChance <= 0.0F || random.nextFloat() >= cancelChance;
        }
    }
}
