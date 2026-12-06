package de.fuballer.mcendgame.main.component.damage.reducer

import de.fuballer.mcendgame.main.component.damage.data.DamageReductionResult
import de.fuballer.mcendgame.main.messaging.damage.DamageCalculationCommand
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.LivingEntity

object TrueDamageReducer : DamageReducer {
    override fun apply(damage: Float, attacked: LivingEntity, source: DamageSource, cmd: DamageCalculationCommand) =
        DamageReductionResult(damage, resistedDamage = 0f)
}