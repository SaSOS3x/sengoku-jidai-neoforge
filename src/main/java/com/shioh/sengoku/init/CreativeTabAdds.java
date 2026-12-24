package com.shioh.sengoku.init;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

// Adapter over NeoForge's BuildCreativeModeTabContentsEvent that reproduces the effective semantics
// of the Fabric ItemGroupEvents entry calls used by the original mod (FabricItemGroupEntries):
//  * Fabric collects entries in temporary lists and finally re-adds them to the vanilla ItemStack
//    sets, where the first occurrence of a stack wins. Therefore prepend(item) *moves* an existing
//    entry to the front (a series of prepends ends up in reverse order), addAfter(anchor, item)
//    moves an existing item right after the anchor, and accept(item) appends only when the item is
//    not present yet.
//  * NeoForge's BuildCreativeModeTabContentsEvent forbids duplicates (it throws), so prepend/after
//    explicitly remove the old stack before re-inserting; anchors are matched by item because e.g.
//    the COMBAT tab only contains component-carrying tipped arrows, not a plain TIPPED_ARROW stack.
//  * If an addAfter anchor is missing Fabric appends at the end, which after(...) also does (an item
//    that is already present then keeps its old position, as the set re-add keeps the first copy).
public final class CreativeTabAdds {
    private static final CreativeModeTab.TabVisibility VIS = CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS;

    private CreativeTabAdds() {
    }

    // Fabric entries.prepend(item): move the item to the front of the tab.
    public static void prepend(BuildCreativeModeTabContentsEvent event, ItemLike item) {
        ItemStack stack = new ItemStack(item);
        if (event.getParentEntries().contains(stack)) {
            event.remove(stack, VIS);
        }
        event.insertFirst(stack, VIS);
    }

    // Fabric entries.addAfter(anchor, item): move/insert the item right after the last anchor
    // occurrence, or append it when the anchor is not in the tab.
    public static void after(BuildCreativeModeTabContentsEvent event, ItemLike anchor, ItemLike... items) {
        ItemLike currentAnchor = anchor;
        for (ItemLike item : items) {
            ItemStack stack = new ItemStack(item);
            boolean present = event.getParentEntries().contains(stack);
            ItemStack anchorStack = lastStack(event, currentAnchor);
            if (anchorStack == null) {
                if (!present) {
                    event.accept(stack, VIS);
                }
            } else if (present && anchorStack.is(stack.getItem())) {
                // The anchor is the item itself: Fabric inserts a duplicate and the set re-add keeps
                // the existing (first) occurrence, so the visible order does not change.
            } else {
                if (present) {
                    event.remove(stack, VIS);
                }
                event.insertAfter(anchorStack, stack, VIS);
            }
            currentAnchor = item;
        }
    }

    // Fabric entries.addBefore(anchor, item): insert before the anchor, or append at the end when
    // the anchor is absent. Used for the sake/fermented-sake entries whose Fabric anchor
    // (Items.POTION) is not a plain stack in FOOD_AND_DRINKS on 1.21.1 (vanilla contains potion
    // stacks with PotionContents components instead).
    public static void before(BuildCreativeModeTabContentsEvent event, ItemLike anchor, ItemLike... items) {
        ItemLike currentAnchor = anchor;
        for (ItemLike item : items) {
            ItemStack stack = new ItemStack(item);
            boolean present = event.getParentEntries().contains(stack);
            ItemStack anchorStack = firstStack(event, currentAnchor);
            if (anchorStack == null) {
                if (!present) {
                    event.accept(stack, VIS);
                }
            } else if (present && anchorStack.is(stack.getItem())) {
                // The anchor is the item itself: nothing to move.
            } else {
                if (present) {
                    event.remove(stack, VIS);
                }
                event.insertBefore(anchorStack, stack, VIS);
            }
            currentAnchor = item;
        }
    }

    // Fabric entries.accept(item): append at the end if not already present.
    public static void append(BuildCreativeModeTabContentsEvent event, ItemLike item) {
        ItemStack stack = new ItemStack(item);
        if (!event.getParentEntries().contains(stack)) {
            event.accept(stack, VIS);
        }
    }

    private static ItemStack lastStack(BuildCreativeModeTabContentsEvent event, ItemLike anchor) {
        ItemStack found = null;
        for (ItemStack stack : event.getParentEntries()) {
            if (stack.is(anchor.asItem())) {
                found = stack;
            }
        }
        return found;
    }

    private static ItemStack firstStack(BuildCreativeModeTabContentsEvent event, ItemLike anchor) {
        for (ItemStack stack : event.getParentEntries()) {
            if (stack.is(anchor.asItem())) {
                return stack;
            }
        }
        return null;
    }
}
