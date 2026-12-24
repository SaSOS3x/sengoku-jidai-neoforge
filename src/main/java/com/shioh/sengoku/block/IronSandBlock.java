package com.shioh.sengoku.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class IronSandBlock extends FallingBlock {
    public static final MapCodec<IronSandBlock> CODEC = simpleCodec(IronSandBlock::new);

    public IronSandBlock(Properties properties) {
        super(properties);
    }

    public MapCodec<IronSandBlock> codec() {
        return CODEC;
    }

    public int getDustColor(BlockState state, BlockGetter reader, BlockPos pos) {
        return 4210752;
    }

    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockState result = super.playerWillDestroy(level, pos, state, player);
        if (!level.isClientSide && !player.isCreative()) {
            try {
                ItemStack tool = player.getMainHandItem();
                if (tool != null
                    && !tool.isEmpty()
                    && tool.getItem() instanceof ShovelItem
                    && tool.getItem() instanceof TieredItem tiered
                    && (
                        tiered.getTier() == Tiers.STONE
                            || tiered.getTier() == Tiers.IRON
                            || tiered.getTier() == Tiers.DIAMOND
                            || tiered.getTier() == Tiers.NETHERITE
                    )) {
                    popResource(level, pos, new ItemStack(this.asItem()));
                }
            } catch (Exception var9) {
            }
        }

        return result;
    }
}
