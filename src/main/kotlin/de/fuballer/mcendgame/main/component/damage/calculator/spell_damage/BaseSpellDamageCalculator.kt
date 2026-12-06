package de.fuballer.mcendgame.main.component.damage.calculator.spell_damage

import de.fuballer.mcendgame.main.component.damage.DamageUtil
import de.fuballer.mcendgame.main.component.damage.calculator.DamageCalculator
import de.fuballer.mcendgame.main.messaging.damage.DamageCalculationCommand
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.LivingEntity

object BaseSpellDamageCalculator : DamageCalculator {
    override fun isActive(source: DamageSource) = true

    override fun calculateDamage(
        originalDamage: Float,
        attacked: LivingEntity,
        source: DamageSource,
        cmd: DamageCalculationCommand
    ): Float {
        val damageMulti = DamageUtil.calculateSpellDamageMultiplier(cmd)
        return (originalDamage * damageMulti).toFloat()
    }
}