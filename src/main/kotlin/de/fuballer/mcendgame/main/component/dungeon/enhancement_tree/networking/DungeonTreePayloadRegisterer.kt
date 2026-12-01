package de.fuballer.mcendgame.main.component.dungeon.enhancement_tree.networking

import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.initializer.Initializer
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry

@Injectable
object DungeonTreePayloadRegisterer {
    @Initializer(priority = 0) // before DungeonTreePayloadHandler.register
    fun register() {
        PayloadTypeRegistry.clientboundPlay().register(DungeonTreePayload.ID, DungeonTreePayload.CODEC)
    }
}