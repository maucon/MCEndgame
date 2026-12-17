package de.fuballer.mcendgame.client.component.datagen.property

import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.initializer.Initializer
import net.minecraft.client.core.registries.BuiltInClientRegistries
import net.minecraft.core.Registry

@Injectable
object CustomPropertyRegisterer {
    @Initializer
    fun init() {
        Registry.register(
            BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE,
            IdentifierUtil.default("bow/pull"),
            BowPullDurationProperty.CODEC,
        )
    }
}