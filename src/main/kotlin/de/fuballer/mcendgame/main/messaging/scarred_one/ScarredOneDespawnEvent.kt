package de.fuballer.mcendgame.main.messaging.scarred_one

import de.fuballer.mcendgame.main.component.entity.custom.entities.scarred_one.ScarredOneEntity
import net.minecraft.server.level.ServerPlayer

data class ScarredOneDespawnEvent(
    /**
     * the player who accepted/denied
     */
    val player: ServerPlayer,
    val entity: ScarredOneEntity,
    val accepted: Boolean,
)