package de.fuballer.mcendgame.main.component.advancement

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.advancements.triggers.SimpleCriterionTrigger
import net.minecraft.core.Holder
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import java.util.Optional

/**
 * A single, generic criterion for all mod-specific advancement events.
 *
 * Every criterion names an [AdvancementEvent] and may additionally narrow the event down with a
 * [detail] (e.g. the boss entity id) and a minimum [value] (e.g. the dungeon level). Omitting the
 * detail makes the criterion match every value, which is how the "kill your first boss" criterion
 * works without listing every boss.
 */
class McEndgameTrigger : SimpleCriterionTrigger<McEndgameTrigger.TriggerInstance>() {
    override fun codec(): Codec<TriggerInstance> = TriggerInstance.CODEC

    fun trigger(player: ServerPlayer, event: AdvancementEvent, detail: String = "", value: Int = 0) {
        trigger(player) { it.matches(event, detail, value) }
    }

    data class TriggerInstance(
        val event: String,
        val detail: String = "",
        val value: Int = 0,
    ) : SimpleCriterionTrigger.SimpleInstance {
        override fun player(): Optional<Holder<LootItemCondition>> = Optional.empty()

        fun matches(event: AdvancementEvent, detail: String, value: Int): Boolean =
            this.event == event.id
                    && (this.detail.isEmpty() || this.detail == detail)
                    && value >= this.value

        companion object {
            val CODEC: Codec<TriggerInstance> = RecordCodecBuilder.create { instance ->
                instance.group(
                    Codec.STRING.fieldOf("event").forGetter(TriggerInstance::event),
                    Codec.STRING.optionalFieldOf("detail", "").forGetter(TriggerInstance::detail),
                    Codec.INT.optionalFieldOf("value", 0).forGetter(TriggerInstance::value),
                ).apply(instance, ::TriggerInstance)
            }
        }
    }
}
