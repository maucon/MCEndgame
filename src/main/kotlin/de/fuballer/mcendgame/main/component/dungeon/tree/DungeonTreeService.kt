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
    private val layout = DungeonTreeSettings.LAYOUT

    fun openTreeScreen(
        commandExecutor: Player,
    ): Boolean {
        val player = commandExecutor as? ServerPlayer ?: return false
        val tree = player.getDungeonTree()
        updateUnlockedPoints(player, tree)
        sendTree(player, tree, true)
        return true
    }

    private fun updateUnlockedPoints(
        player: ServerPlayer,
        tree: PlayerDungeonTree,
    ) {
        val serverAdvancements = player.level().server.advancements
        tree.unlockedPoints = DungeonTreeSettings.ADVANCEMENT_SKILL_POINTS.map { (id, points) ->
            val advancement = serverAdvancements.get(id) ?: return@map 0
            val progress = player.advancements.getOrStartProgress(advancement)
            if (progress.isDone) points else 0
        }.sum()

        if (tree.unlockedPoints < tree.activeNodes.count()) tree.activeNodes.clear()
    }

    private fun sendTree(
        player: ServerPlayer,
        playerTree: PlayerDungeonTree,
        openScreen: Boolean,
    ) {
        ServerPlayNetworking.send(
            player,
            DungeonTreePayload(playerTree, player.level().getDungeonTree(), openScreen)
        )
    }

    fun playerClickedNode(
        player: ServerPlayer,
        nodeId: String,
    ) {
        val playerTree = player.getDungeonTree()
        updateUnlockedPoints(player, playerTree)

        val clickedNode = layout.fromId(nodeId) ?: return
        if (clickedNode == layout.start) return

        if (playerTree.isActive(clickedNode)) {
            if (canDeactivate(playerTree, clickedNode)) playerTree.deactivate(clickedNode)
            else return
        } else {
            if (canActivate(playerTree, clickedNode)) playerTree.activate(clickedNode)
            else return
        }

        sendTree(player, playerTree, false)
    }

    private fun canActivate(
        playerTree: PlayerDungeonTree,
        node: DungeonTreeNode,
    ) = playerTree.activeNodes.size < playerTree.unlockedPoints && layout.neighbors[node].orEmpty().any { it == layout.start || playerTree.isActive(it) }

    private fun canDeactivate(
        playerTree: PlayerDungeonTree,
        node: DungeonTreeNode,
    ): Boolean {
        val reachedNodes = mutableSetOf<DungeonTreeNode>()
        val heads = ArrayDeque<DungeonTreeNode>()
        heads.add(layout.start)

        while (heads.isNotEmpty()) {
            layout.neighbors[heads.removeFirst()].orEmpty().forEach { neighbor ->
                if (neighbor == node || neighbor == layout.start) return@forEach
                if (!playerTree.isActive(neighbor)) return@forEach
                if (reachedNodes.add(neighbor)) heads.add(neighbor)
            }
        }

        val remainingActive = playerTree.activeNodes.count { it != node && it != layout.start }
        return reachedNodes.size == remainingActive
    }
}