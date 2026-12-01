package de.fuballer.mcendgame.main.component.advancement

import de.fuballer.mcendgame.main.util.minecraft.RegistryUtil
import de.maucon.mauconframework.di.annotation.Injectable
import net.minecraft.advancements.triggers.Criterion
import net.minecraft.server.level.ServerPlayer

/**
 * Registry entry for [McEndgameTrigger] plus the helpers used by datagen and gameplay code.
 *
 * This is an `@Injectable` object so the trigger is registered eagerly at startup, before the
 * server loads the advancement datapack that references `mcendgame:event`.
 */
@Injectable
object McEndgameCriteria {
    val EVENT = RegistryUtil.registerCriterionTrigger("event", McEndgameTrigger())

    fun criterion(
        event: AdvancementEvent,
        detail: String = "",
        value: Int = 0,
    ): Criterion<McEndgameTrigger.TriggerInstance> =
        EVENT.createCriterion(McEndgameTrigger.TriggerInstance(event.id, detail, value))

    fun trigger(
        player: ServerPlayer,
        event: AdvancementEvent,
        detail: String = "",
        value: Int = 0,
    ) = EVENT.trigger(player, event, detail, value)
}
