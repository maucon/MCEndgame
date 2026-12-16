package de.fuballer.mcendgame.main.component.dungeon.generation.encounter.messaging

import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree

data class ScarredOneEncounterProbabilityCommand(
    val dungeonTree: PlayerDungeonTree,
    var guaranteed : Boolean = false,
    val increased: MutableList<Double> = mutableListOf(),
) {
    fun getMultiplier() = 1 + increased.sum()
}