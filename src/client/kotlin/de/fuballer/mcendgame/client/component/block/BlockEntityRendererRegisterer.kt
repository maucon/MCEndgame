package de.fuballer.mcendgame.client.component.block

import de.fuballer.mcendgame.client.component.block.totem_statue.TotemStatueBlockEntityRenderState
import de.fuballer.mcendgame.client.component.block.totem_statue.TotemStatueBlockEntityRenderer
import de.fuballer.mcendgame.main.component.block.CustomBlockEntityTypes
import de.fuballer.mcendgame.main.component.block.blocks.totem_statue.TotemStatueBlockEntity
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.initializer.Initializer
import net.minecraft.client.core.registries.BuiltInClientRegistries
import net.minecraft.client.core.registries.ClientRegistries
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey

@Injectable
class BlockEntityRendererRegisterer {
    @Initializer
    fun init() {
        val type = CustomBlockEntityTypes.TOTEM_STATUE
        val provider: BlockEntityRendererProvider<TotemStatueBlockEntity, TotemStatueBlockEntityRenderState> =
            BlockEntityRendererProvider { ctx -> TotemStatueBlockEntityRenderer(ctx) }

        Registry.register(
            BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
            ResourceKey.create(
                ClientRegistries.BLOCK_ENTITY_RENDERER,
                requireNotNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)),
            ),
            provider,
        )
    }
}
