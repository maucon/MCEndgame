package de.fuballer.mcendgame.client.component.block

import de.fuballer.mcendgame.client.component.block.dungeon_device.DungeonDeviceModel
import de.fuballer.mcendgame.client.component.block.totem_statue.TotemStatueBlockEntityModel
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.initializer.Initializer
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry

@Injectable
object BlockEntityModelRegisterer {
    @Initializer
    fun register() {
        ModelLayerRegistry.registerModelLayer(TotemStatueBlockEntityModel.MODEL_LAYER, TotemStatueBlockEntityModel.Companion::getTexturedModelData)

        ModelLayerRegistry.registerModelLayer(DungeonDeviceModel.FRAME_LAYER, DungeonDeviceModel.Companion::createFrameLayer)
        ModelLayerRegistry.registerModelLayer(DungeonDeviceModel.OUTER_CORE_LAYER, DungeonDeviceModel.Companion::createOuterCoreLayer)
        ModelLayerRegistry.registerModelLayer(DungeonDeviceModel.INNER_CORE_LAYER, DungeonDeviceModel.Companion::createInnerCoreLayer)
    }
}