package de.fuballer.mcendgame.main.messaging.scarred_one

import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonTree
import net.minecraft.server.level.ServerLevel

data class CollectScarredOneEffectCountCommand(
    val world: ServerLevel,
    var positive: Int,
    var negative: Int,
    val dungeonTree: PlayerDungeonTree = world.getDungeonTree(),
)