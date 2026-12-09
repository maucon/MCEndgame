package de.fuballer.mcendgame.main.component.item.custom.command

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.exceptions.CommandSyntaxException
import de.fuballer.mcendgame.main.component.item.custom.UniqueItemRegistry
import de.maucon.mauconframework.di.annotation.Injectable
import net.minecraft.commands.arguments.SerializableArgument
import net.minecraft.world.item.Item

@Injectable
class UniqueItemArgumentType : SerializableArgument.ContextFree<Item> {
    override fun type() = TYPE

    override fun parse(reader: StringReader): Item {
        val string = reader.readString()

        return UniqueItemRegistry.ENTRIES[string]
            ?: throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException().create("Invalid unique item name.")
    }

    companion object {
        val INSTANCE = UniqueItemArgumentType()
        val TYPE: SerializableArgument.Type<UniqueItemArgumentType> = SerializableArgument.singletonType(INSTANCE)
    }
}
