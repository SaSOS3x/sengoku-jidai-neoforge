package com.shioh.sengoku.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class ShikiRakedGravelBlock extends AbstractShikiRakedBlock {
    public static final MapCodec<ShikiRakedGravelBlock> CODEC = simpleCodec(ShikiRakedGravelBlock::new);

    public ShikiRakedGravelBlock(Properties properties) {
        super(properties);
    }

    public MapCodec<ShikiRakedGravelBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockState getBaseState() {
        return Blocks.GRAVEL.defaultBlockState();
    }
}
