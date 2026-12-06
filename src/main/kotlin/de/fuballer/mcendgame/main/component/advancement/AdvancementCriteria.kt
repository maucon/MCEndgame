package de.fuballer.mcendgame.main.component.advancement

import de.fuballer.mcendgame.main.util.minecraft.RegistryUtil
import de.maucon.mauconframework.di.annotation.Injectable
import net.minecraft.advancements.triggers.Criterion
import net.minecraft.server.level.ServerPlayer


@Injectable
object AdvancementCriteria {
    private val EVENT = RegistryUtil.registerCriterionTrigger("event", CustomAdvancementTrigger())

    fun criterion(
        event: AdvancementEvent,
        detail: String = "",
        value: Int = 0,
    ): Criterion<CustomAdvancementTrigger.TriggerInstance> =
        EVENT.createCriterion(CustomAdvancementTrigger.TriggerInstance(event.id, detail, value))

    fun trigger(
        player: ServerPlayer,
        event: AdvancementEvent,
        detail: String = "",
        value: Int = 0,
    ) = EVENT.trigger(player, event, detail, value)
}
