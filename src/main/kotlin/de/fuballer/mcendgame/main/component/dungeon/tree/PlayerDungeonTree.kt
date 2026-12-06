package de.fuballer.mcendgame.main.component.dungeon.tree

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import de.fuballer.mcendgame.main.component.dungeon.tree.node.DungeonTreeNode
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

private const val DUNGEON_TREE_NBT = "PlayerDungeonTree"

data class PlayerDungeonTree(
    var unlockedPoints: Int = 0,
    val activeNodes: MutableSet<DungeonTreeNode> = mutableSetOf(DungeonTreeNode.START),
) {
    companion object {
        val PACKET_CODEC: StreamCodec<RegistryFriendlyByteBuf, PlayerDungeonTree> =
            StreamCodec.composite(
                ByteBufCodecs.VAR_INT, PlayerDungeonTree::unlockedPoints,
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), { tree -> tree.activeNodes.map { it.id } },
                { unlockedPoints, activeNodeIds ->
                    PlayerDungeonTree(
                        unlockedPoints,
                        activeNodeIds.mapNotNull { id -> DungeonTreeNode.fromId(id) }.toMutableSet(),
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
                    activeNodeIds.mapNotNull { id -> DungeonTreeNode.fromId(id) }.toMutableSet(),
                )
            }
        }

        fun write(dungeonTree: PlayerDungeonTree, view: ValueOutput) {
            view.store(DUNGEON_TREE_NBT, CODEC, dungeonTree)
        }

        fun read(view: ValueInput): PlayerDungeonTree = view.read(DUNGEON_TREE_NBT, CODEC).orElseGet { PlayerDungeonTree() }
    }

    fun isActive(node: DungeonTreeNode) = node == DungeonTreeNode.START || activeNodes.contains(node)

    fun deactivate(node: DungeonTreeNode) {
        activeNodes.remove(node)
    }

    fun activate(node: DungeonTreeNode) {
        activeNodes.add(node)
    }

    fun copy() = PlayerDungeonTree(unlockedPoints, activeNodes.toMutableSet())
}