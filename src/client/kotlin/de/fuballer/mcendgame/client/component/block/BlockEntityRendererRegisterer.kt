package de.fuballer.mcendgame.client.component.block

import de.fuballer.mcendgame.client.component.block.demonic_crucible.DemonicCrucibleBlockEntityRenderer
import de.fuballer.mcendgame.client.component.block.dungeon_device.DungeonDeviceRenderer
import de.fuballer.mcendgame.client.component.block.dungeon_device.DungeonDeviceSpecialRenderer
import de.fuballer.mcendgame.client.component.block.totem_statue.TotemStatueBlockEntityRenderer
import de.fuballer.mcendgame.main.component.block.CustomBlockEntityTypes
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.initializer.Initializer
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers
import net.minecraft.client.renderer.special.SpecialModelRenderers

@Injectable
class BlockEntityRendererRegisterer {
    @Initializer
    fun init() {
        BlockEntityRenderers.register(CustomBlockEntityTypes.TOTEM_STATUE) { ctx -> TotemStatueBlockEntityRenderer(ctx) }
        BlockEntityRenderers.register(CustomBlockEntityTypes.DEMONIC_CRUCIBLE) { ctx -> DemonicCrucibleBlockEntityRenderer(ctx) }
        BlockEntityRenderers.register(CustomBlockEntityTypes.DUNGEON_DEVICE) { ctx -> DungeonDeviceRenderer(ctx) }

        SpecialModelRenderers.ID_MAPPER.put(IdentifierUtil.default("dungeon_device"), DungeonDeviceSpecialRenderer.Unbaked.MAP_CODEC)
    }
}