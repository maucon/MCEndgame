package de.fuballer.mcendgame.main.messaging.dungeon

import net.minecraft.world.level.block.entity.BlockEntity

/**
 * only server-side
 */
data class DungeonDeviceBrokenEvent(
    val blockEntity: BlockEntity
)
