package de.fuballer.mcendgame.client.component.block.dungeon_device

import com.mojang.blaze3d.vertex.PoseStack
import de.fuballer.mcendgame.client.component.block.dungeon_device.DungeonDeviceModel.Companion.FRAME_LAYER
import de.fuballer.mcendgame.client.component.block.dungeon_device.DungeonDeviceModel.Companion.INNER_CORE_LAYER
import de.fuballer.mcendgame.client.component.block.dungeon_device.DungeonDeviceModel.Companion.OUTER_CORE_LAYER
import de.fuballer.mcendgame.main.component.block.blocks.dungeon_device.DungeonDeviceBlockEntity
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.world.phys.Vec3

class DungeonDeviceRenderer(
    context: BlockEntityRendererProvider.Context,
) : BlockEntityRenderer<DungeonDeviceBlockEntity, DungeonDeviceRenderState> {
    private val model = DungeonDeviceModel(
        context.bakeLayer(FRAME_LAYER),
        context.bakeLayer(OUTER_CORE_LAYER),
        context.bakeLayer(INNER_CORE_LAYER),
    )

    override fun createRenderState() = DungeonDeviceRenderState()

    override fun extractRenderState(
        blockEntity: DungeonDeviceBlockEntity,
        state: DungeonDeviceRenderState,
        partialTicks: Float,
        cameraPosition: Vec3,
        breakProgress: CrumblingOverlay?
    ) {
        super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress)
        state.animationTime = blockEntity.animationTime + blockEntity.animationSpeed * partialTicks
    }

    override fun submit(
        state: DungeonDeviceRenderState,
        poseStack: PoseStack,
        submitNodeCollector: SubmitNodeCollector,
        camera: CameraRenderState,
    ) {
        model.submit(poseStack, submitNodeCollector, state.animationTime, state.lightCoords)
    }
}