package com.shioh.sengoku.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FungusBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FungusBlock.class)
public class FungusBonemealMixin {
    @Inject(method = "performBonemeal", at = @At("HEAD"), cancellable = true)
    private void onPerformBonemeal(ServerLevel world, RandomSource random, BlockPos pos, BlockState state, CallbackInfo ci) {
        try {
            boolean isCrimson = state.is(Blocks.CRIMSON_FUNGUS);
            boolean isWarped = state.is(Blocks.WARPED_FUNGUS);
            if (!isCrimson && !isWarped) {
                return;
            }

            BlockState below = world.getBlockState(pos.below());
            boolean validBase = below.is(BlockTags.NYLIUM)
                || below.is(Blocks.DIRT)
                || below.is(Blocks.COARSE_DIRT)
                || below.is(Blocks.PODZOL)
                || below.is(Blocks.GRASS_BLOCK)
                || below.is(Blocks.ROOTED_DIRT);
            if (!validBase) {
                return;
            }

            ResourceLocation lookup = ResourceLocation.parse(isCrimson ? "minecraft:bloodgood_tree" : "minecraft:willow_tree");
            ConfiguredFeature<?, ?> cfg = (ConfiguredFeature<?, ?>)world.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(lookup);
            if (cfg == null) {
                return;
            }

            world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            cfg.place(world, world.getChunkSource().getGenerator(), random, pos);
            ci.cancel();
        } catch (Throwable var12) {
        }
    }

    @Inject(method = "isValidBonemealTarget", at = @At("HEAD"), cancellable = true)
    private void onIsValidBonemealTarget(LevelReader world, BlockPos pos, BlockState state, CallbackInfoReturnable<Boolean> cir) {
        try {
            if (!state.is(Blocks.CRIMSON_FUNGUS) && !state.is(Blocks.WARPED_FUNGUS)) {
                return;
            }

            BlockState below = world.getBlockState(pos.below());
            boolean validBase = below.is(BlockTags.NYLIUM)
                || below.is(Blocks.DIRT)
                || below.is(Blocks.COARSE_DIRT)
                || below.is(Blocks.PODZOL)
                || below.is(Blocks.GRASS_BLOCK)
                || below.is(Blocks.ROOTED_DIRT);
            if (validBase) {
                cir.setReturnValue(true);
            }
        } catch (Throwable var7) {
        }
    }
}
