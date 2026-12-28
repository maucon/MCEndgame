package de.fuballer.mcendgame.main.component.item.custom.armor.item.lamias_curse

import de.fuballer.mcendgame.main.component.custom_attribute.data.DoubleBounds
import de.fuballer.mcendgame.main.component.custom_attribute.data.RollableCustomAttribute
import de.fuballer.mcendgame.main.component.custom_attribute.types.CustomAttributeTypes
import de.fuballer.mcendgame.main.component.custom_attribute.types.VanillaAttributeTypes
import de.fuballer.mcendgame.main.component.item.custom.UniqueAttributesItem
import de.fuballer.mcendgame.main.component.item.custom.armor.interfaces.HideBipedBoneArmor
import de.fuballer.mcendgame.main.component.item.custom.armor.interfaces.HideOtherArmorArmor
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.EquipmentSlotGroup

class LamiasCurse(
    settings: Properties,
) : UniqueAttributesItem(settings), HideBipedBoneArmor, HideOtherArmorArmor {
    override val hiddenBones = listOf(
        HideBipedBoneArmor.BipedBone.LEGS,
    )
    override val hiddenArmor = listOf(
        EquipmentSlot.FEET,
    )

    override fun getAttributeModifierSlot() = EquipmentSlotGroup.LEGS

    override fun getCustomAttributes() = listOf(
        RollableCustomAttribute(CustomAttributeTypes.WITHER, 0),
        RollableCustomAttribute(VanillaAttributeTypes.INCREASED_MOVEMENT_SPEED, 0, DoubleBounds(0.15, 0.2)),
        RollableCustomAttribute(CustomAttributeTypes.SPELL_RESISTANCE, 0, DoubleBounds(0.12, 0.18)),
        RollableCustomAttribute(CustomAttributeTypes.DODGE, 0, DoubleBounds(0.05, 0.1)),
    )
}