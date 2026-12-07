package de.fuballer.mcendgame.main.component.dungeon.tree

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import de.fuballer.mcendgame.main.component.dungeon.tree.node.DungeonTreeNode
import de.fuballer.mcendgame.main.component.dungeon.tree.node.NodeTemplate
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

private const val DUNGEON_TREE_NBT = "PlayerDungeonTree"

data class PlayerDungeonTree(
    var unlockedPoints: Int = 0,
    val activeNodes: MutableSet<DungeonTreeNode> = mutableSetOf(DungeonTreeSettings.LAYOUT.start),
) {
    companion object {
        val PACKET_CODEC: StreamCodec<RegistryFriendlyByteBuf, PlayerDungeonTree> =
            StreamCodec.composite(
                ByteBufCodecs.VAR_INT, PlayerDungeonTree::unlockedPoints,
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), { tree -> tree.activeNodes.map { it.id } },
                { unlockedPoints, activeNodeIds ->
                    PlayerDungeonTree(
                        unlockedPoints,
                        activeNodeIds.mapNotNull { id -> DungeonTreeSettings.LAYOUT.fromId(id) }.toMutableSet(),
                    )
                },
            )

        val CODEC: Codec<PlayerDungeonTree> = RecordCodecBuilder.create { instance ->
            instance.group(
                Codec.INT.fieldOf("unlocked_points").forGetter(PlayerDungeonTree::unlockedPoints),
                Codec.STRING.listOf().fieldOf("active_nodes").forGetter { tree -> tree.activeNodes.map { it.id } }
            ).apply(instance) { level, activeNodeIds ->
                PlayerDungeonTree(
                    level,
                    activeNodeIds.mapNotNull { id -> DungeonTreeSettings.LAYOUT.fromId(id) }.toMutableSet(),
                )
            }
        }

        fun write(dungeonTree: PlayerDungeonTree, view: ValueOutput) {
            view.store(DUNGEON_TREE_NBT, CODEC, dungeonTree)
        }

        fun read(view: ValueInput): PlayerDungeonTree = view.read(DUNGEON_TREE_NBT, CODEC).orElseGet { PlayerDungeonTree() }
    }

    fun isActive(node: DungeonTreeNode) = node == DungeonTreeSettings.LAYOUT.start || activeNodes.contains(node)

    fun count(template: NodeTemplate) = activeNodes.count { it.template === template }

    inline fun ifActive(template: NodeTemplate, block: (count: Int) -> Unit) {
        val count = count(template)
        if (count > 0) block(count)
    }

    fun deactivate(node: DungeonTreeNode) {
        activeNodes.remove(node)
    }

    fun activate(node: DungeonTreeNode) {
        activeNodes.add(node)
    }

    fun copy() = PlayerDungeonTree(unlockedPoints, activeNodes.toMutableSet())
}