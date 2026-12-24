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

public class TerrainFillingProjection {
    private static final boolean ENABLE_TERRAIN_ADAPTATION = true;

    public static void fillTerrainBeforePlacement(
        LevelAccessor level, StructureTemplate template, StructurePlaceSettings settings, BlockPos pos, BoundingBox boundingBox, RandomSource random
    ) {
        int chunkMinX = pos.getX() >> 4 << 4;
        int chunkMaxX = chunkMinX + 15;
        int chunkMinZ = pos.getZ() >> 4 << 4;
        int chunkMaxZ = chunkMinZ + 15;
        int minX = boundingBox.minX();
        int maxX = boundingBox.maxX();
        int minZ = boundingBox.minZ();
        int maxZ = boundingBox.maxZ();
        int passMinX = Math.max(minX, chunkMinX);
        int passMaxX = Math.min(maxX, chunkMaxX);
        int passMinZ = Math.max(minZ, chunkMinZ);
        int passMaxZ = Math.min(maxZ, chunkMaxZ);
        if (passMinX <= passMaxX && passMinZ <= passMaxZ) {
            int lowestY = Integer.MAX_VALUE;

            for (int x = passMinX; x <= passMaxX; x++) {
                for (int z = passMinZ; z <= passMaxZ; z++) {
                    int surfaceY = level.getHeight(Types.WORLD_SURFACE_WG, x, z);
                    if (surfaceY < lowestY) {
                        lowestY = surfaceY;
                    }
                }
            }

            int structureBaseY = lowestY;

            for (int x = passMinX; x <= passMaxX; x++) {
                for (int z = passMinZ; z <= passMaxZ; z++) {
                    BlockPos columnPos = new BlockPos(x, 0, z);
                    int surfaceY = level.getHeight(Types.WORLD_SURFACE_WG, x, z);
                    if (surfaceY < structureBaseY - 1) {
                        fillColumn(level, columnPos, surfaceY, structureBaseY - 1, random);
                    }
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
                level.setBlock(fillPos, fillBlock, 2);
            }
        }
    }

    private static void fillColumnTop(LevelAccessor level, BlockPos basePos, int startY, int targetY, RandomSource random) {
        BlockPos topPos = basePos.atY(targetY - 1);
        BlockState currentState = level.getBlockState(topPos);
        if (currentState.isAir() || currentState.is(Blocks.CAVE_AIR)) {
            BlockState belowState = level.getBlockState(basePos.atY(startY - 1));
            BlockState fillBlock;
            if (belowState.is(Blocks.GRASS_BLOCK) || belowState.is(Blocks.DIRT) || belowState.is(Blocks.PODZOL) || belowState.is(Blocks.MYCELIUM)) {
                fillBlock = Blocks.GRASS_BLOCK.defaultBlockState();
            } else if (belowState.is(Blocks.SAND) || belowState.is(Blocks.SANDSTONE)) {
                fillBlock = Blocks.SAND.defaultBlockState();
            } else if (belowState.is(Blocks.GRAVEL)) {
                fillBlock = Blocks.GRAVEL.defaultBlockState();
            } else {
                fillBlock = Blocks.DIRT.defaultBlockState();
            }

            level.setBlock(topPos, fillBlock, 2);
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
            } else {
                return depthFromTarget == 1 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState();
            }
        } else {
            return Blocks.STONE.defaultBlockState();
        }
    }

    private static boolean isSandyTerrain(BlockState state) {
        return state.is(Blocks.SAND) || state.is(Blocks.RED_SAND) || state.is(Blocks.SANDSTONE) || state.is(Blocks.RED_SANDSTONE);
    }
}
