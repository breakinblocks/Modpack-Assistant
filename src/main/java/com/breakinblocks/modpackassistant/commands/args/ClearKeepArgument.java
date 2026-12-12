package com.breakinblocks.modpackassistant.commands.args;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.serialization.Codec;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.util.StringRepresentable;

public final class ClearKeepArgument {
    public enum ClearKeep implements StringRepresentable {
        ORES("ores"),
        ORES_AND_MODDED("ores_and_modded"),
        NOTHING("nothing");

        public static final Codec<ClearKeep> CODEC = StringRepresentable.fromEnum(ClearKeep::values);

        private final String name;

        ClearKeep(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    private ClearKeepArgument() {}

    public static ArgumentType<String> clearKeep() {
        return StringArgument.word();
    }

    public static SuggestionProvider<CommandSourceStack> suggestions() {
        return MAArguments.suggestions(ClearKeep.values());
    }

    public static ClearKeep get(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return MAArguments.get(context, name, ClearKeep.values());
    }
}
