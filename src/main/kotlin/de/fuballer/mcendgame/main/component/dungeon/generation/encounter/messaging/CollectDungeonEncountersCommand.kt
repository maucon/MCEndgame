package de.fuballer.mcendgame.main.component.dungeon.generation.encounter.messaging

import de.fuballer.mcendgame.main.component.dungeon.generation.encounter.EncounterType
import de.fuballer.mcendgame.main.component.dungeon.seed.PlayerDungeonSeed
import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree
import de.fuballer.mcendgame.main.component.item.custom.aspect.AspectItem
import kotlin.random.Random

data class CollectDungeonEncountersCommand(
    val random: Random,
    val dungeonLevel: Int,
    val playerSeed: PlayerDungeonSeed,
    val aspects: Map<AspectItem, Int>,
    val dungeonTree: PlayerDungeonTree,
    val encounters: MutableMap<EncounterType, Int> = mutableMapOf(),
) {
    fun add(type: EncounterType, count: Int = 1) {
        encounters[type] = (encounters[type] ?: 0) + count
    }
}