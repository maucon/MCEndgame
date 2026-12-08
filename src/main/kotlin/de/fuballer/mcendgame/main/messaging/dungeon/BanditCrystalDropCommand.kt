package de.fuballer.mcendgame.main.messaging.dungeon

import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree

data class BanditCrystalDropCommand(
    val dungeonTree: PlayerDungeonTree,
    var duplicateProbability: Double = 0.0,
)