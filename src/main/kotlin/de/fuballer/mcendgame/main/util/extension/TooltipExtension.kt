package de.fuballer.mcendgame.main.util.extension

import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.Item
import net.minecraft.world.item.component.TooltipDisplay

private val UNSPLIT_TOOLTIP_DISPLAY = TooltipDisplay(
    false,
    TooltipDisplay.DEFAULT.hideTooltip(),
    TooltipDisplay.DEFAULT.hiddenComponents(),
)

fun Item.Properties.withUnsplitTooltip(): Item.Properties =
    component(DataComponents.TOOLTIP_DISPLAY, UNSPLIT_TOOLTIP_DISPLAY)