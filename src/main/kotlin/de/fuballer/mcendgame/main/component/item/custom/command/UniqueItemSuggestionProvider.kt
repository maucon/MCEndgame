package de.fuballer.mcendgame.main.component.item.custom.command

import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import de.fuballer.mcendgame.main.component.item.custom.UniqueItemRegistry
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion
import net.minecraft.commands.suggestions.SuggestionContext
import net.minecraft.server.MinecraftServer
import java.util.concurrent.CompletableFuture

class UniqueItemSuggestionProvider : ServerOnlyCustomSuggestion {
    override fun generate(
        server: MinecraftServer,
        context: CommandContext<out SuggestionContext>,
        builder: SuggestionsBuilder,
    ): CompletableFuture<Suggestions> {
        for (name in UniqueItemRegistry.ENTRIES.keys) {
            builder.suggest(name)
        }

        return builder.buildFuture()
    }
}
