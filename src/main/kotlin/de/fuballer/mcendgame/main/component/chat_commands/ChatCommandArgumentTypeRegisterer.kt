package de.fuballer.mcendgame.main.component.chat_commands

import de.fuballer.mcendgame.main.component.item.custom.command.UniqueItemArgumentType
import de.fuballer.mcendgame.main.component.item.custom.totem.command.TotemItemArgumentType
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.initializer.Initializer
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries

@Injectable
object ChatCommandArgumentTypeRegisterer {
    @Initializer
    fun register() {
        Registry.register(
            BuiltInRegistries.COMMAND_ARGUMENT_TYPE,
            IdentifierUtil.default("unique_item"),
            UniqueItemArgumentType.TYPE,
        )
        Registry.register(
            BuiltInRegistries.COMMAND_ARGUMENT_TYPE,
            IdentifierUtil.default("totem_item"),
            TotemItemArgumentType.TYPE,
        )
    }
}
