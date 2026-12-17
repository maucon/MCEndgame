package de.fuballer.mcendgame.client.component.render

import de.maucon.mauconframework.di.annotation.Injectable
import net.minecraft.client.particle.SingleQuadParticle.Layer
import net.minecraft.client.renderer.rendertype.LayeringTransform
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.resources.Identifier
import net.minecraft.util.Util
import java.util.function.Function

@Injectable // initialize CustomRenderLayers render types
object CustomRenderLayers {
    val LINK: RenderType = RenderType.create(
        "link",
        RenderSetup.builder(CustomRenderPipelines::linkPipeline)
            .useLightmap()
            .createRenderSetup()
    )

    fun ghostly(texture: Identifier) = GHOSTLY.apply(texture)
    val GHOSTLY: Function<Identifier, RenderType> = Util.memoize { texture ->
        val renderSetup = RenderSetup.builder(CustomRenderPipelines::ghostlyPipeline)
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
        val renderSetup = RenderSetup.builder(CustomRenderPipelines::beastweaverAttackPipeline)
            .withTexture("Sampler0", texture)
            .useLightmap()
            .sortOnUpload()
            .setOutline(RenderSetup.OutlineProperty.NONE)
            .createRenderSetup()
        RenderType.create("beastweaver_attack", renderSetup)
    }

    val PARTICLE_OPAQUE_NO_CULL: Layer = Layer(
        false,
        TextureAtlas.LOCATION_PARTICLES,
    ) { stage -> if (stage == null) CustomRenderPipelines.OPAQUE_PARTICLE_NO_CULL else null }

    fun demonkinEmissive(texture: Identifier) = DEMONKIN_EMISSIVE.apply(texture)
    val DEMONKIN_EMISSIVE: Function<Identifier, RenderType> = Util.memoize { texture ->
        val renderSetup = RenderSetup.builder(CustomRenderPipelines::demonkinEmissivePipeline)
            .withTexture("Sampler0", texture)
            .useLightmap()
            .useOverlay()
            .sortOnUpload()
            .createRenderSetup()
        RenderType.create(
            "demonkin_emissive",
            renderSetup,
        )
    }
}
