package de.fuballer.mcendgame.client.component.render

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.pipeline.*
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import net.minecraft.client.renderer.BindGroupLayouts
import net.minecraft.client.renderer.oit.OitStage
import net.minecraft.client.renderer.pipeline.RenderPipelines

/**
 * Builds the OIT permutations of a custom pipeline.
 */
private fun RenderPipeline.Builder.buildOitVariants(
    name: String,
    configure: RenderPipeline.Builder.() -> Unit = {},
): Map<OitStage, RenderPipeline> {
    val baseSnippet = buildSnippet()

    return OitStage.entries.associateWith { stage ->
        RenderPipeline.builder(baseSnippet, stage.snippet)
            .withLocation(IdentifierUtil.default("pipeline/oit_${stage.name.lowercase()}_$name"))
            .apply(configure)
            .build()
    }
}

private val OitStage.snippet: RenderPipeline.Snippet
    get() = when (this) {
        OitStage.DEPTH_BOUNDS -> RenderPipelines.OIT_DEPTH_BOUNDS_SNIPPET
        OitStage.TRANSMITTANCE -> RenderPipelines.OIT_TRANSMITTANCE_SNIPPET
        OitStage.ACCUMULATE -> RenderPipelines.OIT_ACCUMULATE_SNIPPET
    }

private fun matricesFogLightDirBuilder(): RenderPipeline.Builder =
    RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withBindGroupLayout(BindGroupLayouts.LIGHTING)

private fun emissiveEntityBuilder(): RenderPipeline.Builder =
    matricesFogLightDirBuilder()
        .withVertexShader("core/entity")
        .withFragmentShader("core/entity")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withShaderDefine("EMISSIVE")
        .withDepthStencilState(DepthStencilState.DEFAULT)

private fun oitEntityBuilder(): RenderPipeline.Builder =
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
        .withShaderDefine("ALPHA_CUTOUT", 0.1F)

private fun demonkinEmissiveBuilder(): RenderPipeline.Builder =
    RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withVertexShader("core/entity")
        .withFragmentShader(IdentifierUtil.default("core/demonkin_emissive"))
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withBindGroupLayout(BindGroupLayouts.LIGHTING)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withDepthStencilState(DepthStencilState.DEFAULT)

private fun demonkinOitBuilder(): RenderPipeline.Builder =
    oitEntityBuilder()
        .withFragmentShader(IdentifierUtil.default("core/demonkin_emissive"))
        .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
        .withShaderDefine("PER_FACE_LIGHTING")
        .withCull(false)

private fun opaqueParticleNoCullBuilder(): RenderPipeline.Builder =
    RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withVertexShader("core/particle")
        .withFragmentShader("core/particle")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
        .withVertexBinding(0, DefaultVertexFormat.PARTICLE)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withDepthStencilState(DepthStencilState.DEFAULT)

private fun linkBuilder(): RenderPipeline.Builder =
    RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withVertexShader("core/position_color")
        .withFragmentShader("core/position_color")
        .withCull(false)
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_LIGHTMAP)
        .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)

private fun beastweaverAttackBuilder(): RenderPipeline.Builder =
    matricesFogLightDirBuilder()
        .withVertexShader(IdentifierUtil.default("core/beastweaver_attack"))
        .withFragmentShader(IdentifierUtil.default("core/beastweaver_attack"))
        .withShaderDefine("ALPHA_CUTOUT", 0.1F)
        .withShaderDefine("EMISSIVE")
        .withShaderDefine("NO_OVERLAY")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withVertexBinding(0, CustomVertexFormats.BEASTWEAVER_ATTACK)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withDepthStencilState(DepthStencilState.DEFAULT)
        .withCull(false)

object CustomRenderPipelines {
    val LINK_PIPELINE: RenderPipeline = linkBuilder()
        .withLocation("pipeline/link")
        .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
        .build()

    private val LINK_OIT: Map<OitStage, RenderPipeline> = linkBuilder()
        .withDepthStencilState(DepthStencilState.DEFAULT)
        .buildOitVariants("link")

    val GHOSTLY_PIPELINE: RenderPipeline = emissiveEntityBuilder()
        .withLocation("pipeline/entity_translucent_emissive")
        .withShaderDefine("ALPHA_CUTOUT", 0.1F)
        .withShaderDefine("PER_FACE_LIGHTING")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
        .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
        .withCull(false)
        .withDepthStencilState(DepthStencilState.DEFAULT)
        .build()

    private val GHOSTLY_OIT: Map<OitStage, RenderPipeline> = oitEntityBuilder()
        .withCull(false)
        .withDepthStencilState(DepthStencilState.DEFAULT)
        .buildOitVariants("entity_emissive") {
            withShaderDefine("PER_FACE_LIGHTING")
            withShaderDefine("EMISSIVE")
            withBindGroupLayout(BindGroupLayouts.SAMPLER1)
        }

    val BOUND_ABYSS_PIPELINE: RenderPipeline = matricesFogLightDirBuilder()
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

    val BEASTWEAVER_ATTACK_PIPELINE: RenderPipeline = beastweaverAttackBuilder()
        .withLocation(IdentifierUtil.default("pipeline/beastweaver_attack"))
        .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
        .build()

    private val BEASTWEAVER_ATTACK_OIT: Map<OitStage, RenderPipeline> =
        beastweaverAttackBuilder().buildOitVariants("beastweaver_attack")

    val OPAQUE_PARTICLE_NO_CULL: RenderPipeline = opaqueParticleNoCullBuilder()
        .withLocation(IdentifierUtil.default("pipeline/opaque_particle_no_cull"))
        .withColorTargetState(ColorTargetState.DEFAULT)
        .withCull(false)
        .build()

    val DEMONKIN_EMISSIVE: RenderPipeline = demonkinEmissiveBuilder()
        .withLocation("pipeline/demonkin_emissive")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
        .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
        .withShaderDefine("ALPHA_CUTOUT", 0.1F)
        .withShaderDefine("PER_FACE_LIGHTING")
        .withCull(false)
        .build()

    private val OIT_DEMONKIN_EMISSIVE: Map<OitStage, RenderPipeline> =
        demonkinOitBuilder().buildOitVariants("demonkin_emissive")

    fun linkPipeline(stage: OitStage?): RenderPipeline =
        stage?.let(LINK_OIT::getValue) ?: LINK_PIPELINE

    fun ghostlyPipeline(stage: OitStage?): RenderPipeline =
        stage?.let(GHOSTLY_OIT::getValue) ?: GHOSTLY_PIPELINE

    fun beastweaverAttackPipeline(stage: OitStage?): RenderPipeline =
        stage?.let(BEASTWEAVER_ATTACK_OIT::getValue) ?: BEASTWEAVER_ATTACK_PIPELINE

    fun demonkinEmissivePipeline(stage: OitStage?): RenderPipeline =
        stage?.let(OIT_DEMONKIN_EMISSIVE::getValue) ?: DEMONKIN_EMISSIVE
}
