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
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

// NeoForge port: registered under the minecraft namespace (minecraft:shinobi) directly from
// RegisterEvent. The repair ingredient supplier is only evaluated after item registration, so the
// lazily populated ShinobiItemReg.TATTERED_SHINOBI_CLOTH is non-null by then.
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class ShinobiArmorMaterialReg {
    public static Holder<ArmorMaterial> SHINOBI;

    private ShinobiArmorMaterialReg() {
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
        SHINOBI = Registry.registerForHolder(registry, ResourceLocation.withDefaultNamespace("shinobi"), createShinobi());
    }

    private static ArmorMaterial createShinobi() {
        EnumMap<Type, Integer> defense = new EnumMap<>(Type.class);
        defense.put(Type.HELMET, 2);
        defense.put(Type.CHESTPLATE, 5);
        defense.put(Type.LEGGINGS, 4);
        defense.put(Type.BOOTS, 1);
        defense.put(Type.BODY, 5);
        return new ArmorMaterial(
            defense,
            12,
            SoundEvents.ARMOR_EQUIP_CHAIN,
            () -> Ingredient.of(new ItemLike[]{ShinobiItemReg.TATTERED_SHINOBI_CLOTH}),
            List.of(new Layer(ResourceLocation.withDefaultNamespace("shinobi"))),
            0.0F,
            0.0F
        );
    }
}
