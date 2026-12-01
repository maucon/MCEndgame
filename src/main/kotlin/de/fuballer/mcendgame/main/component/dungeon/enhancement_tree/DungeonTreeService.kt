package de.fuballer.mcendgame.main.component.dungeon.enhancement_tree

import de.fuballer.mcendgame.main.component.dungeon.enhancement_tree.networking.DungeonTreePayload
import de.maucon.mauconframework.di.annotation.Injectable
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player

@Injectable
class DungeonTreeService {
    fun openTreeScreen(
        commandExecutor: Player,
    ): Boolean {
        val player = commandExecutor as? ServerPlayer ?: return false

        ServerPlayNetworking.send(
            player,
            DungeonTreePayload(
                availablePoints = 13 // TODO
            )
        )

        return true
    }
}