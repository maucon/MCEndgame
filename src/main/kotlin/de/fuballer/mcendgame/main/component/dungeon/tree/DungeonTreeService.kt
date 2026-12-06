package de.fuballer.mcendgame.main.component.dungeon.tree

import de.fuballer.mcendgame.main.component.dungeon.tree.networking.DungeonTreePayload
import de.fuballer.mcendgame.main.component.dungeon.tree.node.DungeonTreeNode
import de.fuballer.mcendgame.main.util.extension.mixin.PlayerEntityMixinExtension.getDungeonTree
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonTree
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

    private fun sendTree(player: ServerPlayer, playerTree: PlayerDungeonTree) {
        ServerPlayNetworking.send(
            player,
            DungeonTreePayload(playerTree, player.level().getDungeonTree())
        )
    }

    fun playerClickedNode(
        player: ServerPlayer,
        nodeId: String,
    ) {
        val playerTree = player.getDungeonTree()
        val clickedNode = DungeonTreeNode.fromId(nodeId) ?: return
        if (clickedNode == DungeonTreeNode.START) return

        // TODO point limit checks
        if (playerTree.isActive(clickedNode)) {
            if (canDeactivate(playerTree, clickedNode)) playerTree.deactivate(clickedNode)
            else return
        } else {
            if (canActivate(playerTree, clickedNode)) playerTree.activate(clickedNode)
            else return
        }

        sendTree(player, playerTree)
    }

    private fun canActivate(
        playerTree: PlayerDungeonTree,
        node: DungeonTreeNode,
    ) = DungeonTreeSettings.CONNECTIONS.any { (it.first == node && playerTree.isActive(it.second)) || (it.second == node && playerTree.isActive(it.first)) }

    private fun canDeactivate(
        playerTree: PlayerDungeonTree,
        node: DungeonTreeNode,
    ): Boolean {
        val reachedNodes = mutableSetOf<DungeonTreeNode>()
        val heads = ArrayDeque<DungeonTreeNode>()
        heads.add(DungeonTreeNode.START)

        while (heads.isNotEmpty()) {
            val current = heads.removeFirst()

            DungeonTreeSettings.CONNECTIONS.forEach { (first, second) ->
                val neighbor = when (current) {
                    first -> second
                    second -> first
                    else -> return@forEach
                }

                if (neighbor == node) return@forEach
                if (neighbor == DungeonTreeNode.START) return@forEach
                if (!playerTree.isActive(neighbor)) return@forEach
                if (!reachedNodes.add(neighbor)) return@forEach
                heads.add(neighbor)
            }
        }

        val resultingActiveNodes = playerTree.activeNodes.filter { it != node && it != DungeonTreeNode.START }
        return reachedNodes.size == resultingActiveNodes.size
    }
}