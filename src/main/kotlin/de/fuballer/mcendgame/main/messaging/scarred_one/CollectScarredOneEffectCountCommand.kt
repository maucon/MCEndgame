package de.fuballer.mcendgame.main.messaging.scarred_one

import net.minecraft.server.level.ServerLevel

data class CollectScarredOneEffectCountCommand(
    val world: ServerLevel,
    var positive: Int,
    var negative: Int,
)