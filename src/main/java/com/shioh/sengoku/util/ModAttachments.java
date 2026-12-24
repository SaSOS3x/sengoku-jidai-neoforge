package com.shioh.sengoku.util;

import com.shioh.sengoku.Constants;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * NeoForge data attachments (replaces Fabric {@code AttachmentRegistry} / {@code AttachmentType}).
 *
 * <p>Original Fabric definition:
 * <pre>
 * AttachmentRegistry.builder().persistent(GlobalPos.CODEC).copyOnDeath()
 *     .buildAndRegister(sengoku:fallback_spawn);
 * </pre>
 * NeoForge equivalent: an {@link AttachmentType} registered in
 * {@link NeoForgeRegistries#ATTACHMENT_TYPES} ({@code neoforge:attachment_types}) with
 * {@code serialize(GlobalPos.CODEC)} and {@code copyOnDeath()}. The registry id
 * {@code sengoku:fallback_spawn} is unchanged. Registration happens on the mod bus through
 * {@link RegisterEvent}, so {@link #FALLBACK_SPAWN} is populated before any world/player loads.
 *
 * <p>Fabric entity API -> NeoForge entity API (for existing call sites, e.g. the respawn mixins):
 * <ul>
 *   <li>{@code entity.getAttachedOrElse(FALLBACK_SPAWN, null)} -> {@code entity.getExistingDataOrNull(ModAttachments.FALLBACK_SPAWN)}</li>
 *   <li>{@code entity.setAttached(FALLBACK_SPAWN, value)} -> {@code entity.setData(ModAttachments.FALLBACK_SPAWN, value)}</li>
 * </ul>
 */
public class ModAttachments {
    /** Registry id kept from Fabric: {@code sengoku:fallback_spawn}. */
    public static final ResourceLocation FALLBACK_SPAWN_ID = ResourceLocation.fromNamespaceAndPath("sengoku", "fallback_spawn");

    /**
     * Last regular bed position used as a fallback when the player's latest respawn block is missing.
     * Persistent ({@link GlobalPos#CODEC}) and copied on death. Assigned during {@link RegisterEvent}.
     */
    public static AttachmentType<GlobalPos> FALLBACK_SPAWN;

    /**
     * Registered through DeferredRegister (mod bus), like LimbDamage's attachments. The earlier
     * RegisterEvent-based registration left the registry without a key for this type in production
     * (NeoForge's validateAttachmentType is dev-only), so player saves logged
     * "Failed to serialize data attachment null. Skipping." and lost the fallback spawn attachment.
     * The supplier keeps FALLBACK_SPAWN assigned for the respawn mixins.
     */
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.MOD_ID);

    static {
        ATTACHMENTS.register("fallback_spawn", () -> {
            AttachmentType<GlobalPos> type = AttachmentType.builder(() -> (GlobalPos) null)
                .serialize(GlobalPos.CODEC)
                .copyOnDeath()
                .build();
            FALLBACK_SPAWN = type;
            return type;
        });
    }

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }
}
