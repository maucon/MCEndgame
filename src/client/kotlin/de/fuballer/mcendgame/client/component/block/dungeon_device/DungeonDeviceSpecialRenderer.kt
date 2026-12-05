package de.fuballer.mcendgame.client.component.block.dungeon_device

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.serialization.MapCodec
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer
import net.minecraft.client.renderer.special.SpecialModelRenderer
import org.joml.Vector3fc
import java.util.function.Consumer

class DungeonDeviceSpecialRenderer(
    private val frameModelPart: ModelPart,
    private val outerCoreModelPart: ModelPart,
    private val innerCoreModelPart: ModelPart,
) : NoDataSpecialModelRenderer {
    private val model = DungeonDeviceModel(frameModelPart, outerCoreModelPart, innerCoreModelPart)
    private val startTime = System.currentTimeMillis()

    override fun submit(
        poseStack: PoseStack,
        submitNodeCollector: SubmitNodeCollector,
        lightCoords: Int,
        overlayCoords: Int,
        hasFoil: Boolean,
        outlineColor: Int
    ) {
        val animationTime = (System.currentTimeMillis() - startTime) / 50F
        model.submit(poseStack, submitNodeCollector, animationTime, lightCoords)
    }

    override fun getExtents(output: Consumer<Vector3fc>) {
        val poseStack = PoseStack()
        frameModelPart.getExtentsForGui(poseStack, output)
        innerCoreModelPart.getExtentsForGui(poseStack, output)
        outerCoreModelPart.getExtentsForGui(poseStack, output)
    }

    class Unbaked : NoDataSpecialModelRenderer.Unbaked {
        companion object {
            val MAP_CODEC: MapCodec<Unbaked> = MapCodec.unit(Unbaked())
        }

        override fun type() = MAP_CODEC

        override fun bake(context: SpecialModelRenderer.BakingContext): DungeonDeviceSpecialRenderer {
            return DungeonDeviceSpecialRenderer(
                context.entityModelSet().bakeLayer(DungeonDeviceModel.FRAME_LAYER),
                context.entityModelSet().bakeLayer(DungeonDeviceModel.OUTER_CORE_LAYER),
                context.entityModelSet().bakeLayer(DungeonDeviceModel.INNER_CORE_LAYER),
            )
        }
    }
}