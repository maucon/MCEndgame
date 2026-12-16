package de.fuballer.mcendgame.client.component.screen.dungeon_enhancement_tree

import de.fuballer.mcendgame.main.component.dungeon.tree.networking.DungeonTreePayload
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
                val screen = client.gui.screen()

                if (screen is DungeonTreeScreen) {
                    screen.updateTree(payload.playerDungeonTree, payload.levelDungeonTree)
                    return@execute
                }

                if (!payload.openScreen) return@execute
                client.gui.setScreen(DungeonTreeScreen(payload.playerDungeonTree, payload.levelDungeonTree))
            }
        }
    }
}