package de.fuballer.mcendgame.main.component.dungeon.enemy

import de.fuballer.mcendgame.main.component.custom_attribute.CustomAttributesExtensions.addCustomAttribute
import de.fuballer.mcendgame.main.component.dungeon.enemy.equipment.EquipmentGenerationService
import de.fuballer.mcendgame.main.component.dungeon.enemy.potion_effect.PotionEffectService
import de.fuballer.mcendgame.main.component.dungeon.generation.data.SpawnPosition
import de.fuballer.mcendgame.main.component.dungeon.generation.encounter.EncounterType
import de.fuballer.mcendgame.main.component.entity.EnemyEquipmentClass
import de.fuballer.mcendgame.main.component.entity.EntityTypeStats
import de.fuballer.mcendgame.main.component.entity.custom.CustomEntities
import de.fuballer.mcendgame.main.component.entity.custom.entities.bandit.BanditEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.bandit.BanditType
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonEnemiesGeneratedCommand
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonGenerateBanditsCommand
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonGenerateEnemiesCommand
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.setDungeonEnemy
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.setElite
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.setLootGoblin
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.setSpawnedByEncounter
import de.fuballer.mcendgame.main.util.minecraft.EntityUtil
import de.fuballer.mcendgame.main.util.random.RandomOption
import de.fuballer.mcendgame.main.util.random.RandomUtil
import de.maucon.mauconframework.command.CommandGateway
import de.maucon.mauconframework.di.annotation.Injectable
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.EntitySpawnReason
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.attributes.Attributes
import kotlin.random.Random

@Injectable
class EnemyGenerationService(
    private val equipmentGenerationService: EquipmentGenerationService,
    private val potionEffectService: PotionEffectService,
) {
    fun generate(
        dungeonWorld: ServerLevel,
        seedFirstTime: Boolean,
        level: Int,
        enemyTypes: List<RandomOption<EntityTypeStats>>,
        applyMisc: (List<LivingEntity>) -> Unit,
        spawnPositions: List<SpawnPosition>,
        encounterType: EncounterType = EncounterType.NONE,
    ): List<LivingEntity> {
        if (enemyTypes.isEmpty()) return emptyList()

        val random = Random
        val generateDungeonEnemiesCommand = DungeonGenerateEnemiesCommand.of(dungeonWorld, spawnPositions.toMutableList(), encounterType)
        val cmd = CommandGateway.apply(generateDungeonEnemiesCommand)

        val entities = cmd.spawnPositions.map {
            spawnEnemy(
                dungeonWorld,
                seedFirstTime,
                level,
                enemyTypes,
                it,
                random,
                cmd,
            )
        }.toMutableList()

        if (!cmd.specialEnemiesDisabled) entities.addAll(
            generateSpecialEnemies(
                dungeonWorld,
                seedFirstTime,
                level,
                enemyTypes,
                spawnPositions,
                cmd,
                random,
            )
        )

        if (encounterType != EncounterType.NONE) entities.forEach { it.setSpawnedByEncounter(encounterType) }

        applyMisc(entities)

        val command = DungeonEnemiesGeneratedCommand.of(dungeonWorld, entities)
        CommandGateway.apply(command)

        return entities
    }

    private fun generateSpecialEnemies(
        dungeonWorld: ServerLevel,
        seedFirstTime: Boolean,
        level: Int,
        enemyTypes: List<RandomOption<EntityTypeStats>>,
        spawnPositions: List<SpawnPosition>,
        cmd: DungeonGenerateEnemiesCommand,
        random: Random,
    ): Iterable<LivingEntity> {
        val specialEnemies = cmd.eliteSpawnPositions.map {
            spawnEnemy(
                dungeonWorld,
                seedFirstTime,
                level,
                enemyTypes,
                it,
                random,
                cmd,
                isForcedElite = true,
            )
        }.toMutableList()

        specialEnemies.addAll(cmd.lootGoblinSpawnPositions.map {
            spawnEnemy(
                dungeonWorld,
                seedFirstTime,
                level,
                enemyTypes,
                it,
                random,
                cmd,
                isForcedLootGoblin = true,
            )
        })

        specialEnemies.addAll(
            spawnBandits(
                dungeonWorld,
                seedFirstTime,
                cmd.encounterType,
                level,
                spawnPositions,
                random,
            )
        )


        return specialEnemies
    }

    private fun spawnEnemy(
        dungeonWorld: ServerLevel,
        seedFirstTime: Boolean,
        level: Int,
        types: List<RandomOption<EntityTypeStats>>,
        location: SpawnPosition,
        random: Random,
        generateEnemiesCommand: DungeonGenerateEnemiesCommand,
        isForcedElite: Boolean = false,
        isForcedLootGoblin: Boolean = false,
    ): LivingEntity {
        val isLootGoblin = !generateEnemiesCommand.specialEnemiesDisabled
                && (isForcedLootGoblin || (seedFirstTime && EnemyGenerationSettings.randomLootGoblin(random)))

        val validTypes = if (!isLootGoblin) types else types.filter { it.option.equipmentClass.isNot(EnemyEquipmentClass.NO_ARMOR) }
        val type = RandomUtil.pickOne(validTypes, random).option
        val enemyEntity = EntityUtil.spawnEntityWithStats(dungeonWorld, type, location)

        enemyEntity.setDungeonEnemy()
        enemyEntity.setPersistenceRequired()

        if (isLootGoblin) enemyEntity.setLootGoblin()

        val isElite = !generateEnemiesCommand.specialEnemiesDisabled
                && (isForcedElite || (seedFirstTime && EnemyGenerationSettings.randomElite(random)))
        if (isElite) {
            enemyEntity.setElite()
            applyEliteEffects(enemyEntity)
        }

        setScale(enemyEntity, type, isElite, random)

        equipmentGenerationService.generate(
            enemyEntity,
            type.equipmentClass,
            level,
            dungeonWorld.server,
            isLootGoblin,
            random,
            generateEnemiesCommand,
        )

        if (type.canHaveEffects) potionEffectService.addEffects(enemyEntity, level, type.canBeInvisible, random)

        enemyEntity.heal(1000F)

        return enemyEntity
    }

    private fun applyEliteEffects(entity: Mob): Boolean {
        val healthAttributeInstance = entity.getAttribute(Attributes.MAX_HEALTH)
        val newMaxHealth = healthAttributeInstance?.baseValue!! * EnemyGenerationSettings.ELITE_HEALTH_FACTOR
        healthAttributeInstance.baseValue = newMaxHealth

        entity.addEffect(EnemyGenerationSettings.getEliteStatusEffect())

        return true
    }

    private fun setScale(
        entity: Mob,
        type: EntityTypeStats,
        isElite: Boolean,
        random: Random,
    ) {
        val scale = if (isElite) EnemyGenerationSettings.ELITE_SCALE else type.getRandomScale(random)
        entity.getAttribute(Attributes.SCALE)?.baseValue = scale
    }

    private fun spawnBandits(
        dungeonWorld: ServerLevel,
        seedFirstTime: Boolean,
        encounterType: EncounterType,
        level: Int,
        spawnPositions: List<SpawnPosition>,
        random: Random,
    ): Iterable<BanditEntity> {
        val generateBanditsCommand = DungeonGenerateBanditsCommand(dungeonWorld, spawnPositions.toMutableList(), encounterType)
        if (seedFirstTime && encounterType == EncounterType.NONE) generateBanditsCommand.addBandits(EnemyGenerationSettings.randomBanditCount(level, random))
        val cmd = CommandGateway.apply(generateBanditsCommand)

        return if (cmd.pairs) cmd.chosenSpawnPositions.flatMap { spawnBanditPair(dungeonWorld, it, level, random) }
        else cmd.chosenSpawnPositions.map { spawnBandit(dungeonWorld, it, level, random) }
    }

    private fun spawnBandit(
        dungeonWorld: ServerLevel,
        location: SpawnPosition,
        level: Int,
        random: Random,
    ): BanditEntity {
        val bandit = CustomEntities.BANDIT.spawn(dungeonWorld, location.blockPos(), EntitySpawnReason.STRUCTURE)
            ?: throw Exception("Couldn't spawn bandit, in world: $dungeonWorld")
        bandit.snapTo(
            location.pos.x + 0.5,
            location.pos.y.toDouble(),
            location.pos.z + 0.5,
            location.rot.toFloat(),
            0F,
        )

        bandit.setDungeonEnemy()
        bandit.setPersistenceRequired()

        val banditType = BanditType.entries.random(random)
        bandit.setBanditType(banditType)

        equipmentGenerationService.setBanditEquipment(bandit, banditType, level, dungeonWorld.server, random)

        banditType.dungeonBalanceAttributes().forEach { attribute ->
            bandit.addCustomAttribute(attribute)
        }

        bandit.heal(1000F)
        return bandit
    }

    private fun spawnBanditPair(
        dungeonWorld: ServerLevel,
        location: SpawnPosition,
        level: Int,
        random: Random,
    ): Iterable<BanditEntity> {
        val bandit1 = spawnBandit(dungeonWorld, location, level, random)
        val bandit2 = spawnBandit(dungeonWorld, location, level, random)

        bandit1.setPartner(bandit2)
        bandit2.setPartner(bandit1)

        return listOf(bandit1, bandit2)
    }
}