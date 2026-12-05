package de.fuballer.mcendgame.client.component.block.dungeon_device

import com.mojang.blaze3d.vertex.PoseStack
import de.fuballer.mcendgame.main.component.block.blocks.dungeon_device.DungeonDeviceBlockEntity
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.Identifier
import net.minecraft.world.phys.Vec3
import org.joml.Matrix3f
import org.joml.Quaternionf
import org.joml.Vector3f
import kotlin.math.abs
import kotlin.math.min

class DungeonDeviceRenderer(
    context: BlockEntityRendererProvider.Context,
) : BlockEntityRenderer<DungeonDeviceBlockEntity, DungeonDeviceRenderState> {
    private val frame: ModelPart = context.bakeLayer(FRAME_LAYER)
    private val outerCore: ModelPart = context.bakeLayer(OUTER_CORE_LAYER)
    private val innerCore: ModelPart = context.bakeLayer(INNER_CORE_LAYER)

    override fun createRenderState() = DungeonDeviceRenderState()

    override fun extractRenderState(
        blockEntity: DungeonDeviceBlockEntity,
        state: DungeonDeviceRenderState,
        partialTicks: Float,
        cameraPosition: Vec3,
        breakProgress: CrumblingOverlay?
    ) {
        super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress)
        state.animationTime = blockEntity.animationTime
    }

    override fun submit(
        state: DungeonDeviceRenderState,
        poseStack: PoseStack,
        submitNodeCollector: SubmitNodeCollector,
        camera: CameraRenderState,
    ) {
        poseStack.pushPose()
        poseStack.translate(0.5f, 0.5f, 0.5f)

        val frameRenderType = RenderTypes.entityCutout(FRAME_TEXTURE)
        submitNodeCollector.submitModelPart(frame, poseStack, frameRenderType, state.lightCoords, OverlayTexture.NO_OVERLAY, null, -1)

        poseStack.pushPose()

        val outerCoreAngle = state.animationTime * 0.025f
        val outerCoreScale = min(1F, calculateFittingRotationScale(outerCoreAngle, OUTER_CORE_ROTATION_AXIS, 11F, 15F))
        poseStack.rotate(Quaternionf().rotationAxis(outerCoreAngle, OUTER_CORE_ROTATION_AXIS))
        poseStack.scale(outerCoreScale, outerCoreScale, outerCoreScale)

        val outerCoreRenderType = RenderTypes.entityTranslucentEmissive(OUTER_CORE_TEXTURE)
        submitNodeCollector.submitModelPart(outerCore, poseStack, outerCoreRenderType, state.lightCoords, OverlayTexture.NO_OVERLAY, null, -1)

        poseStack.pushPose()

        val innerCoreAngle = state.animationTime * 0.025f
        val innerCoreScale = min(1F, calculateFittingRotationScale(innerCoreAngle, INNER_CORE_ROTATION_AXIS, 8F, 10F))
        poseStack.rotate(Quaternionf().rotationAxis(state.animationTime * 0.025F, INNER_CORE_ROTATION_AXIS))
        poseStack.scale(innerCoreScale, innerCoreScale, innerCoreScale)

        val innerCoreRenderType = RenderTypes.entityTranslucentEmissive(INNER_CORE_TEXTURE)
        submitNodeCollector.submitModelPart(innerCore, poseStack, innerCoreRenderType, state.lightCoords, OverlayTexture.NO_OVERLAY, null, -1)

        poseStack.popPose()
        poseStack.popPose()
        poseStack.popPose()
    }

    private fun calculateFittingRotationScale(
        angle: Float,
        axis: Vector3f,
        innerSize: Float,
        outerSize: Float,
    ): Float {
        val rotation = Matrix3f().rotate(angle, axis)

        val extentX = abs(rotation.m00()) + abs(rotation.m01()) + abs(rotation.m02())
        val extentY = abs(rotation.m10()) + abs(rotation.m11()) + abs(rotation.m12())
        val extentZ = abs(rotation.m20()) + abs(rotation.m21()) + abs(rotation.m22())

        val maxExtent = maxOf(extentX, extentY, extentZ)
        return outerSize / (innerSize * maxExtent)
    }

    companion object {
        val OUTER_CORE_ROTATION_AXIS = Vector3f(-1.0f, 0.5f, -0.5f).normalize()
        val INNER_CORE_ROTATION_AXIS = Vector3f(0.5f, 1.0f, 0.5f).normalize()

        val FRAME_TEXTURE: Identifier = IdentifierUtil.default("textures/block/dungeon_device/frame.png")
        val FRAME_LAYER = ModelLayerLocation(IdentifierUtil.default("dungeon_device"), "frame")
        fun createFrameLayer(): LayerDefinition {
            val mesh = MeshDefinition()
            val root = mesh.root
            val shrink = CubeDeformation(-0.01f, 0f, -0.01f)
            root.addOrReplaceChild("frame", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0f, -8.0f, -8.0f, 16.0f, 16.0f, 16.0f, shrink), PartPose.ZERO)
            root.addOrReplaceChild("top_plate", CubeListBuilder.create().texOffs(0, 32).addBox(-8.0f, 7.5f, -8.0f, 16.0f, 0.0f, 16.0f, shrink), PartPose.ZERO)
            root.addOrReplaceChild("bottom_plate", CubeListBuilder.create().texOffs(0, 48).addBox(-8.0f, -7.5f, -8.0f, 16.0f, 0.0f, 16.0f, shrink), PartPose.ZERO)
            return LayerDefinition.create(mesh, 64, 64)
        }

        val OUTER_CORE_TEXTURE: Identifier = IdentifierUtil.default("textures/block/dungeon_device/outer_core.png")
        val OUTER_CORE_LAYER = ModelLayerLocation(IdentifierUtil.default("dungeon_device"), "outer_core")
        fun createOuterCoreLayer(): LayerDefinition {
            val mesh = MeshDefinition()
            val root = mesh.root
            root.addOrReplaceChild("outer_core", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, -4.0f, 8.0f, 8.0f, 8.0f, CubeDeformation(1.5f)), PartPose.ZERO)
            return LayerDefinition.create(mesh, 32, 32)
        }

        val INNER_CORE_TEXTURE: Identifier = IdentifierUtil.default("textures/block/dungeon_device/inner_core.png")
        val INNER_CORE_LAYER = ModelLayerLocation(IdentifierUtil.default("dungeon_device"), "inner_core")
        fun createInnerCoreLayer(): LayerDefinition {
            val mesh = MeshDefinition()
            val root = mesh.root
            root.addOrReplaceChild("inner_core", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, -4.0f, 8.0f, 8.0f, 8.0f), PartPose.ZERO)
            return LayerDefinition.create(mesh, 32, 32)
        }
    }
}