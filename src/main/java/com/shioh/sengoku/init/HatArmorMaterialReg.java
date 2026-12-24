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

// NeoForge port: all ten hat/cape materials keep their original minecraft:* ids and are registered
// from a RegisterEvent handler (not a sengoku-namespaced DeferredRegister) in the original order.
// They are populated before ITEM registration, when HatItemReg item suppliers read them.
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class HatArmorMaterialReg {
    public static Holder<ArmorMaterial> STRAW;
    public static Holder<ArmorMaterial> STRAW_BLACK;
    public static Holder<ArmorMaterial> STRAW_WHITE;
    public static Holder<ArmorMaterial> SANDO;
    public static Holder<ArmorMaterial> SANDO_BLACK;
    public static Holder<ArmorMaterial> SANDO_WHITE;
    public static Holder<ArmorMaterial> TENGAI;
    public static Holder<ArmorMaterial> STRAW_CAPE;
    public static Holder<ArmorMaterial> STRAW_CAPE_BLACK;
    public static Holder<ArmorMaterial> STRAW_CAPE_WHITE;

    private HatArmorMaterialReg() {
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
        EnumMap<Type, Integer> defense = new EnumMap<>(Type.class);
        defense.put(Type.HELMET, 1);
        defense.put(Type.CHESTPLATE, 0);
        defense.put(Type.LEGGINGS, 0);
        defense.put(Type.BOOTS, 0);
        defense.put(Type.BODY, 0);
        EnumMap<Type, Integer> capeDefense = new EnumMap<>(Type.class);
        capeDefense.put(Type.HELMET, 0);
        capeDefense.put(Type.CHESTPLATE, 1);
        capeDefense.put(Type.LEGGINGS, 0);
        capeDefense.put(Type.BOOTS, 0);
        capeDefense.put(Type.BODY, 0);

        STRAW = reg(registry, "straw", defense, "straw");
        SANDO = reg(registry, "sando", defense, "sando");
        SANDO_BLACK = reg(registry, "sando_black", defense, "sando_black");
        SANDO_WHITE = reg(registry, "sando_white", defense, "sando_white");
        TENGAI = reg(registry, "tengai", defense, "tengai");
        STRAW_CAPE = reg(registry, "straw_cape", capeDefense, "straw");
        STRAW_BLACK = reg(registry, "straw_black", defense, "straw_black");
        STRAW_WHITE = reg(registry, "straw_white", defense, "straw_white");
        STRAW_CAPE_BLACK = reg(registry, "straw_cape_black", capeDefense, "straw_black");
        STRAW_CAPE_WHITE = reg(registry, "straw_cape_white", capeDefense, "straw_white");
    }

    private static Holder<ArmorMaterial> reg(Registry<ArmorMaterial> registry, String path, EnumMap<Type, Integer> defense, String layerPath) {
        return Registry.registerForHolder(
            registry,
            ResourceLocation.withDefaultNamespace(path),
            new ArmorMaterial(
                defense,
                5,
                SoundEvents.ARMOR_EQUIP_LEATHER,
                () -> Ingredient.of(new ItemLike[]{Items.LEATHER}),
                List.of(new Layer(ResourceLocation.withDefaultNamespace(layerPath))),
                0.0F,
                0.0F
            )
        );
    }
}
