package com.shioh.sengoku.registry;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.init.CreativeTabAdds;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

// NeoForge port: spawn eggs are created lazily inside ITEM DeferredRegister suppliers (items cannot
// be constructed at mod-construction time: the registries are frozen) and use NeoForge's
// DeferredSpawnEggItem with an EntityType supplier instead of Fabric's deferred SpawnEggItem.
// ENTITY_TYPE registers before ITEM, so the ModEntities.* fields are populated by the time an egg's
// type supplier / colour handler is consulted. Ids, colours and the creative-tab order are unchanged.
public class ModSpawnEggs {
    public static Item BANDIT_SPAWN_EGG;
    public static Item RONIN_SPAWN_EGG;
    public static Item WARLORD_SPAWN_EGG;
    public static Item SHINOBI_SPAWN_EGG;
    public static Item SHINOBI_LORD_SPAWN_EGG;
    public static Item YUKI_ONNA_SPAWN_EGG;
    public static Item RED_CROWNED_CRANE_SPAWN_EGG;
    public static Item ONIKUMA_SPAWN_EGG;
    public static Item ONI_BRUTE_SPAWN_EGG;
    public static Item GAKI_SPAWN_EGG;
    public static Item KOJIN_SPAWN_EGG;
    public static Item NINGYO_SPAWN_EGG;
    public static Item KAMIIKE_HIME_SPAWN_EGG;
    public static Item AKUGYO_SPAWN_EGG;
    public static Item UMI_INU_SPAWN_EGG;
    public static Item SARUGAMI_SPAWN_EGG;
    public static Item MACAQUE_SPAWN_EGG;
    public static Item CROW_SPAWN_EGG;
    public static Item HITOTSUME_NYUDO_SPAWN_EGG;
    public static Item GASHADOKU_SPAWN_EGG;
    public static Item GORYO_SPAWN_EGG;
    public static Item SHIRYO_SPAWN_EGG;
    public static Item UMI_NYOBO_SPAWN_EGG;
    public static Item MAIKUBI_SPAWN_EGG;
    public static Item OMUKADE_SPAWN_EGG;
    public static Item IKUCHI_SPAWN_EGG;
    public static Item UMI_BOZU_SPAWN_EGG;
    public static Item KOBAYAKAWA_ASHIGARU_SPAWN_EGG;
    public static Item KOBAYAKAWA_SAMURAI_SPAWN_EGG;
    public static Item KOBAYAKAWA_SOHEI_SPAWN_EGG;
    public static Item TAKEDA_ASHIGARU_SPAWN_EGG;
    public static Item TAKEDA_SAMURAI_SPAWN_EGG;
    public static Item TAKEDA_SOHEI_SPAWN_EGG;
    public static Item SATOMI_ASHIGARU_SPAWN_EGG;
    public static Item SATOMI_SAMURAI_SPAWN_EGG;
    public static Item SATOMI_SOHEI_SPAWN_EGG;

    public static void register() {
        // Same registration order as the original static field initialisers.
        egg("bandit_spawn_egg", item -> BANDIT_SPAWN_EGG = item, () -> ModEntities.BANDIT, 6045747, 9109504);
        egg("ronin_spawn_egg", item -> RONIN_SPAWN_EGG = item, () -> ModEntities.RONIN, 6908265, 4286945);
        egg("warlord_spawn_egg", item -> WARLORD_SPAWN_EGG = item, () -> ModEntities.WARLORD, 2895667, 9109504);
        egg("shinobi_spawn_egg", item -> SHINOBI_SPAWN_EGG = item, () -> EntityType.ILLUSIONER, 1710638, 10309341);
        egg("shinobi_lord_spawn_egg", item -> SHINOBI_LORD_SPAWN_EGG = item, () -> ModEntities.SHINOBI_LORD, 1120295, 8141549);
        egg("yuki_onna_spawn_egg", item -> YUKI_ONNA_SPAWN_EGG = item, () -> ModEntities.YUKI_ONNA, 14743551, 8829439);
        egg("red_crowned_crane_spawn_egg", item -> RED_CROWNED_CRANE_SPAWN_EGG = item, () -> ModEntities.RED_CROWNED_CRANE, 16777215, 14695227);
        egg("onikuma_spawn_egg", item -> ONIKUMA_SPAWN_EGG = item, () -> ModEntities.ONIKUMA, 7024155, 13789470);
        egg("oni_brute_spawn_egg", item -> ONI_BRUTE_SPAWN_EGG = item, () -> ModEntities.ONI_BRUTE, 5904922, 10396584);
        egg("gaki_spawn_egg", item -> GAKI_SPAWN_EGG = item, () -> ModEntities.GAKI, 12755821, 8018474);
        egg("kojin_spawn_egg", item -> KOJIN_SPAWN_EGG = item, () -> ModEntities.KOJIN, 4885150, 2047314);
        egg("ningyo_spawn_egg", item -> NINGYO_SPAWN_EGG = item, () -> ModEntities.NINGYO, 4885150, 2047314);
        egg("kamiike_hime_spawn_egg", item -> KAMIIKE_HIME_SPAWN_EGG = item, () -> ModEntities.KAMIIKE_HIME, 5944484, 2907994);
        egg("akugyo_spawn_egg", item -> AKUGYO_SPAWN_EGG = item, () -> ModEntities.AKUGYO, 10190768, 6045291);
        egg("umi_inu_spawn_egg", item -> UMI_INU_SPAWN_EGG = item, () -> ModEntities.UMI_INU, 10190768, 6045291);
        egg("sarugami_spawn_egg", item -> SARUGAMI_SPAWN_EGG = item, () -> ModEntities.SARUGAMI, 10910555, 7029286);
        egg("macaque_spawn_egg", item -> MACAQUE_SPAWN_EGG = item, () -> ModEntities.MACAQUE, 9132587, 13808780);
        egg("crow_spawn_egg", item -> CROW_SPAWN_EGG = item, () -> ModEntities.CROW, 657930, 4473924);
        egg("hitotsume_nyudo_spawn_egg", item -> HITOTSUME_NYUDO_SPAWN_EGG = item, () -> ModEntities.HITOTSUME_NYUDO, 14272419, 3878703);
        egg("gashadokuro_spawn_egg", item -> GASHADOKU_SPAWN_EGG = item, () -> EntityType.GIANT, 2039583, 15131347);
        egg("goryo_spawn_egg", item -> GORYO_SPAWN_EGG = item, () -> ModEntities.GORYO, 3882818, 11075583);
        egg("shiryo_spawn_egg", item -> SHIRYO_SPAWN_EGG = item, () -> ModEntities.SHIRYO, 3156529, 9365479);
        egg("umi_nyobo_spawn_egg", item -> UMI_NYOBO_SPAWN_EGG = item, () -> ModEntities.UMI_NYOBO, 2051679, 8311234);
        egg("maikubi_spawn_egg", item -> MAIKUBI_SPAWN_EGG = item, () -> ModEntities.MAIKUBI, 1710618, 4176639);
        egg("omukade_spawn_egg", item -> OMUKADE_SPAWN_EGG = item, () -> ModEntities.OMUKADE, 5906968, 14206881);
        egg("ikuchi_spawn_egg", item -> IKUCHI_SPAWN_EGG = item, () -> ModEntities.IKUCHI, 5906968, 14206881);
        egg("umi_bozu_spawn_egg", item -> UMI_BOZU_SPAWN_EGG = item, () -> ModEntities.UMI_BOZU, 5906968, 14206881);
        egg("kobayakawa_ashigaru_spawn_egg", item -> KOBAYAKAWA_ASHIGARU_SPAWN_EGG = item, () -> ModEntities.KOBAYAKAWA_ASHIGARU, 7031962, 16766720);
        egg("kobayakawa_samurai_spawn_egg", item -> KOBAYAKAWA_SAMURAI_SPAWN_EGG = item, () -> ModEntities.KOBAYAKAWA_SAMURAI, 7031962, 16766720);
        egg("kobayakawa_sohei_spawn_egg", item -> KOBAYAKAWA_SOHEI_SPAWN_EGG = item, () -> ModEntities.KOBAYAKAWA_SOHEI, 7031962, 16766720);
        egg("takeda_ashigaru_spawn_egg", item -> TAKEDA_ASHIGARU_SPAWN_EGG = item, () -> ModEntities.TAKEDA_ASHIGARU, 14423100, 16777215);
        egg("takeda_samurai_spawn_egg", item -> TAKEDA_SAMURAI_SPAWN_EGG = item, () -> ModEntities.TAKEDA_SAMURAI, 14423100, 16777215);
        egg("takeda_sohei_spawn_egg", item -> TAKEDA_SOHEI_SPAWN_EGG = item, () -> ModEntities.TAKEDA_SOHEI, 14423100, 16777215);
        egg("satomi_ashigaru_spawn_egg", item -> SATOMI_ASHIGARU_SPAWN_EGG = item, () -> ModEntities.SATOMI_ASHIGARU, 2003199, 15792383);
        egg("satomi_samurai_spawn_egg", item -> SATOMI_SAMURAI_SPAWN_EGG = item, () -> ModEntities.SATOMI_SAMURAI, 2003199, 15792383);
        egg("satomi_sohei_spawn_egg", item -> SATOMI_SOHEI_SPAWN_EGG = item, () -> ModEntities.SATOMI_SOHEI, 2003199, 15792383);

        Constants.LOG.info("Registered spawn eggs");
        CreativeTabHelper.register(CreativeModeTabs.SPAWN_EGGS, content -> {
            // Same order as the Fabric original: 26 eggs appended, then the crane in a try/catch.
            CreativeTabAdds.append(content, BANDIT_SPAWN_EGG);
            CreativeTabAdds.append(content, RONIN_SPAWN_EGG);
            CreativeTabAdds.append(content, WARLORD_SPAWN_EGG);
            CreativeTabAdds.append(content, SHINOBI_SPAWN_EGG);
            CreativeTabAdds.append(content, SHINOBI_LORD_SPAWN_EGG);
            CreativeTabAdds.append(content, YUKI_ONNA_SPAWN_EGG);
            CreativeTabAdds.append(content, ONIKUMA_SPAWN_EGG);
            CreativeTabAdds.append(content, ONI_BRUTE_SPAWN_EGG);
            CreativeTabAdds.append(content, GAKI_SPAWN_EGG);
            CreativeTabAdds.append(content, SARUGAMI_SPAWN_EGG);
            CreativeTabAdds.append(content, GORYO_SPAWN_EGG);
            CreativeTabAdds.append(content, SHIRYO_SPAWN_EGG);
            CreativeTabAdds.append(content, UMI_NYOBO_SPAWN_EGG);
            CreativeTabAdds.append(content, MACAQUE_SPAWN_EGG);
            CreativeTabAdds.append(content, CROW_SPAWN_EGG);
            CreativeTabAdds.append(content, HITOTSUME_NYUDO_SPAWN_EGG);
            CreativeTabAdds.append(content, OMUKADE_SPAWN_EGG);
            CreativeTabAdds.append(content, KOBAYAKAWA_ASHIGARU_SPAWN_EGG);
            CreativeTabAdds.append(content, KOBAYAKAWA_SAMURAI_SPAWN_EGG);
            CreativeTabAdds.append(content, KOBAYAKAWA_SOHEI_SPAWN_EGG);
            CreativeTabAdds.append(content, TAKEDA_ASHIGARU_SPAWN_EGG);
            CreativeTabAdds.append(content, TAKEDA_SAMURAI_SPAWN_EGG);
            CreativeTabAdds.append(content, TAKEDA_SOHEI_SPAWN_EGG);
            CreativeTabAdds.append(content, SATOMI_ASHIGARU_SPAWN_EGG);
            CreativeTabAdds.append(content, SATOMI_SAMURAI_SPAWN_EGG);
            CreativeTabAdds.append(content, SATOMI_SOHEI_SPAWN_EGG);
            try {
                CreativeTabAdds.append(content, RED_CROWNED_CRANE_SPAWN_EGG);
            } catch (Throwable ignored) {
                // Matches the original: the crane egg is best-effort here.
            }
        });
    }

    private static void egg(
        String id,
        Consumer<Item> setter,
        Supplier<? extends EntityType<? extends Mob>> type,
        int backgroundColor,
        int highlightColor
    ) {
        SengokuNeoForge.ITEM_REGISTRAR.register(id, () -> {
            Item egg = new DeferredSpawnEggItem(type, backgroundColor, highlightColor, new Properties());
            setter.accept(egg);
            return egg;
        });
    }
}
