package com.shioh.sengoku.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class TerrainFillingWithWaterProjection {
    private static final int SUPPORT_MARGIN = 3;
    private static final int MAX_SLOPE_DEPTH = 3;
    private static final int CHUNK_EDGE_FADE = 3;
    private static final boolean CLAMP_TO_CHUNK = true;
    private static final int MAX_WATER_SUPPORT_DEPTH = -1;

    public static void fillTerrainBeforePlacement(
        LevelAccessor level, StructureTemplate template, StructurePlaceSettings settings, BlockPos pos, BoundingBox boundingBox, RandomSource random
    ) {
        int minX = boundingBox.minX();
        int maxX = boundingBox.maxX();
        int minZ = boundingBox.minZ();
        int maxZ = boundingBox.maxZ();
        double centerX = (minX + maxX) / 2.0;
        double centerZ = (minZ + maxZ) / 2.0;
        double halfW = (maxX - minX) / 2.0;
        double halfD = (maxZ - minZ) / 2.0;
        int waterSurfaceY = Integer.MAX_VALUE;

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                int surfaceY = level.getHeight(Types.WORLD_SURFACE_WG, x, z);
                if (surfaceY < waterSurfaceY) {
                    waterSurfaceY = surfaceY;
                }
            }
        }

        int structureBaseY = waterSurfaceY;
        int expand = 3;

        for (int x = minX - expand; x <= maxX + expand; x++) {
            for (int z = minZ - expand; z <= maxZ + expand; z++) {
                double nx = (x - centerX) / (halfW + expand);
                double nz = (z - centerZ) / (halfD + expand);
                double dist = Math.sqrt(nx * nx + nz * nz);
                if (!(dist > 1.0)) {
                    double falloff = 1.0 - dist;
                    double noise = random.nextDouble() * 0.35 - 0.1;
                    double effectiveFalloff = falloff + noise;
                    if (!(effectiveFalloff <= 0.05)) {
                        boolean insideFootprint = x >= minX && x <= maxX && z >= minZ && z <= maxZ;
                        int fillTopY = insideFootprint ? structureBaseY - 1 : structureBaseY - 1 - (int)((1.0 - effectiveFalloff) * 3.0);
                        int solidY = findSolidSurface(level, x, z);
                        int surfaceY = level.getHeight(Types.WORLD_SURFACE_WG, x, z);
                        if (surfaceY < fillTopY) {
                            fillColumn(level, new BlockPos(x, 0, z), surfaceY, fillTopY, random);
                        }

                        if (fillTopY >= solidY) {
                            fillWaterColumnDown(level, new BlockPos(x, 0, z), solidY, fillTopY + 1, random);
                        }
                    }
                }
            }
        }
    }

    private static int findSolidSurface(LevelAccessor level, int x, int z) {
        int startY = level.getHeight(Types.OCEAN_FLOOR_WG, x, z);

        for (int y = startY; y >= level.getMinBuildHeight(); y--) {
            BlockPos checkPos = new BlockPos(x, y, z);
            BlockState state = level.getBlockState(checkPos);
            if (!state.isAir() && !state.liquid() && !state.is(Blocks.CAVE_AIR) && !state.is(Blocks.VOID_AIR)) {
                return y + 1;
            }
        }

        return startY;
    }

    private static void fillWaterColumnDown(LevelAccessor level, BlockPos basePos, int oceanFloorY, int structureBaseY, RandomSource random) {
        int startY = oceanFloorY;

        for (int y = startY; y < structureBaseY - 1; y++) {
            BlockPos fillPos = basePos.atY(y);
            BlockState currentState = level.getBlockState(fillPos);
            if (currentState.liquid() || currentState.isAir() || currentState.is(Blocks.CAVE_AIR) || currentState.is(Blocks.VOID_AIR)) {
                BlockState fillBlock = getWaterFillBlock(level, fillPos, y, structureBaseY, random);
                if (!fillBlock.equals(currentState)) {
                    level.setBlock(fillPos, fillBlock, 2);
                }
            }
        }
    }

    private static void fillColumn(LevelAccessor level, BlockPos basePos, int startY, int targetY, RandomSource random) {
        for (int y = startY; y < targetY; y++) {
            BlockPos fillPos = basePos.atY(y);
            BlockState currentState = level.getBlockState(fillPos);
            if (currentState.isAir() || currentState.is(Blocks.CAVE_AIR) || currentState.is(Blocks.VOID_AIR) || currentState.liquid()) {
                BlockState fillBlock = getFillBlock(level, fillPos, y, targetY, random);
                if (!fillBlock.equals(currentState)) {
                    level.setBlock(fillPos, fillBlock, 2);
                }
            }
        }
    }

    private static BlockState getWaterFillBlock(LevelAccessor level, BlockPos pos, int currentY, int targetY, RandomSource random) {
        int depthFromTarget = targetY - currentY;
        BlockState belowState = level.getBlockState(pos.below());
        if (!belowState.is(Blocks.SAND) && !belowState.is(Blocks.SANDSTONE)) {
            if (belowState.is(Blocks.GRAVEL)) {
                return Blocks.GRAVEL.defaultBlockState();
            } else if (belowState.is(Blocks.CLAY)) {
                return Blocks.CLAY.defaultBlockState();
            } else {
                BlockState northState = level.getBlockState(pos.relative(Direction.NORTH));
                BlockState southState = level.getBlockState(pos.relative(Direction.SOUTH));
                BlockState eastState = level.getBlockState(pos.relative(Direction.EAST));
                BlockState westState = level.getBlockState(pos.relative(Direction.WEST));
                if (isSandyTerrain(northState) || isSandyTerrain(southState) || isSandyTerrain(eastState) || isSandyTerrain(westState)) {
                    return Blocks.SAND.defaultBlockState();
                } else {
                    return depthFromTarget <= 3 ? Blocks.DIRT.defaultBlockState() : Blocks.DIRT.defaultBlockState();
                }
            }
        } else {
            return depthFromTarget <= 2 ? Blocks.SAND.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState();
        }
    }

    private static BlockState getFillBlock(LevelAccessor level, BlockPos pos, int currentY, int targetY, RandomSource random) {
        int depthFromTarget = targetY - currentY;
        BlockState northState = level.getBlockState(pos.relative(Direction.NORTH));
        BlockState southState = level.getBlockState(pos.relative(Direction.SOUTH));
        BlockState eastState = level.getBlockState(pos.relative(Direction.EAST));
        BlockState westState = level.getBlockState(pos.relative(Direction.WEST));
        BlockState belowState = level.getBlockState(pos.below());
        if (depthFromTarget <= 3) {
            if (isSandyTerrain(northState)
                || isSandyTerrain(southState)
                || isSandyTerrain(eastState)
                || isSandyTerrain(westState)
                || isSandyTerrain(belowState)) {
                return random.nextFloat() < 0.8F ? Blocks.SAND.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState();
            } else if (depthFromTarget == 1) {
                return isWaterNearby(level, pos) ? Blocks.DIRT.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState();
            } else {
                return Blocks.DIRT.defaultBlockState();
            }
        } else {
            return Blocks.STONE.defaultBlockState();
        }
    }

    private static boolean isSandyTerrain(BlockState state) {
        return state.is(Blocks.SAND) || state.is(Blocks.RED_SAND) || state.is(Blocks.SANDSTONE) || state.is(Blocks.RED_SANDSTONE);
    }

    private static boolean isWaterNearby(LevelAccessor level, BlockPos pos) {
        return !level.getFluidState(pos).isEmpty()
            || !level.getFluidState(pos.above()).isEmpty()
            || !level.getFluidState(pos.relative(Direction.NORTH)).isEmpty()
            || !level.getFluidState(pos.relative(Direction.SOUTH)).isEmpty()
            || !level.getFluidState(pos.relative(Direction.EAST)).isEmpty()
            || !level.getFluidState(pos.relative(Direction.WEST)).isEmpty();
    }

    public static void fillPotholes(LevelAccessor level, BoundingBox boundingBox, int structureBaseY) {
        int minX = boundingBox.minX();
        int maxX = boundingBox.maxX();
        int minZ = boundingBox.minZ();
        int maxZ = boundingBox.maxZ();

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = structureBaseY - 1; y >= structureBaseY - 5; y--) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || state.is(Blocks.CAVE_AIR) || state.is(Blocks.VOID_AIR)) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
    }
}
