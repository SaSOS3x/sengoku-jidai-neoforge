package com.shioh.sengoku.villager;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.SengokuNeoForge;
import java.util.Arrays;
import java.util.List;
import com.shioh.sengoku.init.HatItemReg;
import com.shioh.sengoku.init.SakeItemReg;
import com.shioh.sengoku.init.TamahaganeItemReg;
import com.shioh.sengoku.init.TansuItemReg;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.VillagerTrades.EnchantedItemForEmeralds;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

@EventBusSubscriber(modid = Constants.MOD_ID)
public class VillagerTradeLoader {
    /**
     * No-op: trades are installed through {@link #onVillagerTrades(VillagerTradesEvent)} below
     * (NeoForge replacement for Fabric {@code ServerLifecycleEvents.SERVER_STARTING} + direct
     * mutation of {@code VillagerTrades.TRADES}). Kept for the original call site.
     */
    public static void init() {
    }

    /**
     * NeoForge 21.1 {@link VillagerTradesEvent}: fired on the game bus for every villager
     * profession during reload ({@code TagsUpdatedEvent}), once per level 1..5. The original
     * replaced the vanilla trade lists of FARMER, CLERIC, ARMORER, LEATHERWORKER and BUTCHER
     * (map.clear() + put levels 1..5); here the same lists are cleared and refilled with the
     * exact same {@link ItemListing} instances. Other professions are left untouched.
     */
    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        try {
            VillagerProfession type = event.getType();
            Int2ObjectMap<ItemListing[]> custom;
            if (type == VillagerProfession.FARMER) {
                custom = addFarmerTrades();
            } else if (type == VillagerProfession.CLERIC) {
                custom = addClericTrades();
            } else if (type == VillagerProfession.ARMORER) {
                custom = addArmorerTrades();
            } else if (type == VillagerProfession.LEATHERWORKER) {
                custom = addLeatherworkerTrades();
            } else if (type == VillagerProfession.BUTCHER) {
                custom = addButcherTrades();
            } else {
                return;
            }
            applyTrades(event.getTrades(), custom);
            System.out.println("[Sengoku] Vanilla villager trades registered for " + type);
        } catch (Exception e) {
            System.err.println("[Sengoku] Failed to register villager trades: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Replaces the level lists 1..5 of a profession with the custom listings. */
    private static void applyTrades(Int2ObjectMap<List<ItemListing>> target, Int2ObjectMap<ItemListing[]> custom) {
        for (Int2ObjectMap.Entry<ItemListing[]> entry : custom.int2ObjectEntrySet()) {
            List<ItemListing> list = target.get(entry.getIntKey());
            if (list != null) {
                list.clear();
                list.addAll(Arrays.asList(entry.getValue()));
            }
        }
    }

    private static Int2ObjectMap<ItemListing[]> addFarmerTrades() {
        try {
            Int2ObjectMap<ItemListing[]> map = new Int2ObjectArrayMap<>();
            map.put(
                1,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.WHEAT, 15, 1, 16, 2),
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.POTATO, 15, 1, 16, 2),
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.CARROT, 15, 1, 16, 2),
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.BEETROOT, 15, 1, 16, 2),
                    new VillagerTradeLoader.EmeraldsForItemsTrade(TansuItemReg.RICE_I, 25, 1, 16, 2),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.BREAD), 1, 6, 16, 1, 0.05F),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.BAKED_POTATO), 1, 6, 16, 1, 0.05F)
                }
            );
            map.put(
                2,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.PUMPKIN, 6, 1, 12, 10),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.RABBIT_STEW), 1, 1, 12, 1, 0.05F),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.PUMPKIN_PIE), 1, 4, 12, 5, 0.05F),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.APPLE), 1, 4, 16, 5, 0.05F)
                }
            );
            map.put(
                3,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(HatItemReg.STRAW_HAT, 1, 1, 2, 4),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.COOKIE), 3, 18, 12, 10, 0.05F)
                }
            );
            map.put(
                4,
                new ItemListing[]{
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(SakeItemReg.SAKE_BOTTLE), 1, 1, 12, 15, 0.05F),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.CAKE), 1, 1, 12, 15, 0.05F)
                }
            );
            map.put(
                5,
                new ItemListing[]{
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.GOLDEN_CARROT), 3, 3, 12, 30, 0.05F),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.GLISTERING_MELON_SLICE), 4, 3, 12, 30, 0.05F)
                }
            );
            return map;
        } catch (Exception e) {
            System.err.println("Failed to add farmer trades: " + e.getMessage());
        }
        return new Int2ObjectArrayMap<>();
    }

    private static Int2ObjectMap<ItemListing[]> addClericTrades() {
        try {
            Int2ObjectMap<ItemListing[]> map = new Int2ObjectArrayMap<>();
            map.put(
                1,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.WHEAT, 15, 1, 16, 2),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.REDSTONE), 1, 2, 12, 1, 0.05F)
                }
            );
            map.put(
                2,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.GOLD_INGOT, 3, 1, 12, 10),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.LAPIS_LAZULI), 1, 1, 12, 5, 0.05F)
                }
            );
            map.put(
                3,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.RABBIT_FOOT, 10, 1, 12, 20),
                    new VillagerTradeLoader.EmeraldsForItemsTrade(HatItemReg.TENGAI_HAT, 1, 1, 12, 20),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.WHITE_WOOL), 4, 10, 12, 10, 0.05F)
                }
            );
            map.put(
                4,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade((Item)BuiltInRegistries.ITEM.get(SengokuNeoForge.asId("diorite_lantern")), 1, 1, 12, 30),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.ENDER_PEARL), 5, 1, 12, 15, 0.05F)
                }
            );
            map.put(
                5,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.NETHER_WART, 22, 1, 12, 30),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.BLAZE_POWDER), 1, 2, 12, 15, 0.05F),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.EXPERIENCE_BOTTLE), 3, 1, 12, 30, 0.05F)
                }
            );
            return map;
        } catch (Exception e) {
            System.err.println("Failed to add cleric trades: " + e.getMessage());
        }
        return new Int2ObjectArrayMap<>();
    }

    private static Int2ObjectMap<ItemListing[]> addArmorerTrades() {
        try {
            Int2ObjectMap<ItemListing[]> map = new Int2ObjectArrayMap<>();
            map.put(
                1,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.COAL, 15, 1, 16, 2),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.CHAINMAIL_HELMET), 1, 1, 12, 5, 0.2F),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.CHAINMAIL_CHESTPLATE), 1, 1, 12, 5, 0.2F),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.CHAINMAIL_LEGGINGS), 1, 1, 12, 5, 0.2F),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.CHAINMAIL_BOOTS), 1, 1, 12, 5, 0.2F)
                }
            );
            map.put(
                2,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.IRON_INGOT, 5, 1, 12, 10),
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.COPPER_INGOT, 10, 1, 12, 10),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.IRON_LEGGINGS), 3, 1, 12, 7, 0.2F),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.IRON_BOOTS), 2, 1, 12, 7, 0.2F)
                }
            );
            map.put(
                3,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.LAVA_BUCKET, 1, 1, 12, 20),
                    new VillagerTradeLoader.EmeraldsForItemsTrade(TamahaganeItemReg.TAMAHAGANE, 1, 1, 12, 20),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.IRON_HELMET), 2, 1, 12, 10, 0.2F),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.IRON_CHESTPLATE), 4, 1, 12, 10, 0.2F),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.SHIELD), 5, 1, 12, 10, 0.2F)
                }
            );
            map.put(
                4,
                new ItemListing[]{
                    new EnchantedItemForEmeralds(Items.DIAMOND_HELMET, 17, 3, 15, 0.2F), new EnchantedItemForEmeralds(Items.DIAMOND_LEGGINGS, 16, 3, 15, 0.2F)
                }
            );
            map.put(
                5,
                new ItemListing[]{
                    new EnchantedItemForEmeralds(Items.DIAMOND_CHESTPLATE, 21, 3, 15, 0.2F), new EnchantedItemForEmeralds(Items.DIAMOND_BOOTS, 13, 3, 30, 0.2F)
                }
            );
            return map;
        } catch (Exception e) {
            System.err.println("Failed to add armorer trades: " + e.getMessage());
        }
        return new Int2ObjectArrayMap<>();
    }

    private static Int2ObjectMap<ItemListing[]> addLeatherworkerTrades() {
        try {
            Int2ObjectMap<ItemListing[]> map = new Int2ObjectArrayMap<>();
            map.put(
                1,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.STRING, 14, 1, 16, 3),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.LEATHER_BOOTS), 1, 1, 12, 5, 0.2F),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.LEATHER), 1, 2, 12, 3, 0.05F)
                }
            );
            map.put(
                2,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.FEATHER, 15, 1, 16, 6),
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.RABBIT_HIDE, 14, 1, 16, 3)
                }
            );
            map.put(
                3,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.BONE, 15, 1, 16, 2),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.BUNDLE), 1, 1, 3, 5, 0.2F)
                }
            );
            map.put(
                4,
                new ItemListing[]{
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(
                        new ItemStack((ItemLike)BuiltInRegistries.ITEM.get(SengokuNeoForge.asId("diamond_tanto"))), 1, 1, 12, 30, 0.2F
                    ),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(
                        new ItemStack((ItemLike)BuiltInRegistries.ITEM.get(SengokuNeoForge.asId("tattered_shinobi_cloth"))), 1, 1, 12, 20, 0.2F
                    ),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.TURTLE_SCUTE), 5, 1, 16, 7, 0.05F)
                }
            );
            map.put(5, new ItemListing[]{new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.SHULKER_SHELL), 10, 1, 12, 30, 0.2F)});
            return map;
        } catch (Exception e) {
            System.err.println("Failed to add leatherworker trades: " + e.getMessage());
        }
        return new Int2ObjectArrayMap<>();
    }

    private static Int2ObjectMap<ItemListing[]> addButcherTrades() {
        try {
            Int2ObjectMap<ItemListing[]> map = new Int2ObjectArrayMap<>();
            map.put(
                1,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.ROTTEN_FLESH, 14, 1, 16, 2),
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.SPIDER_EYE, 4, 1, 16, 2),
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.PORKCHOP, 7, 1, 16, 2)
                }
            );
            map.put(
                2,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.COAL, 15, 1, 16, 2),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.COOKED_CHICKEN), 1, 8, 16, 5, 0.05F),
                    new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.COOKED_PORKCHOP), 1, 5, 16, 5, 0.05F)
                }
            );
            map.put(
                3,
                new ItemListing[]{
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.BEEF, 4, 1, 16, 2),
                    new VillagerTradeLoader.EmeraldsForItemsTrade(Items.MUTTON, 7, 1, 16, 2)
                }
            );
            map.put(4, new ItemListing[]{new VillagerTradeLoader.EmeraldsForItemsTrade(Items.DRIED_KELP_BLOCK, 10, 1, 12, 30)});
            map.put(5, new ItemListing[]{new VillagerTradeLoader.EmeraldsForItemsTrade(Items.SWEET_BERRIES, 10, 1, 12, 30)});
            return map;
        } catch (Exception e) {
            System.err.println("Failed to add butcher trades: " + e.getMessage());
        }
        return new Int2ObjectArrayMap<>();
    }

    public static class EmeraldsForItemsTrade implements ItemListing {
        private final Item tradeItem;
        private final int itemQuantity;
        private final int emeraldCount;
        private final int maxUses;
        private final int xpValue;
        private final float priceMultiplier;

        public EmeraldsForItemsTrade(Item tradeItem, int itemQuantity, int emeraldCount, int maxUses, int xpValue) {
            this.tradeItem = tradeItem;
            this.itemQuantity = itemQuantity;
            this.emeraldCount = emeraldCount;
            this.maxUses = maxUses;
            this.xpValue = xpValue;
            this.priceMultiplier = 0.05F;
        }

        public MerchantOffer getOffer(Entity trader, RandomSource rand) {
            return new MerchantOffer(
                new ItemCost(this.tradeItem, this.itemQuantity),
                new ItemStack(Items.EMERALD, this.emeraldCount),
                this.maxUses,
                this.xpValue,
                this.priceMultiplier
            );
        }
    }

    public static class ItemsForEmeraldsTrade implements ItemListing {
        private final ItemStack sellingItem;
        private final int emeraldCount;
        private final int sellingItemCount;
        private final int maxUses;
        private final int xpValue;
        private final float priceMultiplier;

        public ItemsForEmeraldsTrade(ItemStack sellingItem, int emeraldCount, int sellingItemCount, int maxUses, int xpValue, float priceMultiplier) {
            this.sellingItem = sellingItem;
            this.emeraldCount = emeraldCount;
            this.sellingItemCount = sellingItemCount;
            this.maxUses = maxUses;
            this.xpValue = xpValue;
            this.priceMultiplier = priceMultiplier;
        }

        public MerchantOffer getOffer(Entity trader, RandomSource rand) {
            return new MerchantOffer(
                new ItemCost(Items.EMERALD, this.emeraldCount),
                new ItemStack(this.sellingItem.getItem(), this.sellingItemCount),
                this.maxUses,
                this.xpValue,
                this.priceMultiplier
            );
        }
    }
}
