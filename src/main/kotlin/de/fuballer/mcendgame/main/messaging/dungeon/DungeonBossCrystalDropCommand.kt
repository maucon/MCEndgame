package de.fuballer.mcendgame.main.messaging.dungeon

import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree
import de.fuballer.mcendgame.main.component.item.custom.aspect.AspectItem
import de.fuballer.mcendgame.main.component.item.custom.crystal.CrystalItem
import net.minecraft.world.entity.LivingEntity

data class DungeonBossCrystalDropCommand(
    val dungeonLevel: Int,
    val aspects: Map<AspectItem, Int>,
    val dungeonTree: PlayerDungeonTree,
    val boss: LivingEntity,
    val finalBoss: Boolean,
    val increasedCrystals: MutableList<Double> = mutableListOf(),
    val moreCrystals: MutableList<Double> = mutableListOf(),
    var duplicateProbability: Double = 0.0,
    var shouldDropBaseCrystals: Boolean = true,
    val additionalCrystalItems: MutableList<CrystalItem> = mutableListOf(),
) {
    fun getTotalMultiplier() = (1 + increasedCrystals.sum()) * moreCrystals.fold(1.0) { a, b -> a * (1.0 + b) }
}