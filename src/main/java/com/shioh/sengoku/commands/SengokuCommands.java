package com.shioh.sengoku.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.shioh.sengoku.Constants;
import com.shioh.sengoku.util.BedShapeState;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * NeoForge replacement for {@code sengokuFabric.registerCommands}: Fabric's
 * {@code CommandRegistrationCallback.EVENT} is mapped to the game-bus
 * {@link RegisterCommandsEvent} (fired whenever the server command dispatcher is rebuilt).
 *
 * <p>Registers, in the original order: SpawnPatrolCommand, SengokuDebugCommand,
 * SpawnNightZombiePatrolCommand, SpawnKuchisakeOnnaCommand, SpawnClanPatrolCommand,
 * MistWeatherCommand, SpawnYukiOnnaCommand, ResetYukiOnnaCommand and the {@code /setbedshape}
 * literal tree (dedicated server only, permission level 2).
 */
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class SengokuCommands {
    private SengokuCommands() {
    }

    /** No-op: registration is automatic via {@code @EventBusSubscriber}. Kept as a public entry point. */
    public static void register() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        registerCommands(event.getDispatcher());
    }

    /** Same body as the original {@code sengokuFabric.registerCommands(CommandDispatcher)}. */
    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        SpawnPatrolCommand.register(dispatcher);
        SengokuDebugCommand.register(dispatcher);
        SpawnNightZombiePatrolCommand.register(dispatcher);
        SpawnKuchisakeOnnaCommand.register(dispatcher);
        SpawnClanPatrolCommand.register(dispatcher);
        MistWeatherCommand.register(dispatcher);
        SpawnYukiOnnaCommand.register(dispatcher);
        ResetYukiOnnaCommand.register(dispatcher);
        dispatcher.register(
            Commands.literal("setbedshape")
                .requires(source -> source.hasPermission(2) && source.getServer().isDedicatedServer())
                .executes(context -> {
                    context.getSource().sendFailure(Component.translatable("commands.setbedshape.warn"));
                    return -1;
                })
                .then(Commands.literal("vanilla").executes(context -> {
                    BedShapeState.isPillowedPackActive = false;
                    BedShapeState.isPillowedConnectedPackActive = false;
                    BedShapeState.ServerConfig.writeServerConfig();
                    BedShapeState.needsToBeChecked = false;
                    context.getSource().sendSuccess(() -> Component.translatable("commands.setbedshape.vanilla"), true);
                    return 0;
                }))
                .then(Commands.literal("pillowed")
                    .executes(context -> {
                        context.getSource().sendFailure(Component.translatable("commands.setbedshape.pillowed.warn"));
                        return -1;
                    })
                    .then(Commands.literal("connected").executes(context -> {
                        BedShapeState.isPillowedConnectedPackActive = true;
                        BedShapeState.isPillowedPackActive = false;
                        BedShapeState.ServerConfig.writeServerConfig();
                        BedShapeState.needsToBeChecked = false;
                        context.getSource().sendSuccess(() -> Component.translatable("commands.setbedshape.pillowed.connected"), true);
                        return 2;
                    }))
                    .then(Commands.literal("unconnected").executes(context -> {
                        BedShapeState.isPillowedConnectedPackActive = false;
                        BedShapeState.isPillowedPackActive = true;
                        BedShapeState.ServerConfig.writeServerConfig();
                        BedShapeState.needsToBeChecked = false;
                        context.getSource().sendSuccess(() -> Component.translatable("commands.setbedshape.pillowed.unconnected"), true);
                        return 1;
                    }))
                )
        );
    }
}
