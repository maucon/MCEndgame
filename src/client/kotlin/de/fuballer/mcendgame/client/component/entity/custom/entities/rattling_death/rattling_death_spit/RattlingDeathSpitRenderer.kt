package de.fuballer.mcendgame.client.component.entity.custom.entities.rattling_death.rattling_death_spit

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import de.fuballer.mcendgame.main.component.entity.custom.entities.rattling_death.RattlingDeathSpitEntity
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import net.minecraft.client.model.geom.ModelLayers
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.client.renderer.texture.OverlayTexture

class RattlingDeathSpitRenderer(
    context: EntityRendererProvider.Context,
) : EntityRenderer<RattlingDeathSpitEntity, RattlingDeathSpitRenderState>(context) {
    companion object {
        private val TEXTURE = IdentifierUtil.default("textures/entity/rattling_death/rattling_death_spit.png")
    }

    private val model: RattlingDeathSpitModel = RattlingDeathSpitModel(context.bakeLayer(ModelLayers.LLAMA_SPIT))

    override fun submit(
        state: RattlingDeathSpitRenderState,
        poseStack: PoseStack,
        submitNodeCollector: SubmitNodeCollector,
        camera: CameraRenderState,
    ) {
        poseStack.pushPose()

        poseStack.translate(0.0f, 0.15f, 0.0f)
        poseStack.rotateDegrees(Axis.YP, state.yRot - 90.0f)
        poseStack.rotateDegrees(Axis.ZP, state.xRot)
        submitNodeCollector.submitModel(
            this.model,
            state,
            poseStack,
            TEXTURE,
            state.lightCoords,
            OverlayTexture.NO_OVERLAY,
            state.outlineColor,
        )

        poseStack.popPose()
        super.submit(state, poseStack, submitNodeCollector, camera)
    }

    override fun createRenderState() = RattlingDeathSpitRenderState()

    override fun extractRenderState(
        entity: RattlingDeathSpitEntity,
        state: RattlingDeathSpitRenderState,
        partialTicks: Float,
    ) {
        super.extractRenderState(entity, state, partialTicks)
        state.xRot = entity.getXRot(partialTicks)
        state.yRot = entity.getYRot(partialTicks)
    }
}
