package com.shioh.sengoku.util.client;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.util.BedShapeState;
import java.util.Collection;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.Minecraft;

@OnlyIn(Dist.CLIENT)
public class ClientUtils {
    public static void checkActiveResourcePacks() {
        Collection<String> activePackList = Minecraft.getInstance().getResourcePackRepository().getSelectedIds();
        BedShapeState.isPillowedPackActive = activePackList.contains("sengoku:more-pillowed-bed-variants");
        BedShapeState.isPillowedConnectedPackActive = activePackList.contains("sengoku:more-pillowed-connected-bed-variants");
        BedShapeState.needsToBeChecked = false;
        if (BedShapeState.isPillowedPackActive && BedShapeState.isPillowedConnectedPackActive) {
            com.shioh.sengoku.Constants.LOG.info("Found both regular and connected 'Pillowed' resource packs active. Attempting to disable redundant non-connected pack.");
            boolean success = Minecraft.getInstance().getResourcePackRepository().removePack("sengoku:more-pillowed-bed-variants");
            if (success) {
                com.shioh.sengoku.Constants.LOG.info("Removed \"More 'Pillowed' Bed Variants\" from active resource packs.");
                activePackList.remove("more-pillowed-bed-variants");
            } else {
                com.shioh.sengoku.Constants.LOG.warn("Failed to remove \"More 'Pillowed' Bed Variants\" from active resource packs.");
            }
        }
    }
}
