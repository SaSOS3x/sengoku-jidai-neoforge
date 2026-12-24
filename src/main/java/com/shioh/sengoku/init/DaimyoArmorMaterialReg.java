package com.shioh.sengoku.init;

import com.shioh.sengoku.Constants;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

// NeoForge port: armours are data-driven registry entries in ARMOR_MATERIAL. The original registers
// this one under the *minecraft* namespace (minecraft:daimyo), which a sengoku-namespaced
// DeferredRegister cannot express, so it is registered directly from a RegisterEvent handler.
// NeoForge fires ARMOR_MATERIAL before ITEM (GameData.getRegistrationOrder), so DAIMYO is populated
// before the DaimyoArmorItem suppliers in KenseiItemReg run.
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class DaimyoArmorMaterialReg {
    public static Holder<ArmorMaterial> DAIMYO;

    private DaimyoArmorMaterialReg() {
    }

    // Kept for API compatibility with the Fabric original; the work happens lazily in onRegister.
    public static void register() {
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.ARMOR_MATERIAL)) {
            return;
        }
        Registry<ArmorMaterial> registry = event.getRegistry(Registries.ARMOR_MATERIAL);
        DAIMYO = Registry.registerForHolder(registry, ResourceLocation.withDefaultNamespace("daimyo"), createDaimyo());
    }

    private static ArmorMaterial createDaimyo() {
        EnumMap<Type, Integer> defense = new EnumMap<>(Type.class);
        defense.put(Type.HELMET, 4);
        defense.put(Type.CHESTPLATE, 8);
        defense.put(Type.LEGGINGS, 6);
        defense.put(Type.BOOTS, 3);
        defense.put(Type.BODY, 11);
        return new ArmorMaterial(
            defense,
            15,
            SoundEvents.ARMOR_EQUIP_DIAMOND,
            () -> Ingredient.of(new ItemLike[]{Items.DIAMOND}),
            List.of(new Layer(ResourceLocation.withDefaultNamespace("daimyo"))),
            3.0F,
            0.0F
        );
    }
}
