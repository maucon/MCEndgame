package de.fuballer.mcendgame.client.component.block

import de.fuballer.mcendgame.client.component.block.dungeon_device.DungeonDeviceRenderer
import de.fuballer.mcendgame.client.component.block.totem_statue.TotemStatueBlockEntityModel
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.initializer.Initializer
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry

@Injectable
object BlockEntityModelRegisterer {
    @Initializer
    fun register() {
        ModelLayerRegistry.registerModelLayer(TotemStatueBlockEntityModel.MODEL_LAYER, TotemStatueBlockEntityModel.Companion::getTexturedModelData)

        ModelLayerRegistry.registerModelLayer(DungeonDeviceRenderer.FRAME_LAYER, DungeonDeviceRenderer.Companion::createFrameLayer)
        ModelLayerRegistry.registerModelLayer(DungeonDeviceRenderer.OUTER_CORE_LAYER, DungeonDeviceRenderer.Companion::createOuterCoreLayer)
        ModelLayerRegistry.registerModelLayer(DungeonDeviceRenderer.INNER_CORE_LAYER, DungeonDeviceRenderer.Companion::createInnerCoreLayer)
    }
}