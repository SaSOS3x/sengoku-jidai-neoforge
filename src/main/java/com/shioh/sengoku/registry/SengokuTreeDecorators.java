package com.shioh.sengoku.registry;

import com.shioh.sengoku.SengokuNeoForge;
import com.shioh.sengoku.registry.helper.Reggie;
import com.shioh.sengoku.worldgen.treedecorators.MangroveLeaveVineDecorator;
import com.shioh.sengoku.worldgen.treedecorators.SakuraLeaveVineDecorator;
import com.shioh.sengoku.worldgen.treedecorators.WeepingLeaveVineDecorator;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

public class SengokuTreeDecorators {
    public static TreeDecoratorType<WeepingLeaveVineDecorator> SENGOKU_LEAVE_VINE;
    public static TreeDecoratorType<MangroveLeaveVineDecorator> SENGOKU_MANGROVE_LEAVE_VINE;
    public static TreeDecoratorType<SakuraLeaveVineDecorator> SENGOKU_SAKURA_LEAVE_VINE;

    @SuppressWarnings("rawtypes")
    private static final Reggie TREE_DECORATOR_REGISTRAR = SengokuNeoForge.REGISTRARS.get(Registries.TREE_DECORATOR_TYPE);

    @SuppressWarnings("unchecked")
    public static void register() {
        TREE_DECORATOR_REGISTRAR.register("leave_vine",
            () -> SENGOKU_LEAVE_VINE = new TreeDecoratorType<>(WeepingLeaveVineDecorator.CODEC));
        TREE_DECORATOR_REGISTRAR.register("mangrove_leave_vine",
            () -> SENGOKU_MANGROVE_LEAVE_VINE = new TreeDecoratorType<>(MangroveLeaveVineDecorator.CODEC));
        TREE_DECORATOR_REGISTRAR.register("sakura_leave_vine",
            () -> SENGOKU_SAKURA_LEAVE_VINE = new TreeDecoratorType<>(SakuraLeaveVineDecorator.CODEC));
    }
}
