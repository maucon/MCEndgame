package de.fuballer.mcendgame.main.messaging.totem_encounter

import net.minecraft.world.entity.player.Player

/**
 * Published when a player closes the totem screen with at least one totem equipped.
 */
data class TotemSlottedEvent(
    val player: Player,
)
