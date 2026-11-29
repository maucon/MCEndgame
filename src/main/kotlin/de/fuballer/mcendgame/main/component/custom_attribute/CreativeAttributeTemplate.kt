package de.fuballer.mcendgame.main.component.custom_attribute

import de.fuballer.mcendgame.main.component.custom_attribute.CustomAttributesExtensions.getCustomAttributes
import de.fuballer.mcendgame.main.component.custom_attribute.CustomAttributesExtensions.updateCustomAttributes
import de.fuballer.mcendgame.main.component.data_component_type.CustomDataComponentType
import net.minecraft.world.item.ItemStack

/**
 * Creative inventory tabs generate their stacks once and only hand out copies of them.
 * Because custom attribute ids must be unique per stack, the stacks displayed in the
 * creative inventory are templates: every copy gets fresh attribute ids.
 */
object CreativeAttributeTemplate {
    fun ItemStack.markAsTemplate(): ItemStack {
        if (!has(CustomDataComponentType.CUSTOM_ATTRIBUTE)) return this
        set(CustomDataComponentType.CREATIVE_ATTRIBUTE_TEMPLATE, true)
        return this
    }

    fun ItemStack.instantiateTemplate(): ItemStack {
        if (!has(CustomDataComponentType.CREATIVE_ATTRIBUTE_TEMPLATE)) return this
        remove(CustomDataComponentType.CREATIVE_ATTRIBUTE_TEMPLATE)

        val attributes = getCustomAttributes()
        if (attributes.isNotEmpty()) updateCustomAttributes(attributes.map { it.getWithNewId() })

        return this
    }
}
