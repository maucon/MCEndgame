package de.fuballer.mcendgame.main.component.dungeon.level

import de.fuballer.mcendgame.main.component.dungeon.completion.DungeonCompletedEvent
import de.fuballer.mcendgame.main.messaging.dungeon.ClientDungeonLevelUpdateEvent
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonLevelChangedEvent
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonPlayerDeathEvent
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonPlayerDecreaseProgressCommand
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonPlayerIncreaseProgressCommand
import de.fuballer.mcendgame.main.util.extension.mixin.PlayerEntityMixinExtension.getDungeonLevel
import de.fuballer.mcendgame.main.util.extension.mixin.PlayerEntityMixinExtension.setDungeonLevel
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonAspects
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonLevel
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.isTrainingDungeon
import de.maucon.mauconframework.command.CommandGateway
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.event.EventGateway
import de.maucon.mauconframework.event.EventSubscriber
import net.minecraft.server.level.ServerLevel
import kotlin.math.max

@Injectable
class DungeonLevelService {
    @EventSubscriber(sync = true)
    fun on(event: DungeonPlayerDeathEvent) {
        if (event.isClient) return

        val player = event.player
        val dungeonWorld = event.player.level() as ServerLevel
        val aspects = dungeonWorld.getDungeonAspects()

        if (dungeonWorld.isTrainingDungeon()) return

        val decreaseProgressCommand = DungeonPlayerDecreaseProgressCommand(aspects)
        val cmd = CommandGateway.apply(decreaseProgressCommand)
        if (cmd.decreaseBlocked || cmd.decrease <= 0) return

        val playerDungeonLevel = player.getDungeonLevel()
        if (playerDungeonLevel.locked && playerDungeonLevel.level <= DungeonLevelSettings.getClientSetLevelLimit(playerDungeonLevel.highestReached)) {
            player.sendSystemMessage(DungeonLevelSettings.REGRESS_LOCKED_MESSAGE)
            return
        }

        val current = playerDungeonLevelToInt(playerDungeonLevel)
        val decreased = current - cmd.decrease
        val newPlayerDungeonLevel = intToPlayerDungeonLevel(decreased, playerDungeonLevel)
        player.setDungeonLevel(newPlayerDungeonLevel)

        player.sendSystemMessage(DungeonLevelSettings.getRegressMessage(newPlayerDungeonLevel.level, newPlayerDungeonLevel.levelProgress))
    }

    @EventSubscriber(sync = true)
    fun on(event: DungeonCompletedEvent) {
        val dungeonWorld = event.dungeonWorld
        val aspects = dungeonWorld.getDungeonAspects()
        val dungeonLevel = dungeonWorld.getDungeonLevel()

        val dungeonPlayerIncreaseProgressCommand = DungeonPlayerIncreaseProgressCommand(aspects)
        val cmd = CommandGateway.apply(dungeonPlayerIncreaseProgressCommand)
        if (cmd.progressBlocked) return

        event.players.forEach { player ->
            val playerDungeonLevel = player.getDungeonLevel()

            if (playerDungeonLevel.locked) {
                player.sendSystemMessage(DungeonLevelSettings.COMPLETION_LOCKED_MESSAGE)
                return@forEach
            }

            if (playerDungeonLevel.level > dungeonLevel) {
                player.sendSystemMessage(DungeonLevelSettings.NO_PROGRESS_MESSAGE)
                return@forEach
            }

            val current = playerDungeonLevelToInt(playerDungeonLevel)
            val increased = current + cmd.progressGranted
            val newPlayerDungeonLevel = intToPlayerDungeonLevel(increased, playerDungeonLevel)
            player.setDungeonLevel(newPlayerDungeonLevel)
            EventGateway.publish(DungeonLevelChangedEvent(player, newPlayerDungeonLevel.highestReached))

            player.sendSystemMessage(DungeonLevelSettings.getProgressMessage(newPlayerDungeonLevel.level, newPlayerDungeonLevel.levelProgress))
        }
    }

    @EventSubscriber(sync = true)
    fun on(event: ClientDungeonLevelUpdateEvent) {
        val player = event.playerEntity
        val clientLevel = event.dungeonLevel
        val serverLevel = player.getDungeonLevel()

        val cL = clientLevel.level
        if (cL != serverLevel.level
            && cL >= 1
            && cL <= DungeonLevelSettings.getClientSetLevelLimit(serverLevel.highestReached)
        ) {
            serverLevel.level = cL
            serverLevel.levelProgress = 0
        }

        serverLevel.locked = clientLevel.locked

        player.setDungeonLevel(serverLevel)
    }

    private fun playerDungeonLevelToInt(level: PlayerDungeonLevel) = (level.level - 1) * DungeonLevelSettings.LEVEL_INCREASE_THRESHOLD + level.levelProgress

    private fun intToPlayerDungeonLevel(
        int: Int,
        originalDungeonLevel: PlayerDungeonLevel,
    ) = int.coerceAtLeast(0).let {
        val newLevel = it / DungeonLevelSettings.LEVEL_INCREASE_THRESHOLD + 1
        PlayerDungeonLevel(
            newLevel,
            it % DungeonLevelSettings.LEVEL_INCREASE_THRESHOLD,
            max(newLevel, originalDungeonLevel.highestReached),
            originalDungeonLevel.locked,
        )
    }
}