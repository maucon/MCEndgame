package de.fuballer.mcendgame.main.component.entity.custom

import de.fuballer.mcendgame.main.component.entity.custom.entities.arachne.ArachneEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.bandit.BanditEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.beakburn.BeakburnEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.beastweaver.BeastweaverEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.beastweaver.beastweaver_vine.BeastweaverVineEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.beastweaver.beastweaver_wolf.BeastweaverWolfEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.block_debris.BlockDebrisEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.bonecrusher.BonecrusherEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.demonkin.thal_veyra.ThalVeyraEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.demonkin.thar_zul.TharZulEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.elf_duelist.ElfDuelistEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.magma_spike.MagmaSpikeEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.rattling_death.RattlingDeathEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.rattling_death.RattlingDeathSpitEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.scarred_one.ScarredOneEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.skeleton_mage.SkeletonMageEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.spell_fireball.SpellFireballEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.spiderling.SpiderlingEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.swamp_golem.SwampGolemEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.training_dummy.TrainingDummyEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.webhook.WebhookEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.webshot.WebshotEntity
import de.fuballer.mcendgame.main.component.portal.PortalEntity
import de.fuballer.mcendgame.main.component.portal.PortalSettings
import de.fuballer.mcendgame.main.util.minecraft.RegistryUtil
import de.maucon.mauconframework.di.annotation.Injectable
import net.minecraft.tags.BlockTags
import net.minecraft.world.entity.Avatar
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.phys.Vec3

@Injectable
object CustomEntities {
    val PORTAL = RegistryUtil.registerEntity(
        CustomEntityIds.PORTAL,
        EntityType.Builder.of(::PortalEntity, MobCategory.MISC)
            .sized(PortalSettings.DEFAULT_HITBOX_WIDTH, PortalSettings.DEFAULT_HITBOX_HEIGHT)
    )
    val SWAMP_GOLEM = RegistryUtil.registerEntity(
        CustomEntityIds.SWAMP_GOLEM,
        EntityType.Builder.of(::SwampGolemEntity, MobCategory.MONSTER)
            .sized(0.8f, 1.95f)
            .eyeHeight(1.65f)
            .passengerAttachments(1.8125f)
            .ridingOffset(-0.7f)
            .clientTrackingRange(8)
            .notInPeaceful()
    )
    val ARACHNE = RegistryUtil.registerEntity(
        CustomEntityIds.ARACHNE,
        EntityType.Builder.of(::ArachneEntity, MobCategory.MONSTER)
            .sized(1.5f, 1.8f)
            .eyeHeight(1.7f)
            .passengerAttachments(1.8125f)
            .ridingOffset(-0.7f)
            .clientTrackingRange(8)
            .notInPeaceful()
    )
    val WEBSHOT = RegistryUtil.registerEntity(
        CustomEntityIds.WEBSHOT,
        EntityType.Builder.of(::WebshotEntity, MobCategory.MISC)
            .sized(0.4f, 0.4f)
    )
    val WEBHOOK = RegistryUtil.registerEntity(
        CustomEntityIds.WEBHOOK,
        EntityType.Builder.of(::WebhookEntity, MobCategory.MISC)
            .sized(0.4f, 0.4f)
            .eyeHeight(0.2f)
    )
    val SPELL_FIREBALL = RegistryUtil.registerEntity(
        CustomEntityIds.SPELL_FIREBALL,
        EntityType.Builder.of(::SpellFireballEntity, MobCategory.MISC)
            .sized(0.4f, 0.4f)
            .eyeHeight(0.2f)
    )
    val BONECRUSHER = RegistryUtil.registerEntity(
        CustomEntityIds.BONECRUSHER,
        EntityType.Builder.of(::BonecrusherEntity, MobCategory.MONSTER)
            .sized(0.7f, 2.99f)
            .eyeHeight(2.85f)
            .clientTrackingRange(8)
            .notInPeaceful()
    )
    val ELF_DUELIST = RegistryUtil.registerEntity(
        CustomEntityIds.ELF_DUELIST,
        EntityType.Builder.of(::ElfDuelistEntity, MobCategory.MONSTER)
            .sized(0.7f, 1.9f)
            .eyeHeight(1.8f)
            .clientTrackingRange(8)
            .notInPeaceful()
    )
    val BEAKBURN = RegistryUtil.registerEntity(
        CustomEntityIds.BEAKBURN,
        EntityType.Builder.of(::BeakburnEntity, MobCategory.MONSTER)
            .sized(1.6f, 2.5f)
            .eyeHeight(2.0f)
            .clientTrackingRange(8)
            .notInPeaceful()
    )
    val SCARRED_ONE = RegistryUtil.registerEntity(
        CustomEntityIds.SCARRED_ONE,
        EntityType.Builder.of(::ScarredOneEntity, MobCategory.MISC)
            .sized(0.6f, 1.95f)
            .clientTrackingRange(10)
    )
    val SPIDERLING = RegistryUtil.registerEntity(
        CustomEntityIds.SPIDERLING,
        EntityType.Builder.of(::SpiderlingEntity, MobCategory.MISC)
            .sized(0.7f, 0.45f)
            .eyeHeight(0.325f)
            .clientTrackingRange(8)
    )
    val TRAINING_DUMMY = RegistryUtil.registerEntity(
        CustomEntityIds.TRAINING_DUMMY,
        EntityType.Builder.of(::TrainingDummyEntity, MobCategory.MISC)
            .sized(0.5F, 1.975F)
            .eyeHeight(1.7775F)
            .clientTrackingRange(10)
    )
    val SKELETON_MAGE = RegistryUtil.registerEntity(
        CustomEntityIds.SKELETON_MAGE,
        EntityType.Builder.of(::SkeletonMageEntity, MobCategory.MONSTER)
            .sized(0.6F, 1.99F)
            .eyeHeight(1.74F)
            .ridingOffset(-0.7F)
            .clientTrackingRange(8)
            .notInPeaceful()
    )
    val BLOCK_DEBRIS = RegistryUtil.registerEntity(
        CustomEntityIds.BLOCK_DEBRIS,
        EntityType.Builder.of(::BlockDebrisEntity, MobCategory.MISC)
            .noLootTable()
            .sized(0.98F, 0.98F)
            .clientTrackingRange(10)
            .updateInterval(20)
    )
    val BEASTWEAVER = RegistryUtil.registerEntity(
        CustomEntityIds.BEASTWEAVER,
        EntityType.Builder.of(::BeastweaverEntity, MobCategory.MONSTER)
            .sized(0.8f, 2.05f)
            .eyeHeight(1.7f)
            .clientTrackingRange(16)
            .notInPeaceful()
    )
    val BEASTWEAVER_WOLF = RegistryUtil.registerEntity(
        CustomEntityIds.BEASTWEAVER_WOLF,
        EntityType.Builder.of(::BeastweaverWolfEntity, MobCategory.CREATURE)
            .sized(0.6F, 0.85F)
            .eyeHeight(0.68F)
            .passengerAttachments(Vec3(0.0, 0.81875, -0.0625))
            .clientTrackingRange(10)
    )
    val BEASTWEAVER_VINE = RegistryUtil.registerEntity(
        CustomEntityIds.BEASTWEAVER_VINE,
        EntityType.Builder.of(::BeastweaverVineEntity, MobCategory.CREATURE)
            .sized(0.4F, 2.5F)
            .eyeHeight(2.0F)
            .clientTrackingRange(10)
    )
    val BANDIT = RegistryUtil.registerEntity(
        CustomEntityIds.BANDIT,
        EntityType.Builder.of(::BanditEntity, MobCategory.MISC)
            .sized(0.6F, 1.8F)
            .eyeHeight(1.62F)
            .vehicleAttachment(Avatar.DEFAULT_VEHICLE_ATTACHMENT)
            .clientTrackingRange(16)
    )
    val THAR_ZUL = RegistryUtil.registerEntity(
        CustomEntityIds.THAR_ZUL,
        EntityType.Builder.of(::TharZulEntity, MobCategory.MONSTER)
            .sized(0.9f, 2.55f)
            .eyeHeight(2.25f)
            .clientTrackingRange(16)
            .notInPeaceful()
            .fireImmune()
    )
    val THAL_VEYRA = RegistryUtil.registerEntity(
        CustomEntityIds.THAL_VEYRA,
        EntityType.Builder.of(::ThalVeyraEntity, MobCategory.MONSTER)
            .sized(0.9f, 2.5f)
            .eyeHeight(2.2f)
            .clientTrackingRange(16)
            .notInPeaceful()
            .fireImmune()
    )
    val MAGMA_SPIKE = RegistryUtil.registerEntity(
        CustomEntityIds.MAGMA_SPIKE,
        EntityType.Builder.of(::MagmaSpikeEntity, MobCategory.MISC)
            .noLootTable()
            .sized(MagmaSpikeEntity.WIDTH, MagmaSpikeEntity.HEIGHT)
            .clientTrackingRange(6)
            .updateInterval(2)
            .dontTrackDeltas()
    )
    val RATTLING_DEATH = RegistryUtil.registerEntity(
        CustomEntityIds.RATTLING_DEATH,
        EntityType.Builder.of(::RattlingDeathEntity, MobCategory.MONSTER)
            .sized(0.9f, 2.8f)
            .eyeHeight(2.45f)
            .clientTrackingRange(16)
            .notInPeaceful()
    )
    val RATTLING_DEATH_SPIT = RegistryUtil.registerEntity(
        CustomEntityIds.RATTLING_DEATH_SPIT,
        EntityType.Builder.of(::RattlingDeathSpitEntity, MobCategory.MISC)
            .noLootTable()
            .fireImmune()
            .immuneTo(BlockTags.WITHER_SKELETON_IMMUNE_TO)
            .sized(0.25f, 0.25f)
            .clientTrackingRange(4)
            .updateInterval(10)
            .dontTrackDeltas()
    )
}