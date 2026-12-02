package de.fuballer.mcendgame.main.component.dungeon.tree

import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack

data class DungeonTreeNode(
    val id: String,
    val xPos: Int,
    val yPos: Int,
    val connectedTo: List<String>,
    val big: Boolean,
    val icon: ItemStack,
    val displayName: Component,
    val description: List<Component>,
)