package com.shioh.sengoku.util;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.registry.ModEntities;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;

public final class RaidSpawnSuppressionUtil {
    private static final Set<EntityType<?>> RAID_PARTICIPANT_TYPES = Set.of(
        EntityType.PILLAGER,
        EntityType.VINDICATOR,
        EntityType.EVOKER,
        EntityType.RAVAGER,
        EntityType.WITCH,
        EntityType.ILLUSIONER,
        ModEntities.BANDIT,
        ModEntities.RONIN
    );
    private static final double SUPPRESSION_RADIUS_SQR = 9216.0;

    private RaidSpawnSuppressionUtil() {
    }

    public static boolean allowedDuringRaid(LevelAccessor level, BlockPos pos, EntityType<?> type) {
        if (RAID_PARTICIPANT_TYPES.contains(type)) {
            return true;
        }

        if (level instanceof ServerLevelAccessor sla && sla.getLevel() instanceof ServerLevel serverLevel) {
            Raid raid = serverLevel.getRaidAt(pos);
            if (raid == null) {
                return true;
            } else if (!raid.isActive()) {
                com.shioh.sengoku.Constants.LOG.debug("[sengoku] raidSuppression: raid at {} found but not active, allowing {}", pos, type);
                return true;
            } else {
                double distSqr = pos.distSqr(raid.getCenter());
                boolean suppressed = distSqr <= 9216.0;
                com.shioh.sengoku.Constants.LOG
                    .debug(
                        "[sengoku] raidSuppression: type={} pos={} raidCenter={} distSqr={} threshold={} suppressed={}",
                        new Object[]{type, pos, raid.getCenter(), distSqr, 9216.0, suppressed}
                    );
                return !suppressed;
            }
        } else {
            com.shioh.sengoku.Constants.LOG.debug("[sengoku] raidSuppression: not a ServerLevel, allowing {}", type);
            return true;
        }
    }
}
