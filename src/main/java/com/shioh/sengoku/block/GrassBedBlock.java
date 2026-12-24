package com.shioh.sengoku.block;

import com.shioh.sengoku.util.BedShapeState;
import com.shioh.sengoku.util.IBedShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.NotNull;

public class GrassBedBlock extends BedBlock implements IBedShape {
    public final String bedWoodType;

    public GrassBedBlock(String bedWoodType) {
        super(DyeColor.WHITE, Properties.ofFullCopy(Blocks.WHITE_BED).mapColor(blockState -> MapColor.PLANT));
        this.bedWoodType = bedWoodType;
        this.registerDefaultState(
            (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(PART, BedPart.FOOT))
                                .setValue(OCCUPIED, false))
                            .setValue(mBedV$NORTH, false))
                        .setValue(mBedV$EAST, false))
                    .setValue(mBedV$SOUTH, false))
                .setValue(mBedV$WEST, false)
        );
    }

    public GrassBedBlock(SoundType sound, String bedWoodType) {
        super(DyeColor.WHITE, Properties.ofFullCopy(Blocks.WHITE_BED).mapColor(blockState -> MapColor.PLANT).sound(sound));
        this.bedWoodType = bedWoodType;
        this.registerDefaultState(
            (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(PART, BedPart.FOOT))
                                .setValue(OCCUPIED, false))
                            .setValue(mBedV$NORTH, false))
                        .setValue(mBedV$EAST, false))
                    .setValue(mBedV$SOUTH, false))
                .setValue(mBedV$WEST, false)
        );
    }

    // NORTH/EAST/SOUTH/WEST are added by BedBlockMixin.createBlockStateDefinition for both BedBlock
    // and GrassBedBlock (shouldApply). Do not add them again here: the active mixin already adds
    // them through super.createBlockStateDefinition, and a second add duplicates the properties
    // ("Block has duplicate property: north"), aborting the whole BLOCK RegisterEvent.
    // (Before T9 this override was a temporary self-contained substitute for the mixin.)

    @NotNull
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return (BlockEntity)(this.bedWoodType.contains("grass") ? new BoundBambooBedBlockEntity(pos, state) : new GrassBedBlockEntity(pos, state));
    }

    public boolean skipRendering(BlockState state, BlockState neighborState, Direction face) {
        boolean isBoundBamboo = state.getBlock() instanceof GrassBedBlock block && block.bedWoodType.contains("grass");
        boolean isNeighbourBoundBamboo = neighborState.getBlock() instanceof GrassBedBlock neighbor && neighbor.bedWoodType.contains("grass");
        boolean isHeightMatch;
        if (neighborState.getBlock() instanceof BedBlock) {
            if ((BedShapeState.isPillowedPackActive || BedShapeState.isPillowedConnectedPackActive) && isBoundBamboo == isNeighbourBoundBamboo) {
                if (state.getValue(PART) == BedPart.FOOT) {
                    isHeightMatch = true;
                } else {
                    isHeightMatch = neighborState.getValue(PART) == BedPart.HEAD && state.getValue(FACING) == neighborState.getValue(FACING);
                }
            } else {
                isHeightMatch = isBoundBamboo == isNeighbourBoundBamboo;
            }
        } else {
            isHeightMatch = false;
        }

        return face.getAxis() != Axis.Y && isHeightMatch;
    }

    @NotNull
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (this.bedWoodType.contains("grass")) {
            if (BedShapeState.needsToBeChecked && FMLEnvironment.dist == Dist.CLIENT) {
                BedShapeState.checkClientResourcepacks();
            }

            Direction direction = getConnectedDirection(state).getOpposite();
            if (!BedShapeState.isPillowedConnectedPackActive) {
                switch (direction) {
                    case NORTH:
                        return BedShapeState.isPillowedPackActive && state.getValue(PART) == BedPart.HEAD ? BB_NORTH_PILLOWED : BB_BASE;
                    case EAST:
                        return BedShapeState.isPillowedPackActive && state.getValue(PART) == BedPart.HEAD ? BB_EAST_PILLOWED : BB_BASE;
                    case SOUTH:
                        return BedShapeState.isPillowedPackActive && state.getValue(PART) == BedPart.HEAD ? BB_SOUTH_PILLOWED : BB_BASE;
                    default:
                        return BedShapeState.isPillowedPackActive && state.getValue(PART) == BedPart.HEAD ? BB_WEST_PILLOWED : BB_BASE;
                }
            } else {
                boolean n = (Boolean)state.getValue(mBedV$NORTH);
                boolean e = (Boolean)state.getValue(mBedV$EAST);
                boolean s = (Boolean)state.getValue(mBedV$SOUTH);
                boolean w = (Boolean)state.getValue(mBedV$WEST);
                if (state.getValue(PART) != BedPart.HEAD) {
                    return BB_BASE;
                }

                switch (direction) {
                    case NORTH:
                        return e && w ? BB_NORTH_PILLOWED_EW : (e ? BB_NORTH_PILLOWED_E : (w ? BB_NORTH_PILLOWED_W : BB_NORTH_PILLOWED));
                    case EAST:
                        return n && s ? BB_EAST_PILLOWED_NS : (n ? BB_EAST_PILLOWED_N : (s ? BB_EAST_PILLOWED_S : BB_EAST_PILLOWED));
                    case SOUTH:
                        return e && w ? BB_SOUTH_PILLOWED_EW : (e ? BB_SOUTH_PILLOWED_E : (w ? BB_SOUTH_PILLOWED_W : BB_SOUTH_PILLOWED));
                    default:
                        return n && s ? BB_WEST_PILLOWED_NS : (n ? BB_WEST_PILLOWED_N : (s ? BB_WEST_PILLOWED_S : BB_WEST_PILLOWED));
                }
            }
        } else {
            return super.getShape(state, level, pos, context);
        }
    }

    @NotNull
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.CONSUME;
        }

        if (state.getValue(PART) != BedPart.HEAD) {
            pos = pos.relative((Direction)state.getValue(FACING));
            state = level.getBlockState(pos);
            if (!state.is(this)) {
                return InteractionResult.CONSUME;
            }
        }

        if (!BedBlock.canSetSpawn(level)) {
            level.removeBlock(pos, false);
            BlockPos otherPos = pos.relative(((Direction)state.getValue(FACING)).getOpposite());
            if (level.getBlockState(otherPos).is(this)) {
                level.removeBlock(otherPos, false);
            }

            level.explode(
                null,
                level.damageSources().badRespawnPointExplosion(pos.getCenter()),
                null,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                5.0F,
                true,
                ExplosionInteraction.BLOCK
            );
            return InteractionResult.SUCCESS;
        } else if ((Boolean)state.getValue(OCCUPIED)) {
            player.displayClientMessage(Component.translatable("block.minecraft.bed.occupied"), true);
            return InteractionResult.SUCCESS;
        } else {
            player.startSleepInBed(pos).ifLeft(problem -> player.displayClientMessage(problem.getMessage(), true));
            return InteractionResult.SUCCESS;
        }
    }
}
