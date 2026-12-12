package com.breakinblocks.modpackassistant.commands.args;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.serialization.Codec;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.util.StringRepresentable;

public final class ReportFormatArgument {
    public enum ReportFormat implements StringRepresentable {
        JSON("json"),
        CSV("csv");

        public static final Codec<ReportFormat> CODEC = StringRepresentable.fromEnum(ReportFormat::values);

        private final String name;

        ReportFormat(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    private ReportFormatArgument() {}

    public static ArgumentType<String> reportFormat() {
        return StringArgument.word();
    }

    public static SuggestionProvider<CommandSourceStack> suggestions() {
        return MAArguments.suggestions(ReportFormat.values());
    }

    public static ReportFormat get(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return MAArguments.get(context, name, ReportFormat.values());
    }
}
