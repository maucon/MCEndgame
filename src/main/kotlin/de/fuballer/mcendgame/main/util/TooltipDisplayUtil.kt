package de.fuballer.mcendgame.main.util

import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.TooltipDisplay

object TooltipDisplayUtil {
    // FIXME: Current fix to remove tooltip width cap; see issue #401
    fun uncapTooltipWidth(stack: ItemStack) {
        val display = stack.get(DataComponents.TOOLTIP_DISPLAY) ?: TooltipDisplay.DEFAULT
        stack.set(
            DataComponents.TOOLTIP_DISPLAY,
            TooltipDisplay(
                false,
                display.hideTooltip(),
                display.hiddenComponents(),
            ),
        )
    }
}