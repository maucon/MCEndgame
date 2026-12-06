package de.fuballer.mcendgame.main.component.dungeon.tree.node

import de.fuballer.mcendgame.main.messaging.dungeon.DungeonBossCrystalDropCommand
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonBossUniqueDropCommand
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonEnemyDropEquipmentCommand
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonGenerateEnemiesCommand
import de.maucon.mauconframework.command.CommandHandler
import de.maucon.mauconframework.di.annotation.Injectable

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
    fun onDungeonBossDropUnique(cmd: DungeonBossUniqueDropCommand) {
        val count = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.RemnantsOfPower }
        cmd.increased.add(count * DungeonTreeNodeTemplates.RemnantsOfPower.INCREASED_BOSS_UNIQUE_PROBABILITY)
    }

    @CommandHandler
    fun onDungeonBossDropUnique(cmd: DungeonGenerateEnemiesCommand) {
        val count = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.FabledGear }
        cmd.increasedUniqueEquipmentProbability.add(count * DungeonTreeNodeTemplates.FabledGear.INCREASED_UNIQUE_EQUIPMENT_PROBABILITY)
    }
}