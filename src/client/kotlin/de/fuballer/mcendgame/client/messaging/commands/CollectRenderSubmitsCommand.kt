package de.fuballer.mcendgame.client.messaging.commands

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext

data class CollectRenderSubmitsCommand(
    val context: LevelRenderContext,
)