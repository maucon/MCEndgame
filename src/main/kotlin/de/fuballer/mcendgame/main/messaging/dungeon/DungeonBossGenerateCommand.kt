package de.fuballer.mcendgame.main.messaging.dungeon

import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree
import kotlin.random.Random

data class DungeonBossGenerateCommand(
    val dungeonTree: PlayerDungeonTree,
    val random: Random,
    var eliteProbability: Double = 0.0,
)