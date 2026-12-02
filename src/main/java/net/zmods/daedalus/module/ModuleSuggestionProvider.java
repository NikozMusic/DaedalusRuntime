package net.zmods.daedalus.module;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.zmods.daedalus.Daedalus;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public class ModuleSuggestionProvider implements SuggestionProvider<CommandSourceStack> {
    @Override
    public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();

        Collection<String> moduleIDs = Daedalus.loadedModules.stream().map(module -> module.properties.data().id()).toList();

        moduleIDs.forEach(builder::suggest);

        return builder.buildFuture();
    }
}
