package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.materialpack.MaterialPackLoader;
import com.shioh.sengoku.registry.WeaponRegistry;
import java.util.List;
import java.util.Map;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.BlockStateModelLoader.LoadedJson;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {
    @Shadow
    @Final
    private Map<ResourceLocation, BlockModel> modelResources;

    @Shadow
    protected abstract void registerModel(ModelResourceLocation var1, UnbakedModel var2);

    @Shadow
    protected abstract UnbakedModel getModel(ResourceLocation var1);

    @Inject(method = "<init>(Lnet/minecraft/client/color/block/BlockColors;Lnet/minecraft/util/profiling/ProfilerFiller;Ljava/util/Map;Ljava/util/Map;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", ordinal = 0))
    private void registerCustomModels(
        BlockColors blockColors,
        ProfilerFiller profilerFiller,
        Map<ResourceLocation, BlockModel> modelResources,
        Map<ResourceLocation, List<LoadedJson>> blockStateResources,
        CallbackInfo ci
    ) {
        try {
            for (WeaponRegistry.MaterialEntry material : WeaponRegistry.VANILLA_MATERIALS) {
                this.basic_weapons$registerMaterialWeaponModels(material.prefix());
            }

            if (com.shioh.sengoku.platform.Services.PLATFORM.isModLoaded("bronze")) {
                this.basic_weapons$registerMaterialWeaponModels(WeaponRegistry.BRONZE_MATERIAL_ENTRY.prefix());
            }

            for (String materialName : MaterialPackLoader.getMaterialNames()) {
                this.basic_weapons$registerMaterialWeaponModels(materialName);
            }
        } catch (Exception e) {
            Constants.LOG.error("sengoku: Error registering held models", e);
        }
    }

    @Unique
    private void basic_weapons$registerMaterialWeaponModels(String materialPrefix) {
        this.basic_weapons$registerHeldModel(materialPrefix + "_naginata");
        this.basic_weapons$registerHeldModel(materialPrefix + "_yari");
        this.basic_weapons$registerHeldModel(materialPrefix + "_odachi");
    }

    @Unique
    private void basic_weapons$registerHeldModel(String baseName) {
        try {
            ResourceLocation baseModelLoc = Constants.ID("item/" + baseName);
            UnbakedModel baseModel = this.getModel(baseModelLoc);
            if (baseModel != null) {
                ResourceLocation modelLoc = Constants.ID("item/" + baseName + "_held");
                ModelResourceLocation modelId = new ModelResourceLocation(Constants.ID(baseName + "_held"), "inventory");
                UnbakedModel heldModel = this.getModel(modelLoc);
                if (heldModel == null) {
                    BlockModel parentModel = this.modelResources.get(Constants.ID("models/item/handheld_big_yari.json"));
                    if (parentModel != null) {
                        heldModel = parentModel;
                    }
                }

                if (heldModel != null) {
                    this.registerModel(modelId, heldModel);
                }
            }
        } catch (Exception e) {
            Constants.LOG.error("sengoku: Failed to register held model for {}", baseName, e);
        }
    }
}
