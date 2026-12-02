package de.fuballer.mcendgame.main.component.dungeon.tree

import de.fuballer.mcendgame.main.component.item.custom.armor.CustomArmorItems
import net.minecraft.world.item.Items

object DungeonTreeSettings {
    val NODES = listOf(
        DungeonTreeNode("test1", 0, 0, listOf(), false, Items.TROPICAL_FISH.defaultInstance),
        DungeonTreeNode("test2", 30, 0, listOf("test1"), false, Items.GOLDEN_NAUTILUS_ARMOR.defaultInstance),
        DungeonTreeNode("test3", 30, 30, listOf("test1", "test2"), true, CustomArmorItems.ICEBORNE.defaultInstance),
    )

    fun getNodeFromId(id: String) = NODES.firstOrNull { node -> node.id == id }
}