package de.fuballer.mcendgame.main.component.advancement

import de.fuballer.mcendgame.main.component.dungeon.type.DungeonType
import de.fuballer.mcendgame.main.component.entity.custom.entities.bandit.BanditEntity
import de.fuballer.mcendgame.main.component.item.custom.crystal.item.CorruptionCrystalItem
import de.fuballer.mcendgame.main.messaging.crystals.CrystalForgeUsedEvent
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonBossDeathEvent
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonCompletedEvent
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonEnemyDeathEvent
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonGeneratingEvent
import de.fuballer.mcendgame.main.messaging.misc.DemonicCrucibleUsedEvent
import de.fuballer.mcendgame.main.messaging.misc.PlayerAfterDimensionChangeEvent
import de.fuballer.mcendgame.main.messaging.scarred_one.ScarredOneDespawnEvent
import de.fuballer.mcendgame.main.messaging.totem_encounter.TotemEncounterActivatedEvent
import de.fuballer.mcendgame.main.util.extension.WorldExtension.isDungeonWorld
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.isElite
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.isLootGoblin
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonLevel
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonType
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.isTrainingDungeon
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.event.EventSubscriber
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.level.ServerPlayer

@Injectable
class AdvancementService {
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
    }

    @EventSubscriber(sync = true)
    fun on(event: DungeonBossDeathEvent) {
        if (event.isClient) return
        val player = event.killer as? ServerPlayer ?: return

        val bossId = BuiltInRegistries.ENTITY_TYPE.getKey(event.bossEntity.type).toString()
        player.trigger(AdvancementEvent.BOSS_KILLED, detail = bossId)
    }

    @EventSubscriber(sync = true)
    fun on(event: DungeonCompletedEvent) {
        if (event.isClient) return

        val dungeonLevel = event.dungeonWorld.getDungeonLevel()
        event.players.filterIsInstance<ServerPlayer>().forEach {
            it.trigger(AdvancementEvent.DUNGEON_COMPLETED, value = dungeonLevel)
        }
    }

    @EventSubscriber(sync = true)
    fun on(event: DungeonEnemyDeathEvent) {
        if (event.isClient) return
        val player = event.killer as? ServerPlayer ?: return

        val enemy = event.enemyEntity
        if (enemy.isElite()) player.trigger(AdvancementEvent.ELITE_KILLED)
        if (enemy.isLootGoblin()) player.trigger(AdvancementEvent.LOOT_GOBLIN_KILLED)
        if (enemy is BanditEntity) player.trigger(AdvancementEvent.BANDIT_KILLED, detail = enemy.getBanditType().name.lowercase())

        player.awardNextKillCriterion()
    }

    @EventSubscriber(sync = true)
    fun on(event: CrystalForgeUsedEvent) {
        val player = event.player as? ServerPlayer ?: return

        player.trigger(AdvancementEvent.CRYSTAL_FORGED)

        if (event.crystal is CorruptionCrystalItem) {
            player.trigger(AdvancementEvent.ITEM_CORRUPTED)
        }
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

    private fun ServerPlayer.trigger(event: AdvancementEvent, detail: String = "", value: Int = 0) =
        AdvancementCriteria.trigger(this, event, detail, value)

    private fun ServerPlayer.awardNextKillCriterion() {
        val holder = level().server.advancements.get(IdentifierUtil.default("kill_100_enemies")) ?: return
        val next = advancements.getOrStartProgress(holder).remainingCriteria.firstOrNull() ?: return
        advancements.award(holder, next)
    }
}