package de.fuballer.mcendgame.main.component.custom_attribute.effects.more_damage

import de.fuballer.mcendgame.main.component.custom_attribute.CustomAttributesExtensions.asDoubleRoll
import de.fuballer.mcendgame.main.component.custom_attribute.types.CustomAttributeTypes
import de.fuballer.mcendgame.main.messaging.damage.DamageCalculationCommand
import de.maucon.mauconframework.command.CommandHandler
import de.maucon.mauconframework.di.annotation.Injectable
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes

@Injectable
class MoreAttackDamagePerArmorService {
    @CommandHandler
    fun on(cmd: DamageCalculationCommand) {
        val attributes = cmd.damagerAttributes[CustomAttributeTypes.MORE_ATTACK_DAMAGE_PER_ARMOR] ?: return
        val damager = cmd.damager as? LivingEntity ?: return
        val armor = damager.getAttributeValue(Attributes.ARMOR)
        attributes.forEach {
            val damagePerArmor = it.rolls[0].asDoubleRoll().getValue()
            cmd.moreAttackDamage.add(armor * damagePerArmor)
        }
    }
}