package com.shioh.sengoku.materialpack;

import com.shioh.sengoku.Constants;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.repository.Pack.Metadata;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.Pack.ResourcesSupplier;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.locating.IModFile;

// NeoForge port of the Fabric BuiltinModDatapackLoader (bulk copy skipped it because it used
// FabricLoader/ModContainer). The only change is how the mod's own root paths are discovered:
// FabricLoader.getModContainer("sengoku").getRootPaths() is replaced by the IModFile of our mod
// (ModList.get().getModFileById), whose findResource("datapacks") resolves inside the mod jar or
// the dev-mode resource folder through NeoForge's SecureJar/UnionFileSystem. Everything else
// (pack id format, validation, Pack.readMetaAndCreate, ordering) is kept as in the original.
public class BuiltinModDatapackLoader implements RepositorySource {
    private static final PackSource SOURCE = PackSource.create(Component::copy, false);

    public void loadPacks(Consumer<Pack> packConsumer) {
        IModFileInfo modFileInfo = ModList.get().getModFileById(Constants.MOD_ID);
        if (modFileInfo == null || modFileInfo.getFile() == null) {
            Constants.LOG.warn("Failed to locate the sengoku mod file; built-in datapacks were not loaded");
            return;
        }
        IModFile modFile = modFileInfo.getFile();
        Path datapacksRoot;
        try {
            datapacksRoot = modFile.findResource("datapacks");
        } catch (RuntimeException e) {
            Constants.LOG.warn("Failed to resolve built-in datapacks in the sengoku mod file", e);
            return;
        }
        if (datapacksRoot == null || !Files.isDirectory(datapacksRoot)) {
            return;
        }
        Set<String> seenPackIds = new HashSet<>();
        try (Stream<Path> children = Files.list(datapacksRoot)) {
            children.filter(BuiltinModDatapackLoader::isValidDatapackDirectory).forEach(packPath -> addPack(packPath, seenPackIds, packConsumer));
        } catch (IOException e) {
            Constants.LOG.warn("Failed to scan built-in datapacks at {}", datapacksRoot, e);
        }
    }

    private static boolean isValidDatapackDirectory(Path path) {
        return Files.isDirectory(path) && Files.isRegularFile(path.resolve("pack.mcmeta")) && Files.isDirectory(path.resolve("data"));
    }

    private static void addPack(Path packPath, Set<String> seenPackIds, Consumer<Pack> packConsumer) {
        String folderName = packPath.getFileName().toString();
        String packIdPath = sanitizePath(folderName);
        String packId = "sengoku:builtin_datapacks/" + packIdPath;
        if (seenPackIds.add(packId)) {
            PackLocationInfo location = new PackLocationInfo(packId, Component.literal(folderName), SOURCE, Optional.empty());
            ResourcesSupplier resources = new ResourcesSupplier() {
                public PackResources openPrimary(PackLocationInfo info) {
                    return new PathPackResources(info, packPath);
                }

                public PackResources openFull(PackLocationInfo info, Metadata metadata) {
                    return new PathPackResources(info, packPath);
                }
            };
            PackSelectionConfig selectionConfig = new PackSelectionConfig(false, Position.TOP, false);
            Pack pack = Pack.readMetaAndCreate(location, resources, PackType.SERVER_DATA, selectionConfig);
            if (pack != null) {
                packConsumer.accept(pack);
            }
        }
    }

    private static String sanitizePath(String input) {
        String lower = input.toLowerCase(Locale.ROOT).trim();
        String normalized = lower.replaceAll("[^a-z0-9._/\\-]+", "_");
        return normalized.replaceAll("_+", "_");
    }
}
