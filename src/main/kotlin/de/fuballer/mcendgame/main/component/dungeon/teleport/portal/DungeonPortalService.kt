package de.fuballer.mcendgame.main.component.dungeon.teleport.portal

import de.fuballer.mcendgame.main.component.block.blocks.dungeon_device.DungeonDeviceBrokenEvent
import de.fuballer.mcendgame.main.component.dungeon.world.DungeonWorldClosedEvent
import de.fuballer.mcendgame.main.component.portal.PortalEntity
import de.fuballer.mcendgame.main.component.portal.Portals
import de.fuballer.mcendgame.main.component.portal.teleport.TeleportLocation
import de.fuballer.mcendgame.main.component.portal.type.DefaultPortalType
import de.fuballer.mcendgame.main.component.portal.type.PortalType
import de.fuballer.mcendgame.main.configuration.RuntimeConfig
import de.fuballer.mcendgame.main.messaging.dungeon.*
import de.fuballer.mcendgame.main.messaging.portal.PortalUsedEvent
import de.fuballer.mcendgame.main.messaging.portal.ResolvePortalTeleportLocationCommand
import de.fuballer.mcendgame.main.util.extension.BlockPosExtension.toVec3d
import de.fuballer.mcendgame.main.util.extension.Vec3iExtension.toCenter
import de.fuballer.mcendgame.main.util.extension.WorldExtension.isDungeonWorld
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.getDungeonBossSpawnPosition
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonAspects
import de.maucon.mauconframework.command.CommandGateway
import de.maucon.mauconframework.command.CommandHandler
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.event.EventSubscriber
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.EntityReference
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.phys.Vec3

@Injectable
class DungeonPortalService(
    private val dungeonPortalRepo: DungeonPortalRepository
) {
    @EventSubscriber(sync = true)
    fun on(event: DungeonGeneratedEvent) {
        val startPos = event.startPos
        val centeredSpawnPos = Vec3.atLowerCornerOf(startPos.pos).add(0.5, 0.0, 0.5)
        val portalType = DefaultPortalType() // TODO get from player

        val deviceCenterPos = event.dungeonDevicePos.toVec3d().add(0.5, 0.0, 0.5)

        val dungeonWorld = event.dungeonWorld
        val leaveLocation = TeleportLocation(event.originWorld, deviceCenterPos.add(0.0, 1.0, 0.0))
        spawnLeavePortal(leaveLocation, centeredSpawnPos, portalType, dungeonWorld)

        val deviceId = event.dungeonDevicePos.hashCode()
        val dungeonTeleportLocation = TeleportLocation(dungeonWorld, centeredSpawnPos, 0f, startPos.rot.toFloat())

        RuntimeConfig.SERVER.execute {
            val portals = createEntryPortals(deviceCenterPos, portalType, event.originWorld, dungeonTeleportLocation)
                .mapNotNull { EntityReference.of(it) }
                .toMutableSet()

            event.dungeonDeviceBlockEntity.setPortals(portals)

            val entity = DungeonPortalEntity(deviceId, dungeonWorld, leaveLocation, portals)
            dungeonPortalRepo.save(entity)
        }
    }

    @EventSubscriber(sync = true)
    fun on(event: OpenDungeonButtonPressedEvent) {
        clearOldPortalsOnOpenDungeon(event.dungeonDeviceBlockEntity)
    }

    @EventSubscriber(sync = true)
    fun on(event: OpenTrainingDungeonButtonPressedEvent) {
        clearOldPortalsOnOpenDungeon(event.dungeonDeviceBlockEntity)
    }

    fun clearOldPortalsOnOpenDungeon(blockEntity: BlockEntity) {
        val id = blockEntity.blockPos.hashCode()
        val entity = dungeonPortalRepo.findById(id) ?: return
        clearPortalsAndDeleteEntity(entity)
    }

    @EventSubscriber(sync = true)
    fun on(event: DungeonBossDeathEvent) {
        if (event.isClient) return

        val world = event.world as ServerLevel
        if (!world.isDungeonWorld()) return

        val command = DungeonBossSpawnPortalCommand(world.getDungeonAspects())
        if (!CommandGateway.apply(command).shouldCreatePortal) return

        val spawnPosition = event.bossEntity.getDungeonBossSpawnPosition()
        val dungeonPortalEntity = dungeonPortalRepo.findByDungeonWorld(world) ?: return

        RuntimeConfig.SERVER.execute {
            Portals.spawn(world, spawnPosition.pos.toCenter(), dungeonPortalEntity.leaveLocation, rotation = spawnPosition.rot.toFloat())
        }
    }

    @EventSubscriber(sync = true)
    fun on(event: DungeonWorldClosedEvent) {
        val entity = dungeonPortalRepo.findByDungeonWorld(event.dungeonWorld) ?: return
        clearPortalsAndDeleteEntity(entity)
    }

    @EventSubscriber(sync = true)
    fun on(event: DungeonDeviceBrokenEvent) {
        val id = event.blockEntity.blockPos.hashCode()
        val entity = dungeonPortalRepo.findById(id) ?: return
        clearPortalsAndDeleteEntity(entity)
    }

    /**
     * Remembers where a player entered a dungeon, so they can leave through the same portal again.
     * Entry portals are single-use, so the portal entity is already gone by the time the player exits.
     */
    @EventSubscriber(sync = true)
    fun on(event: PortalUsedEvent) {
        val dungeonWorld = event.teleportLocation?.world ?: return
        if (!dungeonWorld.isDungeonWorld()) return

        val dungeonPortalEntity = dungeonPortalRepo.findByDungeonWorld(dungeonWorld) ?: return
        val originWorld = event.portal.level() as? ServerLevel ?: return

        dungeonPortalEntity.entryLocations[event.player.uuid] = TeleportLocation(
            originWorld,
            event.portal.position(),
            event.portal.xRot,
            event.portal.yRot,
        )
    }

    /**
     * Sends players leaving a dungeon back to the portal they entered through. Players without a known
     * entry portal keep the fallback destination, which is on top of the dungeon device.
     */
    @CommandHandler
    fun on(cmd: ResolvePortalTeleportLocationCommand) {
        val portalWorld = cmd.portal.level() as? ServerLevel ?: return
        if (!portalWorld.isDungeonWorld()) return

        cmd.teleportLocation = dungeonPortalRepo.findEntryLocation(portalWorld, cmd.player.uuid)
            ?: cmd.teleportLocation
    }

    private fun spawnLeavePortal(
        leaveLocation: TeleportLocation,
        spawnPos: Vec3,
        portalType: PortalType,
        dungeonWorld: ServerLevel
    ) {
        val portalLocation = spawnPos.subtract(0.5, 0.0, 0.0)
        RuntimeConfig.SERVER.execute {
            Portals.spawn(dungeonWorld, portalLocation, leaveLocation, type = portalType, lookAt = spawnPos)
        }
    }

    private fun createEntryPortals(
        devicePos: Vec3,
        portalType: PortalType,
        originWorld: ServerLevel,
        dungeonTeleportLocation: TeleportLocation
    ): MutableList<PortalEntity> {
        val angle = Math.toRadians(360.0 / 6).toFloat()
        var offset = Vec3(3.0, 0.0, 0.0)

        val portals = mutableListOf<PortalEntity>()
        repeat(6) {
            val portalPos = devicePos.add(offset)
            val portal = Portals.spawn(originWorld, portalPos, dungeonTeleportLocation, type = portalType, lookAt = devicePos, singleUse = true)

            portals.add(portal)
            offset = offset.yRot(angle)
        }

        return portals
    }

    private fun clearPortalsAndDeleteEntity(dungeonPortalEntity: DungeonPortalEntity) {
        val world = dungeonPortalEntity.leaveLocation.world

        dungeonPortalEntity.portals.onEach {
            EntityReference.get(it, world, PortalEntity::class.java)?.discard()
        }.clear()

        dungeonPortalRepo.delete(dungeonPortalEntity)
    }
}