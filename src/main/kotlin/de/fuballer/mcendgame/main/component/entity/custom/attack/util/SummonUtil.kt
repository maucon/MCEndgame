package de.fuballer.mcendgame.main.component.entity.custom.attack.util

import de.fuballer.mcendgame.main.util.extension.EntityExtension.isEnemy
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.isCompanion
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.targeting.TargetingConditions

object SummonUtil {
    fun getSummonTargets(
        level: ServerLevel,
        summoner: LivingEntity,
        mainTarget: LivingEntity?,
        horizontalRange: Double = 30.0,
        verticalRange: Double = 10.0,
    ): List<LivingEntity> {
        val targets = if (mainTarget == null) mutableSetOf() else mutableSetOf(mainTarget)
        targets.addAll(
            level.getNearbyEntities(
                LivingEntity::class.java,
                TargetingConditions.forCombat().selector { entity, _ -> entity.isEnemy(summoner) && !entity.isCompanion() },
                summoner,
                summoner.boundingBox.inflate(horizontalRange, verticalRange, horizontalRange),
            )
        )
        return targets.toList()
    }
}