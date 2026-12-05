package de.fuballer.mcendgame.main.messaging.totem_encounter

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel

data class TotemEncounterCompletedEvent(
    val world: ServerLevel,
    val position: BlockPos,
)