package com.shioh.sengoku.init;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.item.FermentedSakeItem;
import com.shioh.sengoku.item.SakeBottleItem;
import com.shioh.sengoku.registry.CreativeTabHelper;
import java.util.function.Supplier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item.Properties;

// NeoForge port: Item.<init> also calls createIntrusiveHolder on the (frozen) registry, so items must
// be created lazily inside DeferredRegister suppliers, not eagerly. Fields populate at RegisterEvent.
public final class SakeItemReg {
    public static Item FERMENTED_SAKE_BOTTLE;
    public static Item FERMENTED_SAKE_HEALING;
    public static Item FERMENTED_SAKE_REGEN;
    public static Item FERMENTED_SAKE_SWIFTNESS;
    public static Item FERMENTED_SAKE_LEAPING;
    public static Item FERMENTED_SAKE_FIRE_RESIST;
    public static Item FERMENTED_SAKE_INVISIBILITY;
    public static Item FERMENTED_SAKE_SLOW_FALLING;
    public static Item FERMENTED_SAKE_ABSORPTION;
    public static Item FERMENTED_SAKE_WATER_BREATHING;
    public static Item FERMENTED_SAKE_LUCK;
    public static Item SAKE_BOTTLE;
    public static Item SAKE_HEALING;
    public static Item SAKE_REGEN;
    public static Item SAKE_SWIFTNESS;
    public static Item SAKE_LEAPING;
    public static Item SAKE_FIRE_RESIST;
    public static Item SAKE_INVISIBILITY;
    public static Item SAKE_SLOW_FALLING;
    public static Item SAKE_ABSORPTION;
    public static Item SAKE_WATER_BREATHING;
    public static Item SAKE_LUCK;

    private SakeItemReg() {
    }

    private static void reg(String id, Supplier<Item> supplier) {
        SengokuNeoForge.ITEM_REGISTRAR.register(id, supplier);
    }

    public static void registerItems() {
        reg("fermented_sake_bottle", () -> (FERMENTED_SAKE_BOTTLE = new FermentedSakeItem(new Properties())));
        reg("fermented_sake_of_healing", () -> (FERMENTED_SAKE_HEALING = new FermentedSakeItem(new Properties())));
        reg("fermented_sake_of_regen", () -> (FERMENTED_SAKE_REGEN = new FermentedSakeItem(new Properties())));
        reg("fermented_sake_of_swiftness", () -> (FERMENTED_SAKE_SWIFTNESS = new FermentedSakeItem(new Properties())));
        reg("fermented_sake_of_leaping", () -> (FERMENTED_SAKE_LEAPING = new FermentedSakeItem(new Properties())));
        reg("fermented_sake_of_fire_resist", () -> (FERMENTED_SAKE_FIRE_RESIST = new FermentedSakeItem(new Properties())));
        reg("fermented_sake_of_invisibility", () -> (FERMENTED_SAKE_INVISIBILITY = new FermentedSakeItem(new Properties())));
        reg("fermented_sake_of_slow_falling", () -> (FERMENTED_SAKE_SLOW_FALLING = new FermentedSakeItem(new Properties())));
        reg("fermented_sake_of_absorption", () -> (FERMENTED_SAKE_ABSORPTION = new FermentedSakeItem(new Properties())));
        reg("fermented_sake_of_water_breathing", () -> (FERMENTED_SAKE_WATER_BREATHING = new FermentedSakeItem(new Properties())));
        reg("fermented_sake_of_luck", () -> (FERMENTED_SAKE_LUCK = new FermentedSakeItem(new Properties())));
        reg("sake_bottle", () -> (SAKE_BOTTLE = new SakeBottleItem(new Properties())));
        reg("sake_of_healing", () -> (SAKE_HEALING = new SakeBottleItem(new Properties())));
        reg("sake_of_regen", () -> (SAKE_REGEN = new SakeBottleItem(new Properties())));
        reg("sake_of_swiftness", () -> (SAKE_SWIFTNESS = new SakeBottleItem(new Properties())));
        reg("sake_of_leaping", () -> (SAKE_LEAPING = new SakeBottleItem(new Properties())));
        reg("sake_of_fire_resist", () -> (SAKE_FIRE_RESIST = new SakeBottleItem(new Properties())));
        reg("sake_of_invisibility", () -> (SAKE_INVISIBILITY = new SakeBottleItem(new Properties())));
        reg("sake_of_slow_falling", () -> (SAKE_SLOW_FALLING = new SakeBottleItem(new Properties())));
        reg("sake_of_absorption", () -> (SAKE_ABSORPTION = new SakeBottleItem(new Properties())));
        reg("sake_of_water_breathing", () -> (SAKE_WATER_BREATHING = new SakeBottleItem(new Properties())));
        reg("sake_of_luck", () -> (SAKE_LUCK = new SakeBottleItem(new Properties())));

        CreativeTabHelper.register(CreativeModeTabs.FOOD_AND_DRINKS, event -> {
            Item[] fermented = {FERMENTED_SAKE_BOTTLE, FERMENTED_SAKE_HEALING, FERMENTED_SAKE_REGEN, FERMENTED_SAKE_SWIFTNESS,
                FERMENTED_SAKE_LEAPING, FERMENTED_SAKE_FIRE_RESIST, FERMENTED_SAKE_INVISIBILITY, FERMENTED_SAKE_SLOW_FALLING,
                FERMENTED_SAKE_ABSORPTION, FERMENTED_SAKE_WATER_BREATHING, FERMENTED_SAKE_LUCK};
            for (Item item : fermented) {
                // Fabric addBefore(Items.POTION, ...) appends when the anchor stack is absent; on
                // 1.21.1 FOOD_AND_DRINKS has only component-carrying potion stacks, so a plain
                // POTION anchor is missing and NeoForge's insertBefore would throw and crash the
                // creative inventory (original visible order: appended at the end).
                CreativeTabAdds.before(event, Items.POTION, item);
            }
            Item[] sake = {SAKE_BOTTLE, SAKE_HEALING, SAKE_REGEN, SAKE_SWIFTNESS, SAKE_LEAPING, SAKE_FIRE_RESIST,
                SAKE_INVISIBILITY, SAKE_SLOW_FALLING, SAKE_ABSORPTION, SAKE_WATER_BREATHING, SAKE_LUCK};
            Item anchor = FERMENTED_SAKE_BOTTLE;
            for (Item item : sake) {
                CreativeTabAdds.before(event, anchor, item);
                anchor = item;
            }
        });
    }
}
