package de.fuballer.mcendgame.main.component.dungeon.tree.networking

import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload

private val PAYLOAD_ID = IdentifierUtil.default("dungeon_tree_clicked")

data class DungeonTreeClickedPayload(
    val nodeId: String,
) : CustomPacketPayload {
    companion object {
        val ID = CustomPacketPayload.Type<DungeonTreeClickedPayload>(PAYLOAD_ID)

        val CODEC: StreamCodec<RegistryFriendlyByteBuf, DungeonTreeClickedPayload> = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, DungeonTreeClickedPayload::nodeId,
            ::DungeonTreeClickedPayload
        )
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = ID
}