package de.fuballer.mcendgame.main.component.custom_attribute.data

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import io.netty.buffer.ByteBuf
import net.fabricmc.fabric.api.`object`.builder.v1.entity.FabricEntityDataRegistry
import net.minecraft.core.UUIDUtil
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.world.entity.EquipmentSlotGroup
import java.util.*
import kotlin.random.Random

data class RollableCustomAttribute(
    val type: AttributeType,
    val tier: Int,
    val bounds: List<AttributeBounds<*>>,
) {
    constructor(
        type: AttributeType,
        tier: Int,
        vararg bounds: AttributeBounds<*>
    ) : this(type, tier, bounds.toList())

    fun roll(percentRolls: List<Double>, slot: EquipmentSlotGroup): CustomAttribute {
        require(bounds.size == percentRolls.size) { "number of percentRolls must be equal to the number of bounds" }
        val attributeRolls = bounds.zip(percentRolls)
            .map { (attributeBounds, percentRoll) -> attributeBounds.roll(percentRoll) }

        return CustomAttribute(type, tier, attributeRolls, slot)
    }

    fun roll(slot: EquipmentSlotGroup = EquipmentSlotGroup.ANY): CustomAttribute {
        val percentageRolls = mutableListOf<Double>()
        repeat(bounds.size) {
            percentageRolls.add(Random.nextDouble())
        }
        return roll(percentageRolls, slot)
    }
}

data class CustomAttribute(
    val type: AttributeType,
    val tier: Int = 0,
    val rolls: List<AttributeRoll<*>> = listOf(),
    val slot: EquipmentSlotGroup = EquipmentSlotGroup.ANY,
    val id: UUID = UUID.randomUUID(),
) {
    constructor(
        type: AttributeType,
        tier: Int = 0,
        roll: AttributeRoll<*>,
        slot: EquipmentSlotGroup = EquipmentSlotGroup.ANY,
        id: UUID = UUID.randomUUID(),
    ) : this(type, tier, listOf(roll), slot, id)

    companion object {
        val CODEC: Codec<CustomAttribute> =
            RecordCodecBuilder.create { instance ->
                instance.group(
                    AttributeType.CODEC.fieldOf("type").forGetter(CustomAttribute::type),
                    Codec.INT.fieldOf("tier").forGetter(CustomAttribute::tier),
                    AttributeRoll.CODEC.listOf().fieldOf("rolls").forGetter(CustomAttribute::rolls),
                    EquipmentSlotGroup.CODEC.fieldOf("slot").forGetter(CustomAttribute::slot),
                    UUIDUtil.AUTHLIB_CODEC.optionalFieldOf("id").forGetter { Optional.of(it.id) },
                ).apply(instance) { type, tier, rolls, slot, idOpt ->
                    CustomAttribute(type, tier, rolls, slot, idOpt.orElseGet { UUID.randomUUID() })
                }
            }

        val PACKET_CODEC: StreamCodec<ByteBuf, CustomAttribute> = ByteBufCodecs.fromCodecTrusted(CODEC)
        val LIST_PACKET_CODEC: StreamCodec<ByteBuf, List<CustomAttribute>> = PACKET_CODEC.apply(ByteBufCodecs.list())

        val LIST_TRACKED_DATA_HANDLER: EntityDataSerializer<List<CustomAttribute>> = EntityDataSerializer.forValueType(LIST_PACKET_CODEC)
            .also { FabricEntityDataRegistry.register(IdentifierUtil.default("custom_attribute_list_data_tracker"), it) }
    }

    fun getNonZeroRangeCount() = rolls.count { it.hasNonZeroRange() }

    fun hasNonZeroRange() = getNonZeroRangeCount() > 0

    fun enhanceableRollCount() = rolls.count(AttributeRoll<*>::canBeEnhanced)

    fun canBeEnhanced() = enhanceableRollCount() > 0

    fun getRerolled() = CustomAttribute(type, tier, rolls.map { it.getRerolled() }, slot, id)

    fun getWithNewId() = copy(id = UUID.randomUUID())

    fun getAffinityBasedRollPercentage(): Double {
        if (rolls.isEmpty()) return AttributeRoll.DEFAULT_AFFINITY_BASED_ROLL_PERCENTAGE
        return rolls.withIndex().map { it.value.getAffinityBasedRollPercentage(type.affinities, rolls, it.index) }.average()
    }

    fun getSingleRollEnhanced(
        value: Double,
        enhancementType: AttributeRoll.EnhancementType,
    ): CustomAttribute {
        val chosenRollIndex = rolls.withIndex().filter { it.value.canBeEnhanced() }.random().index
        val beneficial = type.affinities[chosenRollIndex].getAffinity(type.affinities, rolls, chosenRollIndex)

        val newRolls = rolls.toMutableList()
        newRolls[chosenRollIndex] = rolls[chosenRollIndex].getEnhanced(value, enhancementType, beneficial)

        return CustomAttribute(type, tier, newRolls, slot, id)
    }

    fun getNonZeroRangePercentRollCount() = rolls.count { it.hasNonZeroRange() && it.hasPercentRoll() }

    fun getPercentRolls() = rolls.mapNotNull { it.getPercentRollOrNull() }

    fun getWithRollPercentages(
        percentages: List<Double>,
    ): CustomAttribute {
        var percentagesUsed = 0
        val newRolls = rolls.map {
            if (!it.hasNonZeroRange()) it
            else it.getWithPercentRoll(percentages[percentagesUsed++])
        }
        return CustomAttribute(type, tier, newRolls, slot, id)
    }
}