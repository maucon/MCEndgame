package de.fuballer.mcendgame.main.messaging.attack

import net.minecraft.world.entity.Entity

class FlameBreathAttackEvent(
    val attacker: Entity,
    val target: Entity?,
    val damageConversion: Double,
    val delay: Int,
    val duration: Int,
    val angle: Double,
    val entityWidthOffsetFactor: Double,
    val entityHeightOffsetFactor: Double,
)