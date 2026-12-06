package de.fuballer.mcendgame.main.component.dungeon.tree.node

import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack

enum class NodeType {
    START,
    SMALL,
    BIG,
}

open class NodeTemplate(
    val stack: ItemStack = ItemStack.EMPTY,
    val displayName: Component = Component.empty(),
    val description: List<Component>,
    val infoText: List<Component> = listOf(),
    val type: NodeType = NodeType.SMALL,
) {
    constructor(
        stack: ItemStack = ItemStack.EMPTY,
        displayName: Component = Component.empty(),
        description: Component,
        infoText: List<Component> = listOf(),
        type: NodeType = NodeType.SMALL,
    ) : this(stack, displayName, listOf(description), infoText, type)
}