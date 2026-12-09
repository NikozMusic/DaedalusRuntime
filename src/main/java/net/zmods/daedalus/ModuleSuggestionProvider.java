package net.zmods.daedalus;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class ModuleSuggestionProvider {
    public static final SuggestionProvider<CommandSourceStack> MODULES = SuggestionProviders.serverOnly(
            (server, ctx, builder) -> SuggestionContext.suggest(
                    Stream.concat(
                            Daedalus.loadedModules.stream().map(module -> module.properties.data().id()),
                            Stream.of("all")),
                    builder
            )
    );
}
