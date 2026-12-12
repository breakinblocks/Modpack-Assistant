package com.breakinblocks.modpackassistant.commands;

import com.breakinblocks.modpackassistant.config.MAConfig;
import com.mojang.serialization.MapCodec;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionSet;

import java.util.function.Predicate;

public final class MAPermissions {
    public static final Predicate<CommandSourceStack> GAMEMASTER = Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS);
    public static final Predicate<CommandSourceStack> ITEM_INSPECTION = Commands.hasPermission(ItemInspection.INSTANCE);

    private enum ItemInspection implements PermissionCheck {
        INSTANCE;

        private static final MapCodec<ItemInspection> CODEC = MapCodec.unit(INSTANCE);

        @Override
        public boolean check(PermissionSet permissions) {
            return permissions.hasPermission(new Permission.HasCommandLevel(PermissionLevel.byId(MAConfig.itemInspectionPermission())));
        }

        @Override
        public MapCodec<ItemInspection> codec() {
            return CODEC;
        }
    }

    private MAPermissions() {
    }
}
