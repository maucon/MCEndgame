package de.fuballer.mcendgame.main.component.dungeon.enhancement_tree

import de.fuballer.mcendgame.main.component.item.custom.armor.CustomArmorItems
import net.minecraft.world.item.Items

object DungeonTreeSettings {
    val NODES = listOf(
        EnhancementTreeNode("test1", 0, 0, listOf(), false, Items.TROPICAL_FISH.defaultInstance),
        EnhancementTreeNode("test2", 30, 0, listOf("test1"), false, Items.GOLDEN_NAUTILUS_ARMOR.defaultInstance),
        EnhancementTreeNode("test3", 30, 30, listOf("test1", "test2"), true, CustomArmorItems.ICEBORNE.defaultInstance),
    )
}