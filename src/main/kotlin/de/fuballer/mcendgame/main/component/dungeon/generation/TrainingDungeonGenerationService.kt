package de.fuballer.mcendgame.main.component.dungeon.generation

import de.fuballer.mcendgame.main.component.dungeon.enemy.training.TrainingDummyGenerationService
import de.fuballer.mcendgame.main.component.dungeon.generation.builder.DungeonBuilderService
import de.fuballer.mcendgame.main.component.dungeon.generation.layout.DungeonLayoutType
import de.fuballer.mcendgame.main.component.dungeon.world.DungeonWorldService
import de.fuballer.mcendgame.main.configuration.RuntimeConfig
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonGeneratedEvent
import de.fuballer.mcendgame.main.messaging.dungeon.OpenTrainingDungeonButtonPressedEvent
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.di.annotation.Logging
import de.maucon.mauconframework.event.EventGateway
import de.maucon.mauconframework.event.EventSubscriber
import net.minecraft.core.GlobalPos
import org.slf4j.Logger
import kotlin.random.Random

@Injectable
class TrainingDungeonGenerationService(
    @Logging private val log: Logger,
    private val dungeonWorldService: DungeonWorldService,
    private val dungeonBuilderService: DungeonBuilderService,
    private val trainingDummyGenerationService: TrainingDummyGenerationService,
) {
    @EventSubscriber(sync = true)
    fun on(event: OpenTrainingDungeonButtonPressedEvent) {
        val player = event.player
        log.info("Training dungeon opened by ${player.gameProfile.name}")

        val originWorld = player.level()
        val dungeonDeviceBlockEntity = event.dungeonDeviceBlockEntity
        val dungeonDevicePos = dungeonDeviceBlockEntity.blockPos
        val dungeonDeviceGlobalPos = GlobalPos(originWorld.dimension(), dungeonDevicePos)

        val random = Random.Default

        val mapType = DungeonLayoutType.TRAINING
        val layoutGenerator = mapType.layoutGeneratorProvider()
        val layout = layoutGenerator.generateDungeon(random, 1, 1, 0)

        RuntimeConfig.SERVER.execute {
            val dungeonWorld = dungeonWorldService.createTraining(player, dungeonDeviceGlobalPos)

            dungeonBuilderService.build(dungeonWorld, layout.rooms)
            trainingDummyGenerationService.generate(dungeonWorld, layout.bossSpawnPos) // using same marker as boss for now

            val dungeonGeneratedEvent = DungeonGeneratedEvent(player, originWorld, dungeonWorld, layout.spawnPos, dungeonDevicePos, dungeonDeviceBlockEntity, isTraining = true)
            EventGateway.publish(dungeonGeneratedEvent)
        }
    }
}