package de.fuballer.mcendgame.main.component.dungeon.tree

import de.fuballer.mcendgame.main.component.dungeon.tree.networking.DungeonTreePayload
import de.fuballer.mcendgame.main.util.extension.mixin.PlayerEntityMixinExtension.getDungeonTree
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
        sendTree(player, player.getDungeonTree())
        return true
    }

    private fun sendTree(player: ServerPlayer, tree: PlayerDungeonTree) {
        ServerPlayNetworking.send(
            player,
            DungeonTreePayload(tree)
        )
    }

    fun playerClickedNode(
        player: ServerPlayer,
        nodeId: String,
    ) {
        val playerTree = player.getDungeonTree()
        val clickedNode = DungeonTreeSettings.getNodeFromId(nodeId) ?: return
        if (clickedNode.id == DungeonTreeSettings.START_NODE.id) return

        // TODO unlocked / point limit checks
        if (playerTree.isActive(clickedNode)) {
            playerTree.deactivate(clickedNode)
        } else {
            playerTree.activate(clickedNode)
        }

        sendTree(player, playerTree)
    }
}