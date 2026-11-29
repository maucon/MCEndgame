package de.fuballer.mcendgame.test.main

import de.fuballer.mcendgame.main.component.custom_attribute.CreativeAttributeTemplate
import de.fuballer.mcendgame.main.component.custom_attribute.CustomAttributesExtensions.getCustomAttributes
import de.fuballer.mcendgame.main.component.data_component_type.CustomDataComponentType
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.world.item.CreativeModeTab

class CreativeAttributeTemplateGameTest {
    @GameTest
    fun testCreativePreviewStacksGetDistinctAttributeIdsOnCopy(helper: GameTestHelper) {
        val tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(IdentifierUtil.default("armor"))
            ?: error("creative tab 'armor' is not registered")
        tab.buildContents(
            CreativeModeTab.ItemDisplayParameters(
                helper.level.enabledFeatures(),
                false,
                helper.level.registryAccess(),
            )
        )

        val template = tab.displayItems.firstOrNull { it.has(CustomDataComponentType.CUSTOM_ATTRIBUTE) }
            ?: error("creative tab 'armor' does not contain any item with custom attributes")

        helper.assertTrue(
            template.has(CustomDataComponentType.CREATIVE_ATTRIBUTE_TEMPLATE),
            "creative preview stack is not marked as an attribute template"
        )

        val first = template.copy()
        val second = template.copy()

        val templateIds = template.getCustomAttributes().map { it.id }
        val firstIds = first.getCustomAttributes().map { it.id }
        val secondIds = second.getCustomAttributes().map { it.id }

        helper.assertTrue(firstIds.isNotEmpty(), "instantiated template lost its custom attributes")
        helper.assertTrue(
            !first.has(CustomDataComponentType.CREATIVE_ATTRIBUTE_TEMPLATE),
            "instantiated template still carries the template marker"
        )
        helper.assertTrue(
            firstIds.size == firstIds.toSet().size,
            "attribute ids of an instantiated template are not distinct"
        )
        helper.assertTrue(
            templateIds.none { it in firstIds },
            "instantiated template still shares attribute ids with the creative preview stack"
        )
        helper.assertTrue(
            firstIds.none { it in secondIds },
            "two stacks instantiated from the same creative preview stack share attribute ids"
        )

        helper.succeed()
    }
}
