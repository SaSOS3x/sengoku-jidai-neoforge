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

// NeoForge port: registered under the minecraft namespace (minecraft:daimyo_netherite) directly
// from RegisterEvent, like the Fabric original; see DaimyoArmorMaterialReg for the details.
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class DaimyoNetheriteArmorMaterialReg {
    public static Holder<ArmorMaterial> DAIMYO_NETHERITE;

    private DaimyoNetheriteArmorMaterialReg() {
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
        DAIMYO_NETHERITE = Registry.registerForHolder(
            registry, ResourceLocation.withDefaultNamespace("daimyo_netherite"), createDaimyoNetherite()
        );
    }

    private static ArmorMaterial createDaimyoNetherite() {
        EnumMap<Type, Integer> defense = new EnumMap<>(Type.class);
        defense.put(Type.HELMET, 4);
        defense.put(Type.CHESTPLATE, 9);
        defense.put(Type.LEGGINGS, 7);
        defense.put(Type.BOOTS, 4);
        defense.put(Type.BODY, 12);
        return new ArmorMaterial(
            defense,
            15,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            () -> Ingredient.of(new ItemLike[]{Items.NETHERITE_INGOT}),
            List.of(new Layer(ResourceLocation.withDefaultNamespace("daimyo_netherite"))),
            4.0F,
            0.1F
        );
    }
}
