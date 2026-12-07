package de.fuballer.mcendgame.main.component.dungeon.tree.node

import de.fuballer.mcendgame.main.component.dungeon.generation.encounter.EncounterType
import de.fuballer.mcendgame.main.component.dungeon.generation.encounter.messaging.TotemEncounterProbabilityCommand
import de.fuballer.mcendgame.main.messaging.dungeon.*
import de.fuballer.mcendgame.main.messaging.totem_encounter.TotemEncounterPreparationCommand
import de.maucon.mauconframework.command.CommandHandler
import de.maucon.mauconframework.di.annotation.Injectable
import kotlin.random.Random

@Injectable
object DungeonTreeNodeService {
    @CommandHandler(priority = 1) // before SigilService, because SigilService uses .getTotalMultiplier()
    fun onDungeonBossCrystalDrop(cmd: DungeonBossCrystalDropCommand) {
        val incCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.BossCrystals }
        cmd.increasedCrystals.add(incCount * DungeonTreeNodeTemplates.BossCrystals.INCREASED_BOSS_CRYSTALS)

        val duplicateCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.DuplicateBossCrystals }
        cmd.duplicateProbability += duplicateCount * DungeonTreeNodeTemplates.DuplicateBossCrystals.DUPLICATE_BOSS_CRYSTALS_PROBABILITY
    }

    @CommandHandler
    fun onDungeonEnemyDropEquipment(cmd: DungeonEnemyDropEquipmentCommand) {
        val incCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.IncreasedEquipmentDropRate }
        cmd.increased.add(incCount * DungeonTreeNodeTemplates.IncreasedEquipmentDropRate.INCREASED_EQUIPMENT_DROP_RATE)

        val duplicateCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.FortunesEcho }
        cmd.duplicateNormalProbability += duplicateCount * DungeonTreeNodeTemplates.FortunesEcho.DUPLICATE_DROPPED_EQUIPMENT_PROBABILITY
    }

    @CommandHandler
    fun increaseBossUniqueProbability(cmd: DungeonBossUniqueDropCommand) {
        val count = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.RemnantsOfPower }
        cmd.increased.add(count * DungeonTreeNodeTemplates.RemnantsOfPower.INCREASED_BOSS_UNIQUE_PROBABILITY)
    }

    @CommandHandler
    fun increaseUniqueEquipmentProbability(cmd: DungeonGenerateEnemiesCommand) {
        val count = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.FabledGear }
        cmd.increasedUniqueEquipmentProbability.add(count * DungeonTreeNodeTemplates.FabledGear.INCREASED_UNIQUE_EQUIPMENT_PROBABILITY)
    }

    @CommandHandler
    fun addBossCount(cmd: DungeonGenerateCommand) {
        val count = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.GreaterOpposition }
        cmd.bossCount += count
    }

    @CommandHandler
    fun increaseSigilProbability(cmd: DropSigilCommand) {
        val count = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.WorthyChallenger }
        cmd.increased.add(count * DungeonTreeNodeTemplates.WorthyChallenger.INCREASED_BOSS_SIGIL_PROBABILITY)
    }

    @CommandHandler
    fun addTotemEncounterEnemies(cmd: TotemEncounterPreparationCommand) {
        val normalCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.AdditionalTotemEnemy }
        cmd.enemyCount += normalCount

        val eliteCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.TotemGuard }
        cmd.enemyCount += eliteCount

        val lootGoblinCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.TotemThief }
        cmd.enemyCount += lootGoblinCount

        val luckyCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.ExaltedTotem }
        if (Random.nextDouble() > luckyCount * DungeonTreeNodeTemplates.ExaltedTotem.EXALTED_TOTEM_PROBABILITY) return
        cmd.enemyCount += DungeonTreeNodeTemplates.ExaltedTotem.EXALTED_TOTEM_ENEMY_COUNT
        cmd.isLucky = true
    }

    @CommandHandler
    fun setTotemEnemySpecialTypes(cmd: DungeonGenerateEnemiesCommand) {
        if (cmd.encounterType != EncounterType.TOTEM) return

        val eliteCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.TotemGuard }
        repeat(eliteCount) {
            val pos = cmd.spawnPositions.removeFirstOrNull() ?: return@repeat
            cmd.eliteSpawnPositions.add(pos)
        }

        val lootGoblinCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.TotemThief }
        repeat(lootGoblinCount) {
            val pos = cmd.spawnPositions.removeFirstOrNull() ?: return@repeat
            cmd.lootGoblinSpawnPositions.add(pos)
        }
    }

    @CommandHandler
    fun increaseTotemEncounterProbability(cmd: TotemEncounterProbabilityCommand) {
        val count = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.IncreasedTotemProbability }
        cmd.increased.add(count * DungeonTreeNodeTemplates.IncreasedTotemProbability.INCREASED_TOTEM_PROBABILITY)
    }
}