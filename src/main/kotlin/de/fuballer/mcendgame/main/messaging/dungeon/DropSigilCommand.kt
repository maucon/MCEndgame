package de.fuballer.mcendgame.main.messaging.dungeon

import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree

data class DropSigilCommand(
    val dungeonTree: PlayerDungeonTree,
    val increased: MutableList<Double> = mutableListOf(),
) {
    fun getMultiplier() = 1 + increased.sum()
}