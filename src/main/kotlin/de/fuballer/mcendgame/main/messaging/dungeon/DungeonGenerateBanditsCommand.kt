package de.fuballer.mcendgame.main.messaging.dungeon

import de.fuballer.mcendgame.main.component.dungeon.generation.data.SpawnPosition
import de.fuballer.mcendgame.main.component.dungeon.generation.encounter.EncounterType
import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree
import de.fuballer.mcendgame.main.component.item.custom.aspect.AspectItem
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonAspects
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonTree
import net.minecraft.server.level.ServerLevel

data class DungeonGenerateBanditsCommand(
    val dungeonWorld: ServerLevel,
    val aspects: Map<AspectItem, Int>,
    val dungeonTree: PlayerDungeonTree,
    val possibleSpawnPositions: MutableList<SpawnPosition>,
    val chosenSpawnPositions: MutableList<SpawnPosition> = mutableListOf(),
    val encounterType: EncounterType,
    var pairs: Boolean = false,
) {
    constructor(
        dungeonWorld: ServerLevel,
        possibleSpawnPositions: MutableList<SpawnPosition>,
        encounterType: EncounterType,
    ) : this(dungeonWorld, dungeonWorld.getDungeonAspects(), dungeonWorld.getDungeonTree(), possibleSpawnPositions, mutableListOf(), encounterType)

    fun addBandits(count: Int) {
        val banditSpawnPositions = possibleSpawnPositions.shuffled().take(count)
        chosenSpawnPositions.addAll(banditSpawnPositions)
    }

    fun isEncounter() = encounterType != EncounterType.NONE
}