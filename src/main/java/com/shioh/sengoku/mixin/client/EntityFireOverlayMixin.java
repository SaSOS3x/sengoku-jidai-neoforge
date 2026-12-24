package com.shioh.sengoku.mixin.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@OnlyIn(Dist.CLIENT)
@Mixin(EntityRenderer.class)
public class EntityFireOverlayMixin {
    @ModifyArg(
        method = "renderFlame",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/net/minecraft/client/renderer/texture/TextureAtlas;getSprite(Lnet/minecraft/net/minecraft/resources/ResourceLocation;)Lnet/minecraft/net/minecraft/client/renderer/texture/TextureAtlasSprite;"),
        index = 0
    )
    private ResourceLocation sengoku$swapEntityFireTexture(ResourceLocation texture, Entity entity) {
        if (entity.level() != null && entity.level().dimension() == Level.NETHER) {
            String path = texture.getPath();
            if ("block/fire_0".equals(path)) {
                return ResourceLocation.fromNamespaceAndPath(texture.getNamespace(), "block/soul_fire_0");
            }

            if ("block/fire_1".equals(path)) {
                return ResourceLocation.fromNamespaceAndPath(texture.getNamespace(), "block/soul_fire_1");
            }
        }

        return texture;
    }
}
