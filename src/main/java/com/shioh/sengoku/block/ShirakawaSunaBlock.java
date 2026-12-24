package com.shioh.sengoku.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class ShirakawaSunaBlock extends AbstractShikiRakedBlock {
    public static final MapCodec<ShirakawaSunaBlock> CODEC = simpleCodec(ShirakawaSunaBlock::new);

    public ShirakawaSunaBlock(Properties properties) {
        super(properties);
    }

    public MapCodec<ShirakawaSunaBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockState getBaseState() {
        return Blocks.WHITE_CONCRETE_POWDER.defaultBlockState();
    }
}
