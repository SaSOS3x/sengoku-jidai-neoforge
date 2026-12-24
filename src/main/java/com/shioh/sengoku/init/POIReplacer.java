package com.shioh.sengoku.init;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.block.FishingNet;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

// Replaces vanilla's fisherman POI (all states of BarrelBlock) with the lower half of the mod's
// fishing net, matching the original Fabric behaviour.
//
// NeoForge 1.21.1 specifics handled here:
//  * PoiTypes.TYPE_BY_STATE is NeoForge's live map (GameData.getBlockStatePointOfInterestTypeMap(),
//    a plain mutable HashMap), so it can be edited directly - no accessor mixin needed.
//  * PoiType is a record and NeoForge wraps its matchingStates set in
//    net.neoforged.neoforge.common.world.poi.PoiStateSet, whose public mutators throw
//    UnsupportedOperationException. The actual state set is its private `backingSet` field, which we
//    clear/fill via reflection (replacing the final record component would be less reliable).
//
// The original called this right after TansuBlockReg.registerBlocks() during mod init. On NeoForge
// the blocks only exist after RegisterEvent, so the replacement runs on FMLCommonSetupEvent (mod bus),
// which fires after all registries are populated. Calling replaceFishermanPOI again later is harmless.
@EventBusSubscriber(modid = Constants.MOD_ID)
public class POIReplacer {
    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        if (TansuBlockReg.FISHING_NET == null) {
            Constants.LOG.warn("POIReplacer: fishing_net is not registered yet; skipping fisherman POI replacement.");
            return;
        }
        replaceFishermanPOI(TansuBlockReg.FISHING_NET);
    }

    public static void replaceFishermanPOI(FishingNet fishingNetBlock) {
        try {
            Holder<PoiType> fishermanHolder = BuiltInRegistries.POINT_OF_INTEREST_TYPE.getHolderOrThrow(PoiTypes.FISHERMAN);
            PoiType fishermanPoi = fishermanHolder.value();
            Map<BlockState, Holder<PoiType>> poiMap = PoiTypes.TYPE_BY_STATE;
            Iterator<Entry<BlockState, Holder<PoiType>>> it = poiMap.entrySet().iterator();
            int removedFromMap = 0;

            while (it.hasNext()) {
                Entry<BlockState, Holder<PoiType>> entry = it.next();
                if (entry.getKey().getBlock() instanceof BarrelBlock && entry.getValue().equals(fishermanHolder)) {
                    it.remove();
                    removedFromMap++;
                }
            }

            int addedToMap = 0;
            for (BlockState state : fishingNetBlock.getStateDefinition().getPossibleStates()) {
                if (!state.getValue(FishingNet.UPPER)) {
                    poiMap.put(state, fishermanHolder);
                    addedToMap++;
                }
            }

            Constants.LOG.info(
                "POIReplacer: removed {} barrel states from TYPE_BY_STATE and added {} fishing net (lower-half only) states.",
                removedFromMap,
                addedToMap
            );

            Set<BlockState> desired = new HashSet<>(fishermanPoi.matchingStates());
            desired.removeIf(state -> state.getBlock() instanceof BarrelBlock);
            for (BlockState state : fishingNetBlock.getStateDefinition().getPossibleStates()) {
                if (!state.getValue(FishingNet.UPPER)) {
                    desired.add(state);
                }
            }

            Field matchingStatesField = PoiType.class.getDeclaredField("matchingStates");
            matchingStatesField.setAccessible(true);
            Object matchingStates = matchingStatesField.get(fishermanPoi);
            Field backingSetField = matchingStates.getClass().getDeclaredField("backingSet");
            backingSetField.setAccessible(true);
            Object backingSet = backingSetField.get(matchingStates);
            if (backingSet instanceof Set<?> rawStates) {
                @SuppressWarnings("unchecked")
                Set<BlockState> states = (Set<BlockState>) rawStates;
                states.clear();
                states.addAll(desired);
                Constants.LOG.info("POIReplacer: updated fisherman PoiType.matchingStates in-place ({} states).", states.size());
            } else {
                Constants.LOG.error("POIReplacer: unexpected matchingStates backing object: {}", matchingStates);
            }
        } catch (Exception ex) {
            Constants.LOG.error("POIReplacer: fatal error while replacing fisherman POI.", ex);
        }
    }
}
