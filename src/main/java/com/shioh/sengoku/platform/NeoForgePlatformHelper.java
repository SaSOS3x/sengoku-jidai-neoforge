package com.shioh.sengoku.platform;

import com.shioh.sengoku.platform.services.IPlatformHelper;
import com.shioh.sengoku.registry.WeaponRegistry;
import java.io.File;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

// NeoForge replacement for FabricPlatformHelper.
public class NeoForgePlatformHelper implements IPlatformHelper {
    private static volatile MinecraftServer currentMinecraftServer = null;
    // Wood weapons that burn as furnace fuel; populated lazily from WeaponRegistry on first fuel query.
    public static final Set<Item> FUEL_WOOD_ITEMS = new HashSet<>();
    private static boolean fuelListenerRegistered = false;
    private static boolean fuelItemsPopulated = false;

    public static void setCurrentMinecraftServer(MinecraftServer server) {
        currentMinecraftServer = server;
    }

    public static void clearCurrentMinecraftServer() {
        currentMinecraftServer = null;
    }

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLEnvironment.production;
    }

    @Override
    public RegistryAccess getCurrentRegistryAccess() {
        MinecraftServer server = currentMinecraftServer;
        return server != null ? server.registryAccess() : RegistryAccess.EMPTY;
    }

    @Override
    public File getWorldDatapacksDirectory() {
        MinecraftServer server = currentMinecraftServer;
        return server != null ? server.getWorldPath(LevelResource.DATAPACK_DIR).toFile() : null;
    }

    @Override
    public boolean registerFurnaceFuels() {
        if (!fuelListenerRegistered) {
            NeoForge.EVENT_BUS.addListener(this::onFurnaceFuelBurnTime);
            fuelListenerRegistered = true;
        }
        return true;
    }

    private void onFurnaceFuelBurnTime(FurnaceFuelBurnTimeEvent event) {
        if (!fuelItemsPopulated) {
            FUEL_WOOD_ITEMS.addAll(WeaponRegistry.getItemsByMaterial(Tiers.WOOD));
            fuelItemsPopulated = true;
        }
        if (FUEL_WOOD_ITEMS.contains(event.getItemStack().getItem())) {
            event.setBurnTime(200);
        }
    }

    static {
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> currentMinecraftServer = event.getServer());
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> currentMinecraftServer = null);
    }
}
