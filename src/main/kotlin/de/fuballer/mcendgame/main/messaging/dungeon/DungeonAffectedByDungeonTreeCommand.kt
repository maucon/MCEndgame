package de.fuballer.mcendgame.main.messaging.dungeon

import de.fuballer.mcendgame.main.component.item.custom.aspect.AspectItem

data class DungeonAffectedByDungeonTreeCommand(
    val aspects: Map<AspectItem, Int>,
    var affected: Boolean = true,
)