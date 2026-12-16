package de.fuballer.mcendgame.main.messaging.totem_encounter

import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree

data class TotemEncounterPreparationCommand(
    val dungeonTree: PlayerDungeonTree,
    var enemyCount: Int,
    var isLucky: Boolean = false,
)