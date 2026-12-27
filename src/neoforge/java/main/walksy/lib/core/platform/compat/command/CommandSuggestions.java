package main.walksy.lib.core.platform.compat.command;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;

public final class CommandSuggestions {
    private CommandSuggestions() {
    }

    public static SuggestionProvider<CommandSourceStack> adapt(final SuggestionProvider<CommandSourceStack> suggestions) {
        return suggestions;
    }
}
