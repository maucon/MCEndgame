package de.fuballer.mcendgame.main.messaging.dungeon

import de.fuballer.mcendgame.main.component.dungeon.enemy.equipment.EquipmentGenerationSettings
import de.fuballer.mcendgame.main.component.dungeon.generation.data.SpawnPosition
import de.fuballer.mcendgame.main.component.dungeon.generation.encounter.EncounterType
import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree
import de.fuballer.mcendgame.main.component.item.custom.aspect.AspectItem
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonAspects
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonLevel
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonTree
import net.minecraft.server.level.ServerLevel

data class DungeonGenerateEnemiesCommand(
    val dungeonWorld: ServerLevel,
    val aspects: Map<AspectItem, Int>,
    val dungeonTree: PlayerDungeonTree = dungeonWorld.getDungeonTree(),
    val spawnPositions: MutableList<SpawnPosition>,
    val encounterType: EncounterType,
    val eliteSpawnPositions: MutableList<SpawnPosition> = mutableListOf(),
    val lootGoblinSpawnPositions: MutableList<SpawnPosition> = mutableListOf(),
    var increasedUniqueEquipmentProbability: MutableList<Double> = mutableListOf(),
    var lootGoblinLuckyAttributes: Boolean = false,
    var additionalAttributeProbabilities: MutableList<Double> = mutableListOf(),
    var upgradeBaseMaterialProbability: Double = 0.0,
    var specialEnemiesDisabled: Boolean = false,
) {
    companion object {
        fun of(
            dungeonWorld: ServerLevel,
            spawnPositions: MutableList<SpawnPosition>,
            encounterType: EncounterType,
        ) = DungeonGenerateEnemiesCommand(
            dungeonWorld,
            dungeonWorld.getDungeonAspects(),
            spawnPositions = spawnPositions,
            encounterType = encounterType,
        )
    }

    fun getUniqueEquipmentProbability() = EquipmentGenerationSettings.getUniqueEquipmentBaseProbability(dungeonWorld.getDungeonLevel()) * (1 + increasedUniqueEquipmentProbability.sum())

    fun isEncounter() = encounterType != EncounterType.NONE
}