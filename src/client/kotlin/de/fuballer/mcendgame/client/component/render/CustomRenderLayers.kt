package de.fuballer.mcendgame.client.component.render

import de.maucon.mauconframework.di.annotation.Injectable
import net.minecraft.client.renderer.rendertype.LayeringTransform
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.resources.Identifier
import net.minecraft.util.Util
import java.util.function.Function

@Injectable // initialize CustomRenderLayers render types
object CustomRenderLayers {
    val LINK: RenderType = RenderType.create(
        "link",
        RenderSetup.builder { stage ->
            if (stage == null) CustomRenderPipelines.LINK_PIPELINE
            else CustomRenderPipelines.LINK_OIT.get(stage)
        }
            .useLightmap()
            .createRenderSetup()
    )

    fun ghostly(texture: Identifier) = GHOSTLY.apply(texture)
    val GHOSTLY: Function<Identifier, RenderType> = Util.memoize { texture ->
        val renderSetup = RenderSetup.builder { stage ->
            if (stage == null) CustomRenderPipelines.GHOSTLY_PIPELINE
            else CustomRenderPipelines.GHOSTLY_OIT.get(stage)
        }
            .withTexture("Sampler0", texture)
            .useOverlay()
            .affectsCrumbling()
            .sortOnUpload()
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup()
        RenderType.create("ghostly", renderSetup)
    }

    fun boundAbyss(texture: Identifier) = BOUND_ABYSS.apply(texture)
    val BOUND_ABYSS: Function<Identifier, RenderType> = Util.memoize { texture ->
        val renderSetup = RenderSetup.nonOitBuilder(CustomRenderPipelines.BOUND_ABYSS_PIPELINE)
            .withTexture("Sampler0", texture)
            .useLightmap()
            .useOverlay()
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .affectsCrumbling()
            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
            .createRenderSetup()
        RenderType.create("bound_abyss", renderSetup)
    }

    fun beastweaverAttack(texture: Identifier) = BEASTWEAVER_ATTACK.apply(texture)
    val BEASTWEAVER_ATTACK: Function<Identifier, RenderType> = Util.memoize { texture ->
        val renderSetup = RenderSetup.builder { stage ->
            if (stage == null) CustomRenderPipelines.BEASTWEAVER_ATTACK_PIPELINE
            else CustomRenderPipelines.BEASTWEAVER_ATTACK_OIT.get(stage)
        }
            .withTexture("Sampler0", texture)
            .useLightmap()
            .sortOnUpload()
            .setOutline(RenderSetup.OutlineProperty.NONE)
            .createRenderSetup()
        RenderType.create("beastweaver_attack", renderSetup)
    }
}