package de.fuballer.mcendgame.main.component.advancement

import de.fuballer.mcendgame.main.component.block.blocks.demonic_crucible.DemonicCrucibleUsedEvent
import de.fuballer.mcendgame.main.component.dungeon.completion.DungeonCompletedEvent
import de.fuballer.mcendgame.main.component.dungeon.type.DungeonType
import de.fuballer.mcendgame.main.component.entity.custom.entities.bandit.BanditEntity
import de.fuballer.mcendgame.main.component.entity.custom.entities.scarred_one.ScarredOneDespawnEvent
import de.fuballer.mcendgame.main.messaging.crystals.CrystalForgeUsedEvent
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonBossDeathEvent
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonEnemyDeathEvent
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonGeneratingEvent
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonLevelChangedEvent
import de.fuballer.mcendgame.main.messaging.misc.PlayerAfterDimensionChangeEvent
import de.fuballer.mcendgame.main.messaging.totem_encounter.TotemEncounterActivatedEvent
import de.fuballer.mcendgame.main.messaging.totem_encounter.TotemEncounterCompletedEvent
import de.fuballer.mcendgame.main.messaging.totem_encounter.TotemSlottedEvent
import de.fuballer.mcendgame.main.util.extension.WorldExtension.isDungeonWorld
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.isElite
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.isLootGoblin
import de.fuballer.mcendgame.main.util.extension.mixin.PlayerEntityMixinExtension.getDungeonLevel
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonType
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.isTrainingDungeon
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.event.EventSubscriber
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.Vec3

/**
 * Turns existing gameplay events into advancement criteria.
 *
 * Item based advancements ("obtain a crystal", "obtain a unique item", ...) are handled by vanilla
 * `inventory_changed` criteria and item tags in [de.fuballer.mcendgame.main.component.tags.CustomTags],
 * so only events that vanilla cannot observe need to be bridged here.
 */
@Injectable
class AdvancementService {
    companion object {
        private const val TOTEM_COMPLETION_RADIUS = 48.0
    }

    @EventSubscriber(sync = true)
    fun on(event: PlayerAfterDimensionChangeEvent) {
        val player = event.player as? ServerPlayer ?: return
        val world = event.newWorld

        if (event.oldWorld.isDungeonWorld() || !world.isDungeonWorld()) return
        if (world.isTrainingDungeon()) return

        player.trigger(AdvancementEvent.JOIN_DUNGEON, detail = world.getDungeonType().name.lowercase())

        if (world.getDungeonType() == DungeonType.DEMONIC_CRUCIBLE) {
            player.trigger(AdvancementEvent.DEMONIC_CRUCIBLE_JOINED)
        }

        // Also covers players that were already above a level threshold before this datapack existed.
        player.trigger(AdvancementEvent.DUNGEON_LEVEL_REACHED, value = player.getDungeonLevel().highestReached)
    }

    @EventSubscriber(sync = true)
    fun on(event: DungeonBossDeathEvent) {
        if (event.isClient) return
        val player = event.killer as? ServerPlayer ?: return

        val bossId = BuiltInRegistries.ENTITY_TYPE.getKey(event.bossEntity.type).toString()
        player.trigger(AdvancementEvent.BOSS_KILLED, detail = bossId)
    }

    @EventSubscriber(sync = true)
    fun on(event: DungeonEnemyDeathEvent) {
        if (event.isClient) return
        val player = event.killer as? ServerPlayer ?: return

        val enemy = event.enemyEntity
        if (enemy.isElite()) player.trigger(AdvancementEvent.ELITE_KILLED)
        if (enemy.isLootGoblin()) player.trigger(AdvancementEvent.LOOT_GOBLIN_KILLED)
        if (enemy is BanditEntity) player.trigger(AdvancementEvent.BANDIT_KILLED)
    }

    @EventSubscriber(sync = true)
    fun on(event: DungeonCompletedEvent) {
        if (event.isClient) return

        event.players.filterIsInstance<ServerPlayer>()
            .forEach { it.trigger(AdvancementEvent.COMPLETE_DUNGEON) }
    }

    @EventSubscriber(sync = true)
    fun on(event: DungeonLevelChangedEvent) {
        val player = event.player as? ServerPlayer ?: return
        player.trigger(AdvancementEvent.DUNGEON_LEVEL_REACHED, value = event.highestReached)
    }

    @EventSubscriber(sync = true)
    fun on(event: CrystalForgeUsedEvent) {
        (event.player as? ServerPlayer)?.trigger(AdvancementEvent.CRYSTAL_FORGED)
    }

    @EventSubscriber(sync = true)
    fun on(event: DemonicCrucibleUsedEvent) {
        (event.player as? ServerPlayer)?.trigger(AdvancementEvent.DEMONIC_CRUCIBLE_USED)
    }

    @EventSubscriber(sync = true)
    fun on(event: DungeonGeneratingEvent) {
        if (event.affectingAspects.isEmpty()) return
        (event.player as? ServerPlayer)?.trigger(AdvancementEvent.ASPECT_USED)
    }

    @EventSubscriber(sync = true)
    fun on(event: ScarredOneDespawnEvent) {
        if (!event.accepted) return
        event.player.trigger(AdvancementEvent.SCARRED_ONE_DEAL_ACCEPTED)
    }

    @EventSubscriber(sync = true)
    fun on(event: TotemEncounterActivatedEvent) {
        (event.player as? ServerPlayer)?.trigger(AdvancementEvent.TOTEM_ENCOUNTER_STARTED)
    }

    @EventSubscriber(sync = true)
    fun on(event: TotemEncounterCompletedEvent) {
        val center = Vec3.atCenterOf(event.position)

        event.world.players()
            .filter { it.distanceToSqr(center) <= TOTEM_COMPLETION_RADIUS * TOTEM_COMPLETION_RADIUS }
            .forEach { it.trigger(AdvancementEvent.TOTEM_ENCOUNTER_COMPLETED) }
    }

    @EventSubscriber(sync = true)
    fun on(event: TotemSlottedEvent) {
        (event.player as? ServerPlayer)?.trigger(AdvancementEvent.TOTEM_SLOTTED)
    }

    private fun ServerPlayer.trigger(event: AdvancementEvent, detail: String = "", value: Int = 0) =
        McEndgameCriteria.trigger(this, event, detail, value)
}
