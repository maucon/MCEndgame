package de.fuballer.mcendgame.client.component.entity.custom

import de.fuballer.mcendgame.client.component.entity.custom.entities.arachne.ArachneEntityModel
import de.fuballer.mcendgame.client.component.entity.custom.entities.arachne.ArachneRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.beakburn.BeakburnRenderState
import de.fuballer.mcendgame.client.component.entity.custom.entities.beakburn.BeakburnRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.beastweaver.BeastweaverRenderState
import de.fuballer.mcendgame.client.component.entity.custom.entities.beastweaver.BeastweaverRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.beastweaver.beastweaver_vine.BeastweaverVineRenderState
import de.fuballer.mcendgame.client.component.entity.custom.entities.beastweaver.beastweaver_vine.BeastweaverVineRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.beastweaver.beastweaver_wolf.BeastweaverWolfRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.block_debris.BlockDebrisRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.bonecrusher.BonecrusherRenderState
import de.fuballer.mcendgame.client.component.entity.custom.entities.bonecrusher.BonecrusherRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.elf_duelist.ElfDuelistRenderState
import de.fuballer.mcendgame.client.component.entity.custom.entities.elf_duelist.ElfDuelistRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.magma_spike.MagmaSpikeRenderState
import de.fuballer.mcendgame.client.component.entity.custom.entities.magma_spike.MagmaSpikeRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.portal.PortalRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.portal.type.default_.DefaultPortalEntityModel
import de.fuballer.mcendgame.client.component.entity.custom.entities.portal.type.legacy.LegacyPortalEntityModel
import de.fuballer.mcendgame.client.component.entity.custom.entities.rattling_death.RattlingDeathRenderState
import de.fuballer.mcendgame.client.component.entity.custom.entities.rattling_death.RattlingDeathRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.rattling_death.rattling_death_spit.RattlingDeathSpitModel
import de.fuballer.mcendgame.client.component.entity.custom.entities.rattling_death.rattling_death_spit.RattlingDeathSpitRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.scarred_one.ScarredOneRenderState
import de.fuballer.mcendgame.client.component.entity.custom.entities.scarred_one.ScarredOneRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.skeleton_mage.SkeletonMageModel
import de.fuballer.mcendgame.client.component.entity.custom.entities.skeleton_mage.SkeletonMageRenderState
import de.fuballer.mcendgame.client.component.entity.custom.entities.skeleton_mage.SkeletonMageRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.spell_fireball.SpellFireballEntityModel
import de.fuballer.mcendgame.client.component.entity.custom.entities.spell_fireball.SpellFireballRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.spiderling.SpiderlingRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.swamp_golem.SwampGolemEntityModel
import de.fuballer.mcendgame.client.component.entity.custom.entities.swamp_golem.SwampGolemRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.thal_veyra.ThalVeyraRenderState
import de.fuballer.mcendgame.client.component.entity.custom.entities.thal_veyra.ThalVeyraRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.thar_zul.TharZulRenderState
import de.fuballer.mcendgame.client.component.entity.custom.entities.thar_zul.TharZulRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.training_dummy.TrainingDummyEntityModel
import de.fuballer.mcendgame.client.component.entity.custom.entities.training_dummy.TrainingDummyRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.webhook.WebhookRenderer
import de.fuballer.mcendgame.client.component.entity.custom.entities.webshot.WebshotEntityModel
import de.fuballer.mcendgame.client.component.entity.custom.entities.webshot.WebshotRenderer
import de.fuballer.mcendgame.main.component.entity.custom.CustomEntities
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.initializer.Initializer
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry
import net.minecraft.client.core.registries.BuiltInClientRegistries
import net.minecraft.client.core.registries.ClientRegistries
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.ModelLayers
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.monster.skeleton.SkeletonModel
import net.minecraft.client.renderer.entity.ArmorModelSet
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType

@Injectable
object EntityModelRegisterer {
    @Initializer
    fun register() {
        ModelLayerRegistry.registerModelLayer(
            SwampGolemEntityModel.SWAMP_GOLEM,
            SwampGolemEntityModel::getTexturedModelData
        )
        registerEntityRenderer(CustomEntities.SWAMP_GOLEM, ::SwampGolemRenderer)

        ModelLayerRegistry.registerModelLayer(ArachneEntityModel.ARACHNE, ArachneEntityModel::getTexturedModelData)
        registerEntityRenderer(CustomEntities.ARACHNE, ::ArachneRenderer)

        ModelLayerRegistry.registerModelLayer(SkeletonMageModel.SKELETON_MAGE, SkeletonModel<SkeletonMageRenderState>::createBodyLayer)
        ModelLayerRegistry.registerModelLayer(SkeletonMageModel.SKELETON_MAGE_INNER, SkeletonMageModel::createInnerLayer)
        val skeletonMageArmor: ArmorModelSet<LayerDefinition> = HumanoidModel.createArmorMeshSet(CubeDeformation(0.5F), CubeDeformation(1.0F))
            .map { mesh -> LayerDefinition.create(mesh, 64, 32) }
        ModelLayerRegistry.registerModelLayer(SkeletonMageModel.SKELETON_MAGE_ARMOR.head, skeletonMageArmor::head)
        ModelLayerRegistry.registerModelLayer(SkeletonMageModel.SKELETON_MAGE_ARMOR.chest, skeletonMageArmor::chest)
        ModelLayerRegistry.registerModelLayer(SkeletonMageModel.SKELETON_MAGE_ARMOR.legs, skeletonMageArmor::legs)
        ModelLayerRegistry.registerModelLayer(SkeletonMageModel.SKELETON_MAGE_ARMOR.feet, skeletonMageArmor::feet)
        registerEntityRenderer(CustomEntities.SKELETON_MAGE, ::SkeletonMageRenderer)

        ModelLayerRegistry.registerModelLayer(WebshotEntityModel.WEBSHOT, WebshotEntityModel::getTexturedModelData)
        registerEntityRenderer(CustomEntities.WEBSHOT, ::WebshotRenderer)

        ModelLayerRegistry.registerModelLayer(SpellFireballEntityModel.SPELL_FIREBALL, SpellFireballEntityModel::getTexturedModelData)
        ModelLayerRegistry.registerModelLayer(SpellFireballEntityModel.SPELL_FIREBALL_OUTER, SpellFireballEntityModel::getOuterTextureModelData)
        registerEntityRenderer(CustomEntities.SPELL_FIREBALL, ::SpellFireballRenderer)

        registerEntityRenderer(CustomEntities.WEBHOOK, ::WebhookRenderer)

        registerEntityRenderer(CustomEntities.SPIDERLING, ::SpiderlingRenderer)

        ModelLayerRegistry.registerModelLayer(TrainingDummyEntityModel.TRAINING_DUMMY, TrainingDummyEntityModel::getTexturedModelData)
        registerEntityRenderer(CustomEntities.TRAINING_DUMMY) { context -> TrainingDummyRenderer(context, ModelLayers.ARMOR_STAND_ARMOR) }

        registerEntityRenderer(CustomEntities.BONECRUSHER) { state -> BonecrusherRenderer<BonecrusherRenderState>(state) }
        registerEntityRenderer(CustomEntities.ELF_DUELIST) { state -> ElfDuelistRenderer<ElfDuelistRenderState>(state) }
        registerEntityRenderer(CustomEntities.BEAKBURN) { state -> BeakburnRenderer<BeakburnRenderState>(state) }
        registerEntityRenderer(CustomEntities.BEASTWEAVER) { state -> BeastweaverRenderer<BeastweaverRenderState>(state) }
        registerEntityRenderer(CustomEntities.BEASTWEAVER_WOLF, ::BeastweaverWolfRenderer)
        registerEntityRenderer(CustomEntities.BEASTWEAVER_VINE) { state -> BeastweaverVineRenderer<BeastweaverVineRenderState>(state) }

        registerEntityRenderer(CustomEntities.THAR_ZUL) { state -> TharZulRenderer<TharZulRenderState>(state) }
        registerEntityRenderer(CustomEntities.THAL_VEYRA) { state -> ThalVeyraRenderer<ThalVeyraRenderState>(state) }
        registerEntityRenderer(CustomEntities.MAGMA_SPIKE) { state -> MagmaSpikeRenderer<MagmaSpikeRenderState>(state) }

        registerEntityRenderer(CustomEntities.RATTLING_DEATH) { state -> RattlingDeathRenderer<RattlingDeathRenderState>(state) }
        ModelLayerRegistry.registerModelLayer(RattlingDeathSpitModel.RATTLING_DEATH_SPIT, RattlingDeathSpitModel::createBodyLayer)
        registerEntityRenderer(CustomEntities.RATTLING_DEATH_SPIT, ::RattlingDeathSpitRenderer)

        registerEntityRenderer(CustomEntities.SCARRED_ONE) { state -> ScarredOneRenderer<ScarredOneRenderState>(state) }

        ModelLayerRegistry.registerModelLayer(
            DefaultPortalEntityModel.PORTAL,
            DefaultPortalEntityModel::getTexturedModelData
        )
        ModelLayerRegistry.registerModelLayer(
            LegacyPortalEntityModel.PORTAL,
            LegacyPortalEntityModel::getTexturedModelData
        )
        registerEntityRenderer(CustomEntities.PORTAL, ::PortalRenderer)

        registerEntityRenderer(CustomEntities.BLOCK_DEBRIS, ::BlockDebrisRenderer)
    }

    private fun <T : Entity> registerEntityRenderer(type: EntityType<T>, provider: EntityRendererProvider<T>) {
        val id = requireNotNull(BuiltInRegistries.ENTITY_TYPE.getKey(type))
        Registry.register(
            BuiltInClientRegistries.ENTITY_RENDERER,
            ResourceKey.create(ClientRegistries.ENTITY_RENDERER, id),
            provider,
        )
    }
}
