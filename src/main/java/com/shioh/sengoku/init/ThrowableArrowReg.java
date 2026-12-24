package com.shioh.sengoku.init;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.item.ThrowableTippedArrow;
import com.shioh.sengoku.registry.CreativeTabHelper;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

// NeoForge port: the four throwable kunai items are created lazily in DeferredRegister suppliers
// (fields are populated during the ITEM RegisterEvent). These are the items the mod actually uses:
// the original never calls the older KunaiItemReg, which registered the same four ids.
public final class ThrowableArrowReg {
    public static Item KUNAI;
    public static Item POISON_KUNAI;
    public static Item WEAKNESS_KUNAI;
    public static Item SLOWNESS_KUNAI;

    private ThrowableArrowReg() {
    }

    public static void registerItems() {
        SengokuNeoForge.ITEM_REGISTRAR.register("kunai", () -> (KUNAI = new ThrowableTippedArrow(new Properties().stacksTo(16))));
        SengokuNeoForge.ITEM_REGISTRAR.register(
            "poison_kunai",
            () -> (POISON_KUNAI = new ThrowableTippedArrow(
                new Properties()
                    .stacksTo(16)
                    .component(
                        DataComponents.POTION_CONTENTS,
                        new PotionContents(Optional.empty(), Optional.of(5149489), List.of(new MobEffectInstance(MobEffects.POISON, 100, 0)))
                    )
            ))
        );
        SengokuNeoForge.ITEM_REGISTRAR.register(
            "weakness_kunai",
            () -> (WEAKNESS_KUNAI = new ThrowableTippedArrow(
                new Properties()
                    .stacksTo(16)
                    .component(
                        DataComponents.POTION_CONTENTS,
                        new PotionContents(Optional.empty(), Optional.of(4738376), List.of(new MobEffectInstance(MobEffects.WEAKNESS, 220, 0)))
                    )
            ))
        );
        SengokuNeoForge.ITEM_REGISTRAR.register(
            "slowness_kunai",
            () -> (SLOWNESS_KUNAI = new ThrowableTippedArrow(
                new Properties()
                    .stacksTo(16)
                    .component(
                        DataComponents.POTION_CONTENTS,
                        new PotionContents(Optional.empty(), Optional.of(5926017), List.of(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 220, 0)))
                    )
            ))
        );
        CreativeTabHelper.register(CreativeModeTabs.COMBAT, event -> CreativeTabAdds.after(
            event, Items.TIPPED_ARROW, KUNAI, POISON_KUNAI, WEAKNESS_KUNAI, SLOWNESS_KUNAI
        ));
        Constants.LOG.info("Registered throwable kunai");
    }
}
