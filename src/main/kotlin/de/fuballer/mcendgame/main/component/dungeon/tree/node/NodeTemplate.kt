package de.fuballer.mcendgame.main.component.dungeon.tree.node

import de.fuballer.mcendgame.main.component.custom_attribute.data.ValueFormats
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack

enum class NodeType {
    START,
    MINOR,
    MAJOR
}

private const val NAME_KEY = "mcendgame.dungeon_tree.name."
private const val DESC_KEY = "mcendgame.dungeon_tree.desc."

internal fun desc(key: String, vararg args: Any): Component = Component.translatable(DESC_KEY + key, *args)
internal fun pct(value: Double): String = ValueFormats.formatDouble(value * 100)
internal fun pctSigned(value: Double): String = ValueFormats.formatDoubleSigned(value * 100)

open class NodeTemplate(
    val key: String,
    val stackProvider: () -> ItemStack = { ItemStack.EMPTY },
    val type: NodeType = NodeType.MINOR,
    private val infoProvider: () -> List<Component> = { listOf() },
    private val descriptionProvider: () -> List<Component>,
) {
    val displayName: Component get() = if (type == NodeType.START) Component.empty() else Component.translatable(NAME_KEY + key)
    val description: List<Component> get() = descriptionProvider()
    val infoText: List<Component> get() = infoProvider()
}