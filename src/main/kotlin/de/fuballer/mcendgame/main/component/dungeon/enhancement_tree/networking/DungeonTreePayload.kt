package de.fuballer.mcendgame.main.component.dungeon.enhancement_tree.networking

import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload

private val PAYLOAD_ID = IdentifierUtil.default("dungeon_tree")

data class DungeonTreePayload(
    val availablePoints: Int,
) : CustomPacketPayload {
    companion object {
        val ID = CustomPacketPayload.Type<DungeonTreePayload>(PAYLOAD_ID)

        val CODEC: StreamCodec<RegistryFriendlyByteBuf, DungeonTreePayload> = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DungeonTreePayload::availablePoints,
            ::DungeonTreePayload
        )
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = ID
}