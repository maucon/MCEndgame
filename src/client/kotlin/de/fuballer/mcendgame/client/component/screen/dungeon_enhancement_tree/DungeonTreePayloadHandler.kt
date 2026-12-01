package de.fuballer.mcendgame.client.component.screen.dungeon_enhancement_tree

import de.fuballer.mcendgame.main.component.dungeon.enhancement_tree.networking.DungeonTreePayload
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.initializer.Initializer
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking

@Injectable
class DungeonTreePayloadHandler {
    @Initializer
    fun register() {
        ClientPlayNetworking.registerGlobalReceiver(DungeonTreePayload.ID) { payload, context ->
            val client = context.client()

            client.execute {
                client.gui.setScreen(
                    DungeonTreeScreen(
                        payload.availablePoints
                    )
                )
            }
        }
    }
}