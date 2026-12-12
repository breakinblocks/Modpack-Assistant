package com.breakinblocks.modpackassistant.commands.args;

import com.breakinblocks.modpackassistant.grab.GrabFormat;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;


public final class GrabFormatArgument {
    private GrabFormatArgument() {
    }

    public static ArgumentType<String> grabFormat() {
        return StringArgument.word();
    }

    public static SuggestionProvider<CommandSourceStack> suggestions() {
        return MAArguments.suggestions(GrabFormat.values());
    }

    public static GrabFormat get(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return MAArguments.get(context, name, GrabFormat.values());
    }
}
