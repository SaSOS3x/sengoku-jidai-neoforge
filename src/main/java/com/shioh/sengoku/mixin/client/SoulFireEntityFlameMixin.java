package com.shioh.sengoku.mixin.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@OnlyIn(Dist.CLIENT)
@Mixin(EntityRenderer.class)
public abstract class SoulFireEntityFlameMixin {
    @ModifyArg(
        method = "renderFlame",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/net/minecraft/client/renderer/texture/TextureAtlas;getSprite(Lnet/minecraft/net/minecraft/resources/ResourceLocation;)Lnet/minecraft/net/minecraft/client/renderer/texture/TextureAtlasSprite;"),
        index = 0
    )
    private ResourceLocation sengoku$swapFlameSprite(ResourceLocation id) {
        if (id == null) {
            return id;
        } else {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) {
                return id;
            } else {
                boolean inNether = mc.level.dimension() == Level.NETHER;
                if (!inNether) {
                    return id;
                } else {
                    String path = id.getPath();
                    if ("block/fire_0".equals(path)) {
                        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "block/soul_fire_0");
                    } else {
                        return "block/fire_1".equals(path) ? ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "block/soul_fire_1") : id;
                    }
                }
            }
        }
    }
}
