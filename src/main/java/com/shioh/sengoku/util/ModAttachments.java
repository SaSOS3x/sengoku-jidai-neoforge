package com.shioh.sengoku.util;

import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

@EventBusSubscriber(modid = "sengoku")
public class ModAttachments {
   public static final ResourceLocation FALLBACK_SPAWN_ID = ResourceLocation.fromNamespaceAndPath("sengoku", "fallback_spawn");
   public static AttachmentType<GlobalPos> FALLBACK_SPAWN;

   @SubscribeEvent
   public static void onRegister(RegisterEvent event) {
      AttachmentType<GlobalPos> type = AttachmentType.builder(() -> (GlobalPos)null).serialize(GlobalPos.CODEC).copyOnDeath().build();
      FALLBACK_SPAWN = type;
      event.register(Keys.ATTACHMENT_TYPES, helper -> helper.register(FALLBACK_SPAWN_ID, type));
   }
}
