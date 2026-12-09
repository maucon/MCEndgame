package de.fuballer.mcendgame.client.component.render

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.pipeline.*
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import net.minecraft.client.renderer.BindGroupLayouts
import net.minecraft.client.renderer.oit.OitStage
import net.minecraft.client.renderer.pipeline.RenderPipelines

/**
 * Replacement for the removed [net.minecraft.client.renderer.oit.OitPipelineSet] from 26.3:
 * the pipeline permutations for the three OIT stages, built from a common base snippet.
 */
class OitPipelines(
    val depthBounds: RenderPipeline,
    val transmittance: RenderPipeline,
    val accumulate: RenderPipeline,
) {
    fun get(stage: OitStage): RenderPipeline = when (stage) {
        OitStage.DEPTH_BOUNDS -> depthBounds
        OitStage.TRANSMITTANCE -> transmittance
        OitStage.ACCUMULATE -> accumulate
    }
}

private fun RenderPipeline.Builder.buildOitPipelines(
    name: String,
    configure: (RenderPipeline.Builder) -> Unit = {},
): OitPipelines {
    val baseSnippet = this.buildSnippet()

    fun build(stage: OitStage): RenderPipeline {
        val stageSnippet = when (stage) {
            OitStage.DEPTH_BOUNDS -> RenderPipelines.OIT_DEPTH_BOUNDS_SNIPPET
            OitStage.TRANSMITTANCE -> RenderPipelines.OIT_TRANSMITTANCE_SNIPPET
            OitStage.ACCUMULATE -> RenderPipelines.OIT_ACCUMULATE_SNIPPET
        }
        val builder = RenderPipeline.builder(baseSnippet, stageSnippet)
            .withLocation(IdentifierUtil.default("pipeline/oit_${stage.name.lowercase()}_$name"))
        configure(builder)
        return builder.build()
    }

    return OitPipelines(
        depthBounds = build(OitStage.DEPTH_BOUNDS),
        transmittance = build(OitStage.TRANSMITTANCE),
        accumulate = build(OitStage.ACCUMULATE),
    )
}

object CustomRenderPipelines {
    // These snippets existed in 26.3 but were removed from vanilla in 26.4.
    private val MATRICES_FOG_LIGHT_DIR_SNIPPET: RenderPipeline.Snippet =
        RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.LIGHTING)
            .buildSnippet()

    private val ENTITY_EMISSIVE_SNIPPET: RenderPipeline.Snippet =
        RenderPipeline.builder(MATRICES_FOG_LIGHT_DIR_SNIPPET)
            .withVertexShader("core/entity")
            .withFragmentShader("core/entity")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withShaderDefine("EMISSIVE")
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .buildSnippet()

    private val OIT_ENTITY_SNIPPET: RenderPipeline.Snippet =
        RenderPipeline.builder()
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.FOG)
            .withBindGroupLayout(BindGroupLayouts.LIGHTING)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexShader("core/entity")
            .withFragmentShader("core/entity")
            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .withShaderDefine("ALPHA_CUTOUT", 0.1f)
            .buildSnippet()

    val LINK_OIT: OitPipelines = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withVertexShader("core/position_color")
        .withFragmentShader("core/position_color")
        .withCull(false)
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_LIGHTMAP)
        .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
        .withDepthStencilState(DepthStencilState.DEFAULT)
        .buildOitPipelines("link")

    val LINK_PIPELINE: RenderPipeline = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withLocation("pipeline/link")
        .withVertexShader("core/position_color")
        .withFragmentShader("core/position_color")
        .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
        .withCull(false)
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_LIGHTMAP)
        .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
        .build()

    val GHOSTLY_PIPELINE: RenderPipeline = RenderPipeline.builder(ENTITY_EMISSIVE_SNIPPET)
        .withLocation("pipeline/entity_translucent_emissive")
        .withShaderDefine("ALPHA_CUTOUT", 0.1f)
        .withShaderDefine("PER_FACE_LIGHTING")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
        .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
        .withCull(false)
        .withDepthStencilState(DepthStencilState.DEFAULT)
        .build()

    val GHOSTLY_OIT: OitPipelines = RenderPipeline.builder(OIT_ENTITY_SNIPPET)
        .withCull(false)
        .withDepthStencilState(DepthStencilState.DEFAULT)
        .buildOitPipelines("entity_emissive") { accumulate ->
            accumulate.withShaderDefine("PER_FACE_LIGHTING")
                .withShaderDefine("EMISSIVE")
                .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
        }

    val BOUND_ABYSS_PIPELINE: RenderPipeline = RenderPipeline.builder(MATRICES_FOG_LIGHT_DIR_SNIPPET)
        .withLocation(IdentifierUtil.default("pipeline/bound_abyss"))
        .withVertexShader(IdentifierUtil.default("core/bound_abyss"))
        .withFragmentShader(IdentifierUtil.default("core/bound_abyss"))
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withColorTargetState(ColorTargetState.DEFAULT)
        .withDepthStencilState(DepthStencilState.DEFAULT)
        .withShaderDefine("ALPHA_CUTOUT", 0.1F)
        .withShaderDefine("NO_OVERLAY")
        .withShaderDefine("PER_FACE_LIGHTING")
        .withCull(false)
        .build()

    val BEASTWEAVER_ATTACK_OIT: OitPipelines =
        RenderPipeline.builder(MATRICES_FOG_LIGHT_DIR_SNIPPET)
            .withVertexShader(IdentifierUtil.default("core/beastweaver_attack"))
            .withFragmentShader(IdentifierUtil.default("core/beastweaver_attack"))
            .withShaderDefine("ALPHA_CUTOUT", 0.1f)
            .withShaderDefine("EMISSIVE")
            .withShaderDefine("NO_OVERLAY")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, CustomVertexFormats.BEASTWEAVER_ATTACK)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withCull(false)
            .buildOitPipelines("beastweaver_attack")

    val BEASTWEAVER_ATTACK_PIPELINE: RenderPipeline =
        RenderPipeline.builder(MATRICES_FOG_LIGHT_DIR_SNIPPET)
            .withLocation(IdentifierUtil.default("pipeline/beastweaver_attack"))
            .withVertexShader(IdentifierUtil.default("core/beastweaver_attack"))
            .withFragmentShader(IdentifierUtil.default("core/beastweaver_attack"))
            .withShaderDefine("ALPHA_CUTOUT", 0.1f)
            .withShaderDefine("EMISSIVE")
            .withShaderDefine("NO_OVERLAY")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, CustomVertexFormats.BEASTWEAVER_ATTACK)
            .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withCull(false)
            .build()
}
