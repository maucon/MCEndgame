package de.fuballer.mcendgame.main.component.dungeon.tree.networking

import de.fuballer.mcendgame.main.component.dungeon.tree.DungeonTreeService
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.initializer.Initializer
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking

@Injectable
class DungeonTreeClickedPayloadHandler(
    private val dungeonTreeService: DungeonTreeService,
) {
    @Initializer
    fun register() {
        PayloadTypeRegistry.serverboundPlay().register(DungeonTreeClickedPayload.ID, DungeonTreeClickedPayload.CODEC)

        ServerPlayNetworking.registerGlobalReceiver(DungeonTreeClickedPayload.ID) { payload, context ->
            dungeonTreeService.playerClickedNode(context.player(), payload.nodeId)
        }
    }
}