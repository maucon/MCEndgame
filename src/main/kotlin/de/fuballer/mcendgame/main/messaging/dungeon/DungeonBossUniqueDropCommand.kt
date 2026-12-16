package de.fuballer.mcendgame.main.messaging.dungeon

import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree

data class DungeonBossUniqueDropCommand(
    val dungeonTree: PlayerDungeonTree,
    val increased: MutableList<Double> = mutableListOf(),
    val more: MutableList<Double> = mutableListOf(),
) {
    fun getTotalMultiplier() = (1 + increased.sum()) * more.fold(1.0) { a, b -> a * (1.0 + b) }
}