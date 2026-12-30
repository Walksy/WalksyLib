package main.walksy.lib.core.platform.compat.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;

import java.util.concurrent.CompletableFuture;

public final class CommandSuggestions {
    private CommandSuggestions() {
    }

    public static SuggestionProvider<CommandSourceStack> adapt(final SuggestionProvider<CommandSourceStack> suggestions) {
        return new ClientSuggestion(suggestions).toBrigadier();
    }

    private static final class ClientSuggestion implements SerializableCustomSuggestion {
        private final SuggestionProvider<CommandSourceStack> suggestions;
        private final Type<ClientSuggestion> type;

        private ClientSuggestion(final SuggestionProvider<CommandSourceStack> suggestions) {
            this.suggestions = suggestions;
            this.type = SerializableCustomSuggestion.singletonType(this);
        }

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public CompletableFuture<Suggestions> generate(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) throws CommandSyntaxException {
            return this.suggestions.getSuggestions((CommandContext) context, builder);
        }

        @Override
        public Type<ClientSuggestion> type() {
            return this.type;
        }
    }
}
