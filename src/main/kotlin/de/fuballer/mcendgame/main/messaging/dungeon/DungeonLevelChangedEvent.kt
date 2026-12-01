package de.fuballer.mcendgame.main.messaging.dungeon

import net.minecraft.world.entity.player.Player

/**
 * Published after a player's persistent dungeon level has progressed.
 *
 * [highestReached] is used instead of the currently selected level because players are allowed to
 * manually select a lower level after unlocking a higher one.
 */
data class DungeonLevelChangedEvent(
    val player: Player,
    val highestReached: Int,
)
