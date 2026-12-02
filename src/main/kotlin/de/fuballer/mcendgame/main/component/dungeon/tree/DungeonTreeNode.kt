package de.fuballer.mcendgame.main.component.dungeon.tree

import net.minecraft.world.item.ItemStack

data class DungeonTreeNode(
    val id: String,
    val xPos: Int,
    val yPos: Int,
    val unlockedBy: List<String>,
    val big: Boolean,
    val icon: ItemStack,
)