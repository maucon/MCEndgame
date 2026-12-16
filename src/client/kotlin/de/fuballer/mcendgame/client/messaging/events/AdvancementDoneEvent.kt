package de.fuballer.mcendgame.client.messaging.events

import net.minecraft.resources.Identifier

/**
 *  Client-Side only, player is current client
  */
data class AdvancementDoneEvent(
    val id: Identifier,
)