package de.fuballer.mcendgame.main.messaging.misc

import net.minecraft.world.entity.LivingEntity

data class HornUseCommand(
    val user: LivingEntity,
    val moreDuration: MutableList<Double> = mutableListOf(),
    val moreCooldown: MutableList<Double> = mutableListOf(),
    var isStronger: Boolean = false,
) {
    fun getDurationFactor() = moreDuration.fold(1.0) { a, b -> a * (b + 1) }
    fun getCooldownFactor() = moreCooldown.fold(1.0) { a, b -> a * (b + 1) }
}