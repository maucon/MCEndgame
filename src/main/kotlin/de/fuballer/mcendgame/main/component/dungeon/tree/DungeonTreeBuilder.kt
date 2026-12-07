package de.fuballer.mcendgame.main.component.dungeon.tree

import de.fuballer.mcendgame.main.component.dungeon.tree.node.DungeonTreeNode
import de.fuballer.mcendgame.main.component.dungeon.tree.node.DungeonTreeNodeTemplates
import de.fuballer.mcendgame.main.component.dungeon.tree.node.NodeTemplate

class DungeonTreeLayout(
    val start: DungeonTreeNode,
    val nodes: Map<String, DungeonTreeNode>,
    val connections: List<Pair<DungeonTreeNode, DungeonTreeNode>>,
) {
    fun fromId(id: String) = nodes[id]

    val neighbors: Map<DungeonTreeNode, List<DungeonTreeNode>> = buildMap<DungeonTreeNode, MutableList<DungeonTreeNode>> {
        connections.forEach { (a, b) ->
            getOrPut(a) { mutableListOf() }.add(b)
            getOrPut(b) { mutableListOf() }.add(a)
        }
    }

    val minX = nodes.values.minOf { it.xPos }
    val maxX = nodes.values.maxOf { it.xPos }
    val minY = nodes.values.minOf { it.yPos }
    val maxY = nodes.values.maxOf { it.yPos }
}

class DungeonTreeBuilder {
    private val nodes = linkedMapOf<String, DungeonTreeNode>()
    private val connections = mutableListOf<Pair<DungeonTreeNode, DungeonTreeNode>>()

    val start = add(DungeonTreeNode("start", DungeonTreeNodeTemplates.Start, 0, 0))

    private fun add(node: DungeonTreeNode): DungeonTreeNode {
        require(nodes.putIfAbsent(node.id, node) == null) { "Duplicate node id: ${node.id}" }
        require(nodes.values.count { it.xPos == node.xPos && it.yPos == node.yPos } == 1) {
            "Duplicate node position (${node.xPos}, ${node.yPos}): ${node.id}"
        }
        return node
    }

    /** Creates a node at an absolute position, connected from every given parent. */
    fun node(id: String, template: NodeTemplate, x: Int, y: Int, vararg parents: DungeonTreeNode): DungeonTreeNode {
        val node = add(DungeonTreeNode(id, template, x, y))
        parents.forEach { connections += it to node }
        return node
    }

    /** Creates id_1..id_count in a straight line, starting one step away from [from]. */
    fun chain(id: String, template: NodeTemplate, from: DungeonTreeNode, dx: Int, dy: Int, count: Int): List<DungeonTreeNode> {
        var previous = from
        return (1..count).map { i ->
            node("${id}_$i", template, from.xPos + dx * i, from.yPos + dy * i, previous).also { previous = it }
        }
    }

    fun link(from: DungeonTreeNode, to: DungeonTreeNode) {
        connections += from to to
    }

    fun build(): DungeonTreeLayout {
        val reachable = mutableSetOf(start)
        var changed = true
        while (changed) {
            changed = connections.any { (a, b) -> a in reachable && reachable.add(b) }
        }
        val unreachable = nodes.values - reachable
        require(unreachable.isEmpty()) { "Unreachable nodes: $unreachable" }
        return DungeonTreeLayout(start, nodes.toMap(), connections.toList())
    }
}

fun dungeonTree(block: DungeonTreeBuilder.() -> Unit) = DungeonTreeBuilder().apply(block).build()
