package de.fuballer.mcendgame.main.messaging.dungeon

import net.minecraft.server.level.ServerLevel

/**
 * only server-side
 */
data class DungeonWorldClosedEvent(
    val dungeonWorld: ServerLevel,
)