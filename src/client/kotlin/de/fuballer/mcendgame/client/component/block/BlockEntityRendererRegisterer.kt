package de.fuballer.mcendgame.client.component.block

import de.fuballer.mcendgame.client.component.block.demonic_crucible.DemonicCrucibleBlockEntityRenderer
import de.fuballer.mcendgame.client.component.block.dungeon_device.DungeonDeviceRenderer
import de.fuballer.mcendgame.client.component.block.totem_statue.TotemStatueBlockEntityRenderer
import de.fuballer.mcendgame.main.component.block.CustomBlockEntityTypes
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.initializer.Initializer
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers

@Injectable
class BlockEntityRendererRegisterer {
    @Initializer
    fun init() {
        BlockEntityRenderers.register(CustomBlockEntityTypes.TOTEM_STATUE) { ctx -> TotemStatueBlockEntityRenderer(ctx) }
        BlockEntityRenderers.register(CustomBlockEntityTypes.DEMONIC_CRUCIBLE) { ctx -> DemonicCrucibleBlockEntityRenderer(ctx) }
        BlockEntityRenderers.register(CustomBlockEntityTypes.DUNGEON_DEVICE) { ctx -> DungeonDeviceRenderer(ctx) }
    }
}