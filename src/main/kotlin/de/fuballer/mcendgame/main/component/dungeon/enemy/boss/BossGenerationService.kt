package de.fuballer.mcendgame.main.component.dungeon.enemy.boss

import de.fuballer.mcendgame.main.component.dungeon.enemy.EnemyGenerationService
import de.fuballer.mcendgame.main.component.dungeon.generation.data.SpawnPosition
import de.fuballer.mcendgame.main.component.entity.EntityTypeStats
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonBossGenerateCommand
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonEnemiesGeneratedCommand
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.setDungeonBoss
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.setDungeonBossSpawnPosition
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.setDungeonEnemy
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonTree
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.setTotalBossCount
import de.fuballer.mcendgame.main.util.minecraft.EntityUtil
import de.maucon.mauconframework.command.CommandGateway
import de.maucon.mauconframework.di.annotation.Injectable
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import kotlin.random.Random

@Injectable
class BossGenerationService(
    val enemyGenerationService: EnemyGenerationService,
) {
    fun generate(
        dungeonWorld: ServerLevel,
        types: List<EntityTypeStats>,
        applyMisc: (List<LivingEntity>) -> Unit,
        locations: List<SpawnPosition>,
    ) {
        if (types.isEmpty()) return

        val random = Random
        val cmd = CommandGateway.apply(DungeonBossGenerateCommand(dungeonWorld.getDungeonTree(), random))

        val shuffledTypes = types.shuffled(random)
        val bosses = locations.mapIndexed { index, pos ->
            val type = shuffledTypes[index % shuffledTypes.size]
            spawnBoss(dungeonWorld, type, cmd.eliteProbability, pos, random)
        }

        applyMisc(bosses)

        dungeonWorld.setTotalBossCount(bosses.size)

        val command = DungeonEnemiesGeneratedCommand.of(dungeonWorld, bosses)
        CommandGateway.apply(command)
    }

    private fun spawnBoss(
        dungeonWorld: ServerLevel,
        type: EntityTypeStats,
        eliteProbability: Double,
        spawnPosition: SpawnPosition,
        random: Random,
    ): Mob {
        val bossEntity = EntityUtil.spawnEntityWithStats(dungeonWorld, type, spawnPosition)

        bossEntity.setPersistenceRequired()

        val elite = random.nextDouble() <= eliteProbability
        if (elite) enemyGenerationService.applyEliteEffects(bossEntity)

        enemyGenerationService.setScale(bossEntity, type, elite, random)

        bossEntity.isNoAi = true

        bossEntity.setDungeonEnemy()
        bossEntity.setDungeonBoss()
        bossEntity.setDungeonBossSpawnPosition(spawnPosition)

        bossEntity.health = bossEntity.maxHealth

        return bossEntity
    }
}