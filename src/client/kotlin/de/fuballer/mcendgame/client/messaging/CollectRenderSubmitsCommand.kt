package de.fuballer.mcendgame.client.messaging

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext

data class CollectRenderSubmitsCommand(
    val context: LevelSubmitContext,
)