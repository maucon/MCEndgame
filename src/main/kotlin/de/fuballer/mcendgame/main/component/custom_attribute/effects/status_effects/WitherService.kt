package de.fuballer.mcendgame.main.component.custom_attribute.effects.status_effects

import de.fuballer.mcendgame.main.component.custom_attribute.CustomAttributesExtensions.getAllCustomAttributes
import de.fuballer.mcendgame.main.component.custom_attribute.types.CustomAttributeTypes
import de.fuballer.mcendgame.main.messaging.misc.ServerLivingEntitiesEveryFiveTicksEvent
import de.fuballer.mcendgame.main.util.extension.EntityExtension.applyPeriodicEffectIfTicksPassed
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.event.EventSubscriber
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects

@Injectable
class WitherService {
    @EventSubscriber(sync = true)
    fun on(event: ServerLivingEntitiesEveryFiveTicksEvent) {
        event.entities.forEach { entity ->
            if (!entity.getAllCustomAttributes().containsKey(CustomAttributeTypes.WITHER)) return@forEach

            val effectInstance = MobEffectInstance(MobEffects.WITHER, 99, 0, true, true, true)
            entity.applyPeriodicEffectIfTicksPassed(effectInstance, 35)
        }
    }
}