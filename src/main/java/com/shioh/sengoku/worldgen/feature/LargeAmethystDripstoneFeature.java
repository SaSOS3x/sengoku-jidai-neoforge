package com.shioh.sengoku.worldgen.feature;

import com.mojang.serialization.Codec;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.LargeDripstoneConfiguration;
import net.minecraft.world.level.material.Fluids;

public class LargeAmethystDripstoneFeature extends Feature<LargeDripstoneConfiguration> {
    private static final BlockState TIP_STATE = Blocks.BUDDING_AMETHYST.defaultBlockState();
    private static final BlockState BODY_STATE = Blocks.BUDDING_AMETHYST.defaultBlockState();

    public LargeAmethystDripstoneFeature(Codec<LargeDripstoneConfiguration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<LargeDripstoneConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        LargeDripstoneConfiguration cfg = (LargeDripstoneConfiguration)context.config();
        OptionalInt floorY = findSurface(level, origin, cfg.floorToCeilingSearchRange, Direction.DOWN);
        OptionalInt ceilingY = findSurface(level, origin, cfg.floorToCeilingSearchRange, Direction.UP);
        if (!floorY.isEmpty() && !ceilingY.isEmpty()) {
            int floor = floorY.getAsInt();
            int ceiling = ceilingY.getAsInt();
            int gap = ceiling - floor;
            if (gap < 4) {
                return false;
            }

            float radius = cfg.columnRadius.sample(random);
            float maxRadiusForGap = gap * cfg.maxColumnRadiusToCaveHeightRatio;
            radius = Math.min(radius, maxRadiusForGap);
            if (radius < 1.0F) {
                return false;
            }

            float heightScale = cfg.heightScale.sample(random);
            float stalactiteBluntness = cfg.stalactiteBluntness.sample(random);
            float stalagmiteBluntness = cfg.stalagmiteBluntness.sample(random);
            float windSpeed = cfg.windSpeed.sample(random);
            boolean applyWind = radius >= cfg.minRadiusForWind && Math.max(stalactiteBluntness, stalagmiteBluntness) >= cfg.minBluntnessForWind;
            int cx = origin.getX();
            int cz = origin.getZ();
            int r = Mth.ceil(radius);
            float floorReach = Math.max(1.0F, gap * heightScale);
            float ceilingReach = Math.max(1.0F, gap * heightScale);
            float floorP = Mth.lerp(stalagmiteBluntness, 2.0F, 6.0F);
            float ceilingP = Mth.lerp(stalactiteBluntness, 2.0F, 6.0F);
            int topOfFloorCone = Math.min(ceiling, floor + Mth.ceil(floorReach));
            int bottomOfCeilingCone = Math.max(floor, ceiling - Mth.ceil(ceilingReach));

            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    for (int y = floor; y <= topOfFloorCone; y++) {
                        float hf = (y - floor) / floorReach;
                        if (!(hf > 1.0F)) {
                            float windX = 0.0F;
                            float windZ = 0.0F;
                            if (applyWind) {
                                float wind = (y - floor) * windSpeed;
                                windX = (float)Math.sin(wind) * radius * 0.3F;
                                windZ = (float)Math.cos(wind) * radius * 0.3F;
                            }

                            float rd = (float)Math.sqrt((dx - windX) * (dx - windX) + (dz - windZ) * (dz - windZ)) / radius;
                            if (!(rd > 1.0F)) {
                                float value = (float)(Math.pow(rd, floorP) + Math.pow(hf, floorP));
                                if (!(value > 1.0F)) {
                                    BlockState state = hf > 0.75F ? TIP_STATE : BODY_STATE;
                                    placeIfReplaceable(level, cx + dx, y, cz + dz, state);
                                }
                            }
                        }
                    }

                    for (int y = ceiling; y >= bottomOfCeilingCone; y--) {
                        float hf = (ceiling - y) / ceilingReach;
                        if (!(hf > 1.0F)) {
                            float windX = 0.0F;
                            float windZ = 0.0F;
                            if (applyWind) {
                                float wind = (ceiling - y) * windSpeed;
                                windX = (float)Math.sin(wind) * radius * 0.3F;
                                windZ = (float)Math.cos(wind) * radius * 0.3F;
                            }

                            float rd = (float)Math.sqrt((dx - windX) * (dx - windX) + (dz - windZ) * (dz - windZ)) / radius;
                            if (!(rd > 1.0F)) {
                                float value = (float)(Math.pow(rd, ceilingP) + Math.pow(hf, ceilingP));
                                if (!(value > 1.0F)) {
                                    BlockState state = hf > 0.75F ? TIP_STATE : BODY_STATE;
                                    placeIfReplaceable(level, cx + dx, y, cz + dz, state);
                                }
                            }
                        }
                    }
                }
            }

            anchorToLocalSurface(level, cx, floor, cz, radius, Direction.DOWN, BODY_STATE, 6);
            anchorToLocalSurface(level, cx, ceiling, cz, radius, Direction.UP, BODY_STATE, 6);
            return true;
        } else {
            return false;
        }
    }

    private static void placeIfReplaceable(WorldGenLevel level, int x, int y, int z, BlockState state) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState current = level.getBlockState(pos);
        if (current.isAir() || current.getFluidState().is(Fluids.WATER) || current.canBeReplaced()) {
            level.setBlock(pos, state, 2);
        }
    }

    private static void anchorToLocalSurface(WorldGenLevel level, int cx, int y, int cz, float radius, Direction dir, BlockState state, int maxExtra) {
        int r = Mth.ceil(radius);

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (!(dx * dx + dz * dz > radius * radius)) {
                    MutableBlockPos pos = new BlockPos(cx + dx, y, cz + dz).mutable();

                    for (int i = 0; i < maxExtra; i++) {
                        pos.move(dir);
                        BlockState current = level.getBlockState(pos);
                        if (!current.isAir() && !current.canBeReplaced() && !current.getFluidState().is(Fluids.WATER)) {
                            break;
                        }

                        level.setBlock(pos, state, 2);
                    }
                }
            }
        }
    }

    private static OptionalInt findSurface(WorldGenLevel level, BlockPos origin, int range, Direction dir) {
        MutableBlockPos mutable = origin.mutable();

        for (int i = 0; i < range; i++) {
            mutable.move(dir);
            BlockState state = level.getBlockState(mutable);
            if (!state.isAir() && !state.getFluidState().is(Fluids.WATER) && !state.canBeReplaced()) {
                return OptionalInt.of(mutable.getY() - dir.getStepY());
            }
        }

        return OptionalInt.empty();
    }
}
