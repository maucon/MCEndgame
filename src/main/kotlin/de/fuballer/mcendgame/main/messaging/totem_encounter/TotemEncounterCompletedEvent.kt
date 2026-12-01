package de.fuballer.mcendgame.main.messaging.totem_encounter

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel

/**
 * Published when a totem encounter has been cleared. The statue does not track a single owner, so
 * listeners award the players that are still close to the statue.
 */
data class TotemEncounterCompletedEvent(
    val world: ServerLevel,
    val position: BlockPos,
)
