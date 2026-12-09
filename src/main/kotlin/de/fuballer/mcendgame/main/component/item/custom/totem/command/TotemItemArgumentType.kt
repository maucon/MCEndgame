package de.fuballer.mcendgame.main.component.item.custom.totem.command

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.exceptions.CommandSyntaxException
import de.fuballer.mcendgame.main.component.item.custom.totem.TotemItemRegistry
import de.maucon.mauconframework.di.annotation.Injectable
import net.minecraft.commands.arguments.SerializableArgument
import net.minecraft.world.item.Item

@Injectable
class TotemItemArgumentType : SerializableArgument.ContextFree<Item> {
    override fun type() = TYPE

    override fun parse(reader: StringReader): Item {
        val string = reader.readString()

        return TotemItemRegistry.NAME_MAP[string]
            ?: throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException().create("Invalid totem item name.")
    }

    companion object {
        val INSTANCE = TotemItemArgumentType()
        val TYPE: SerializableArgument.Type<TotemItemArgumentType> = SerializableArgument.singletonType(INSTANCE)
    }
}
