package com.shioh.sengoku.event;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.registry.LootTableModifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.LootTableLoadEvent;

/**
 * NeoForge replacement for Fabric {@code FabricLootTableModifier} ({@code LootTableEvents.MODIFY}).
 *
 * <p>The Fabric hook received a {@code LootTable.Builder} and only ran for built-in tables.
 * NeoForge 21.1 fires {@link LootTableLoadEvent} after a table has been decoded; the event's
 * {@code LootTable} is not frozen yet and exposes NeoForge's {@code addPool(LootPool)} patch, so
 * {@link LootTableModifier} appends the same weapon pools there. The config map only contains
 * vanilla built-in tables ({@code BuiltInLootTables.*}), so mod/datapack tables are untouched.
 * Difference from Fabric: if a datapack overrides one of those vanilla table ids, the weapons are
 * still appended (Fabric's {@code source.isBuiltin()} check is not available on this event).
 */
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class LootTableLoadHandler {
    private LootTableLoadHandler() {
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        try {
            LootTableModifier.modifyLoadedLootTable(event.getName(), event.getTable());
        } catch (Throwable t) {
            Constants.LOG.error("[Sengoku] Failed to modify loot table {}", event.getName(), t);
        }
    }
}
