package de.fuballer.mcendgame.main.messaging.dungeon

import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree
import net.minecraft.world.entity.LivingEntity

data class DungeonEnemyDropEquipmentCommand(
    val entity: LivingEntity,
    val dungeonTree: PlayerDungeonTree,
    val increased: MutableList<Double> = mutableListOf(),
    val more: MutableList<Double> = mutableListOf(),
    var duplicateNormalProbability: Double = 0.0,
) {
    fun getTotalMultiplier() = (1 + increased.sum()) * more.fold(1.0) { a, b -> a * (1.0 + b) }
}