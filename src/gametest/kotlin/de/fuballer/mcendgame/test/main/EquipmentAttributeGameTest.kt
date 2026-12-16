package de.fuballer.mcendgame.test.main

import de.fuballer.mcendgame.main.component.custom_attribute.CustomAttributesExtensions.getAllCustomAttributes
import de.fuballer.mcendgame.main.component.custom_attribute.CustomAttributesExtensions.setCustomAttributes
import de.fuballer.mcendgame.main.component.custom_attribute.data.CustomAttribute
import de.fuballer.mcendgame.main.component.custom_attribute.data.CustomAttributeType
import de.fuballer.mcendgame.main.component.custom_attribute.data.DoubleBounds
import de.fuballer.mcendgame.main.component.custom_attribute.data.DoubleRoll
import de.fuballer.mcendgame.main.component.custom_attribute.types.CustomAttributeTypes
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

/**
 * Locks in the per-slot collection of custom attributes from equipped items. The collection is
 * restructured into a slot loop, so which attribute belongs to which slot must not change.
 */
class EquipmentAttributeGameTest {
    @GameTest
    fun testCustomAttributesAreCollectedFromMatchingEquipmentSlots(helper: GameTestHelper) {
        val player = DungeonGameTest.spawnMockServerPlayer(helper)

        equip(
            player, EquipmentSlot.FEET, Items.IRON_BOOTS,
            CustomAttributeTypes.SPELL_DAMAGE to EquipmentSlotGroup.FEET,
            CustomAttributeTypes.INCREASED_SPELL_DAMAGE to EquipmentSlotGroup.LEGS,
        )
        equip(
            player, EquipmentSlot.LEGS, Items.IRON_LEGGINGS,
            CustomAttributeTypes.MORE_SPELL_DAMAGE to EquipmentSlotGroup.ARMOR,
            CustomAttributeTypes.SPELL_RESISTANCE to EquipmentSlotGroup.FEET,
        )
        equip(
            player, EquipmentSlot.CHEST, Items.IRON_CHESTPLATE,
            CustomAttributeTypes.MAGIC_FIND to EquipmentSlotGroup.ANY,
            CustomAttributeTypes.GHOSTLY_APPEARANCE to EquipmentSlotGroup.HEAD,
        )
        equip(
            player, EquipmentSlot.HEAD, Items.IRON_HELMET,
            CustomAttributeTypes.CRITICAL_DAMAGE_MULTIPLIER to EquipmentSlotGroup.ARMOR,
            CustomAttributeTypes.BOW_PULL_TICKS to EquipmentSlotGroup.CHEST,
        )
        equip(
            player, EquipmentSlot.MAINHAND, Items.IRON_SWORD,
            CustomAttributeTypes.INCREASED_DAMAGE to EquipmentSlotGroup.HAND,
            CustomAttributeTypes.MORE_DAMAGE to EquipmentSlotGroup.HEAD,
        )
        equip(
            player, EquipmentSlot.OFFHAND, Items.SHIELD,
            CustomAttributeTypes.STEALTH to EquipmentSlotGroup.OFFHAND,
            CustomAttributeTypes.FURY_ON_KILL to EquipmentSlotGroup.ANY,
            CustomAttributeTypes.SHIELD_DISABLED_ON_BLOCKING_HIT to EquipmentSlotGroup.MAINHAND,
        )

        val expected = setOf(
            CustomAttributeTypes.SPELL_DAMAGE,
            CustomAttributeTypes.MORE_SPELL_DAMAGE,
            CustomAttributeTypes.MAGIC_FIND,
            CustomAttributeTypes.CRITICAL_DAMAGE_MULTIPLIER,
            CustomAttributeTypes.INCREASED_DAMAGE,
            CustomAttributeTypes.STEALTH,
            CustomAttributeTypes.FURY_ON_KILL,
        )
        val collected = player.getAllCustomAttributes().keys

        helper.assertTrue(collected == expected, "Expected custom attributes $expected but collected $collected")
        helper.succeed()
    }

    private fun equip(
        player: LivingEntity,
        slot: EquipmentSlot,
        item: Item,
        vararg attributes: Pair<CustomAttributeType, EquipmentSlotGroup>,
    ) {
        val stack = ItemStack(item)
        stack.setCustomAttributes(
            attributes.map { (type, attributeSlot) ->
                CustomAttribute(type, roll = DoubleRoll(DoubleBounds(1.0)), slot = attributeSlot)
            },
            EquipmentSlotGroup.ANY,
        )
        player.setItemSlot(slot, stack)
    }
}
