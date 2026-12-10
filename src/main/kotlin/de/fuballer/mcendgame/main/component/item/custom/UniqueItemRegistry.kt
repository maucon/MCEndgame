package de.fuballer.mcendgame.main.component.item.custom

import de.fuballer.mcendgame.main.component.item.custom.armor.materials.CustomArmorMaterial
import de.fuballer.mcendgame.main.util.extension.withUnsplitTooltip
import de.fuballer.mcendgame.main.util.minecraft.RegistryUtil
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.equipment.ArmorType

object UniqueItemRegistry {
    val ENTRIES: Map<String, Item>
        field = mutableMapOf<String, Item>()

    fun registerArmorItem(
        factory: (Item.Properties) -> Item,
        material: CustomArmorMaterial,
        type: ArmorType,
        itemKey: ResourceKey<Item>
    ): Item {
        val item = RegistryUtil.registerArmorItem(factory, material, type, itemKey)
        ENTRIES[itemKey.identifier().path] = item
        return item
    }

    fun registerToolItem(
        factory: (Item.Properties) -> Item,
        settings: Item.Properties,
        itemKey: ResourceKey<Item>
    ): Item {
        val item = RegistryUtil.registerItem(
            factory,
            settings.withUnsplitTooltip(),
            itemKey,
        )
        ENTRIES[itemKey.identifier().path] = item
        return item
    }

    fun registerMiscItem(
        factory: (Item.Properties) -> Item,
        settings: Item.Properties,
        itemKey: ResourceKey<Item>
    ) = registerToolItem(factory, settings, itemKey)
}