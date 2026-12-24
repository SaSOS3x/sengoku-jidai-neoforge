package com.shioh.sengoku.registry;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootTable.Builder;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemDamageFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

public class LootTableModifier {
    private static final Map<ResourceKey<LootTable>, LootTableModifier.LootConfig> LOOT_TABLE_CONFIGS = new HashMap<>();

    public static void modifyLootTable(ResourceLocation id, Builder tableBuilder) {
        ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, id);
        LootTableModifier.LootConfig config = LOOT_TABLE_CONFIGS.get(key);
        if (config != null) {
            addLootToTable(config, tableBuilder);
        }
    }

    /**
     * NeoForge entry point ({@code LootTableLoadEvent}): the table has already been built, so the
     * extra pools are appended through NeoForge's {@code LootTable#addPool(LootPool)} patch.
     * Called from {@code com.shioh.sengoku.event.LootTableLoadHandler} for every table loaded on
     * the logical server; only the vanilla built-in tables present in {@link #LOOT_TABLE_CONFIGS}
     * are touched.
     */
    public static void modifyLoadedLootTable(ResourceLocation id, LootTable table) {
        ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, id);
        LootTableModifier.LootConfig config = LOOT_TABLE_CONFIGS.get(key);
        if (config != null && table != null && table != LootTable.EMPTY) {
            addLootPoolsToTable(config, table);
        }
    }

    private static void addLootPoolsToTable(LootTableModifier.LootConfig config, LootTable table) {
        if (config.enchanted()) {
            net.minecraft.world.level.storage.loot.LootPool.Builder enchantedPool = createBasePoolBuilder(config.items(), 1.0F)
                .apply(EnchantRandomlyFunction.randomEnchantment());
            if (config.applyDamage()) {
                applyDamage(enchantedPool);
            }

            net.minecraft.world.level.storage.loot.LootPool.Builder normalPool = createBasePoolBuilder(config.items(), 1.0F);
            table.addPool(enchantedPool.build());
            table.addPool(normalPool.build());
        } else {
            net.minecraft.world.level.storage.loot.LootPool.Builder pool = createBasePoolBuilder(config.items(), 2.0F);
            if (config.applyDamage()) {
                applyDamage(pool);
            }

            table.addPool(pool.build());
        }
    }

    private static void addLootToTable(LootTableModifier.LootConfig config, Builder tableBuilder) {
        if (config.enchanted()) {
            net.minecraft.world.level.storage.loot.LootPool.Builder enchantedPool = createBasePoolBuilder(config.items(), 1.0F)
                .apply(EnchantRandomlyFunction.randomEnchantment());
            if (config.applyDamage()) {
                applyDamage(enchantedPool);
            }

            net.minecraft.world.level.storage.loot.LootPool.Builder normalPool = createBasePoolBuilder(config.items(), 1.0F);
            tableBuilder.withPool(enchantedPool).withPool(normalPool);
        } else {
            net.minecraft.world.level.storage.loot.LootPool.Builder pool = createBasePoolBuilder(config.items(), 2.0F);
            if (config.applyDamage()) {
                applyDamage(pool);
            }

            tableBuilder.withPool(pool);
        }
    }

    private static net.minecraft.world.level.storage.loot.LootPool.Builder createBasePoolBuilder(List<Item> items, float maxRolls) {
        net.minecraft.world.level.storage.loot.LootPool.Builder builder = LootPool.lootPool().setRolls(UniformGenerator.between(0.0F, maxRolls));

        for (Item item : items) {
            builder.add(LootItem.lootTableItem(item).setWeight(2));
        }

        return builder;
    }

    private static void applyDamage(net.minecraft.world.level.storage.loot.LootPool.Builder builder) {
        builder.apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.5F, 0.8F))).setBonusRolls(ConstantValue.exactly(0.5F));
    }

    static {
        LOOT_TABLE_CONFIGS.put(BuiltInLootTables.JUNGLE_TEMPLE, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.STONE), true, false));
        LOOT_TABLE_CONFIGS.put(BuiltInLootTables.IGLOO_CHEST, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.STONE), true, false));
        LOOT_TABLE_CONFIGS.put(
            BuiltInLootTables.SHIPWRECK_SUPPLY, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.STONE), true, false)
        );
        LOOT_TABLE_CONFIGS.put(BuiltInLootTables.SIMPLE_DUNGEON, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.STONE), false, false));
        LOOT_TABLE_CONFIGS.put(
            BuiltInLootTables.ABANDONED_MINESHAFT, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.STONE), false, false)
        );
        LOOT_TABLE_CONFIGS.put(BuiltInLootTables.DESERT_PYRAMID, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.IRON), false, false));
        LOOT_TABLE_CONFIGS.put(
            BuiltInLootTables.PILLAGER_OUTPOST, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.IRON), false, false)
        );
        LOOT_TABLE_CONFIGS.put(BuiltInLootTables.BURIED_TREASURE, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.IRON), true, false));
        LOOT_TABLE_CONFIGS.put(
            BuiltInLootTables.SHIPWRECK_TREASURE, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.IRON), true, false)
        );
        LOOT_TABLE_CONFIGS.put(
            BuiltInLootTables.STRONGHOLD_CORRIDOR, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.IRON), false, false)
        );
        LOOT_TABLE_CONFIGS.put(
            BuiltInLootTables.VILLAGE_WEAPONSMITH, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.STONE), false, false)
        );
        LOOT_TABLE_CONFIGS.put(BuiltInLootTables.RUINED_PORTAL, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.GOLD), true, true));
        LOOT_TABLE_CONFIGS.put(
            BuiltInLootTables.BASTION_TREASURE, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.DIAMOND), true, true)
        );
        LOOT_TABLE_CONFIGS.put(BuiltInLootTables.BASTION_OTHER, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.GOLD), true, true));
        LOOT_TABLE_CONFIGS.put(BuiltInLootTables.BASTION_BRIDGE, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.GOLD), true, true));
        LOOT_TABLE_CONFIGS.put(
            BuiltInLootTables.BASTION_HOGLIN_STABLE, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.GOLD), true, true)
        );
        LOOT_TABLE_CONFIGS.put(
            BuiltInLootTables.END_CITY_TREASURE, new LootTableModifier.LootConfig(WeaponRegistry.getItemsByMaterial(Tiers.DIAMOND), false, true)
        );
    }

    private record LootConfig(List<Item> items, boolean applyDamage, boolean enchanted) {
    }
}
