package de.fuballer.mcendgame.client.component.block

import de.fuballer.mcendgame.client.component.block.demonic_crucible.DemonicCrucibleBlockEntityRenderer
import de.fuballer.mcendgame.client.component.block.dungeon_device.DungeonDeviceRenderer
import de.fuballer.mcendgame.client.component.block.dungeon_device.DungeonDeviceSpecialRenderer
import de.fuballer.mcendgame.client.component.block.totem_statue.TotemStatueBlockEntityRenderer
import de.fuballer.mcendgame.main.component.block.CustomBlockEntityTypes
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.initializer.Initializer
import net.minecraft.client.core.registries.BuiltInClientRegistries
import net.minecraft.client.core.registries.ClientRegistries
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType

@Injectable
class BlockEntityRendererRegisterer {
    @Initializer
    fun init() {
        registerBlockEntityRenderer(CustomBlockEntityTypes.TOTEM_STATUE) { ctx -> TotemStatueBlockEntityRenderer(ctx) }
        registerBlockEntityRenderer(CustomBlockEntityTypes.DEMONIC_CRUCIBLE) { ctx -> DemonicCrucibleBlockEntityRenderer(ctx) }
        registerBlockEntityRenderer(CustomBlockEntityTypes.DUNGEON_DEVICE) { ctx -> DungeonDeviceRenderer(ctx) }

        Registry.register(
            BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE,
            IdentifierUtil.default("dungeon_device"),
            DungeonDeviceSpecialRenderer.Unbaked.MAP_CODEC,
        )
    }

    private fun <T : BlockEntity, S : BlockEntityRenderState> registerBlockEntityRenderer(
        type: BlockEntityType<T>,
        provider: BlockEntityRendererProvider<T, S>,
    ) {
        val id = requireNotNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type))
        Registry.register(
            BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
            ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, id),
            provider,
        )
    }
}
