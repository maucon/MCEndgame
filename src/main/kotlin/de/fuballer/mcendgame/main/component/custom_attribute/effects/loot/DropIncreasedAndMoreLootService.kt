package de.fuballer.mcendgame.main.component.custom_attribute.effects.loot

import de.fuballer.mcendgame.main.component.custom_attribute.CustomAttributesExtensions.asDoubleRoll
import de.fuballer.mcendgame.main.component.custom_attribute.CustomAttributesExtensions.getAllCustomAttributes
import de.fuballer.mcendgame.main.component.custom_attribute.types.CustomAttributeTypes
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonBossCrystalDropCommand
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonEnemyDropEquipmentCommand
import de.maucon.mauconframework.command.CommandHandler
import de.maucon.mauconframework.di.annotation.Injectable
import net.minecraft.world.entity.LivingEntity

@Injectable
object DropIncreasedAndMoreLootService {
    @CommandHandler(priority = 1)
    fun on(cmd: DungeonBossCrystalDropCommand) {
        addIncreasedAndMore(cmd.boss, cmd.increasedCrystals, cmd.moreCrystals)
    }

    @CommandHandler(priority = 1)
    fun on(cmd: DungeonEnemyDropEquipmentCommand) {
        addIncreasedAndMore(cmd.entity, cmd.increased, cmd.more)
    }

    private fun addIncreasedAndMore(
        entity: LivingEntity,
        increasedList: MutableList<Double>,
        moreList: MutableList<Double>,
    ) {
        val attributes = entity.getAllCustomAttributes()

        attributes[CustomAttributeTypes.DROP_INCREASED_LOOT]?.also { incAttributes ->
            increasedList.add(incAttributes.sumOf { it.rolls[0].asDoubleRoll().getValue() })
        }

        attributes[CustomAttributeTypes.DROP_MORE_LOOT]?.also { moreAttributes ->
            moreList.addAll(moreAttributes.map { it.rolls[0].asDoubleRoll().getValue() })
        }
    }
}