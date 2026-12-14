package de.fuballer.mcendgame.test.main

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents
import net.minecraft.world.entity.LivingEntity
import java.util.concurrent.atomic.AtomicInteger

/**
 * Records whether the hooks that third-party mods rely on still run while MCEndgame is installed.
 *
 * - [dropAllDeathLootTail] is incremented by a test mixin mirroring Pufferfish's Skills' `@Inject(at = TAIL)`
 *   on `LivingEntity#dropAllDeathLoot` (the hook that awards kill skill XP).
 * - [allowDamage]/[afterDamage]/[allowDeath] are Fabric API events fired from inside
 *   `LivingEntity#hurtServer`; Better Revive relies on [allowDeath] and [afterDamage].
 * - [charmActivations] is incremented by a listener mirroring Twilight Forest's Charm of Life,
 *   which only cancels an `ALLOW_DAMAGE` hit when the damage is lethal.
 *
 * Counters only observe [target] and [charmTarget] so tests running in parallel cannot influence each other.
 */
object CompatibilityProbe {
    @JvmField
    @Volatile
    var target: LivingEntity? = null

    @JvmField
    @Volatile
    var vetoTarget: LivingEntity? = null

    @JvmField
    @Volatile
    var charmTarget: LivingEntity? = null

    @JvmField
    val allowDamage = AtomicInteger()

    @JvmField
    val afterDamage = AtomicInteger()

    @JvmField
    val allowDeath = AtomicInteger()

    @JvmField
    val dropAllDeathLootTail = AtomicInteger()

    @JvmField
    val charmActivations = AtomicInteger()

    @Volatile
    private var registered = false

    fun register() {
        if (registered) return
        registered = true

        ServerLivingEntityEvents.ALLOW_DAMAGE.register { entity, _, amount ->
            if (entity === target) allowDamage.incrementAndGet()
            if (entity === charmTarget && entity.health - amount <= 0.0f) {
                // This is what Twilight Forest's Charm of Life does: only trigger when the hit is lethal.
                entity.health = entity.maxHealth
                charmActivations.incrementAndGet()
                false
            } else {
                true
            }
        }
        ServerLivingEntityEvents.AFTER_DAMAGE.register { entity, _, _, _, _ ->
            if (entity === target) afterDamage.incrementAndGet()
        }
        ServerLivingEntityEvents.ALLOW_DEATH.register { entity, _, _ ->
            if (entity === target) allowDeath.incrementAndGet()
            if (entity === vetoTarget) {
                // This is what Better Revive does: cancel the death, enter its downed state and heal.
                entity.health = entity.maxHealth
                false
            } else {
                true
            }
        }
    }

    fun reset(entity: LivingEntity?, vetoDeath: Boolean = false, charm: Boolean = false) {
        target = entity
        vetoTarget = if (vetoDeath) entity else null
        charmTarget = if (charm) entity else null
        allowDamage.set(0)
        afterDamage.set(0)
        allowDeath.set(0)
        dropAllDeathLootTail.set(0)
        charmActivations.set(0)
    }
}
