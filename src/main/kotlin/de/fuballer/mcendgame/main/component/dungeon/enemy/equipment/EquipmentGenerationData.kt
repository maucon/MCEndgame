package de.fuballer.mcendgame.main.component.dungeon.enemy.equipment

import net.minecraft.world.item.equipment.trim.ArmorTrim

data class EquipmentGenerationData(
    val uniqueProbability: Double,
    val luckyAttributes: Boolean,
    val additionalAttributeProbabilities: List<Double>,
    val upgradeBaseMaterialProbability: Double,
    val armorTrim: ArmorTrim?,
)
