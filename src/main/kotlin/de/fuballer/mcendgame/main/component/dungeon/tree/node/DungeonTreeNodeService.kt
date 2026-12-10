package de.fuballer.mcendgame.main.component.dungeon.tree.node

import de.fuballer.mcendgame.main.component.custom_attribute.data.*
import de.fuballer.mcendgame.main.component.custom_attribute.types.CustomAttributeTypes
import de.fuballer.mcendgame.main.component.custom_attribute.types.VanillaAttributeTypes
import de.fuballer.mcendgame.main.component.dungeon.enemy.EnemyGenerationService
import de.fuballer.mcendgame.main.component.dungeon.generation.data.SpawnPosition
import de.fuballer.mcendgame.main.component.dungeon.generation.encounter.EncounterType
import de.fuballer.mcendgame.main.component.dungeon.generation.encounter.encounters.scarred_one.ScarredOneEffectTargetGroup
import de.fuballer.mcendgame.main.component.dungeon.generation.encounter.encounters.scarred_one.ScarredOneEncounterService
import de.fuballer.mcendgame.main.component.dungeon.generation.encounter.messaging.ScarredOneEncounterProbabilityCommand
import de.fuballer.mcendgame.main.component.dungeon.generation.encounter.messaging.TotemEncounterProbabilityCommand
import de.fuballer.mcendgame.main.component.entity.custom.entities.bandit.BanditEntity
import de.fuballer.mcendgame.main.messaging.dungeon.*
import de.fuballer.mcendgame.main.messaging.scarred_one.CollectScarredOneEffectCountCommand
import de.fuballer.mcendgame.main.messaging.totem_encounter.TotemEncounterPreparationCommand
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.getSpawnedByEncounterType
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.isDungeonBoss
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.isElite
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.isLootGoblin
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.addCustomAttribute
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonLevel
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonTree
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonType
import de.fuballer.mcendgame.main.util.random.RandomUtil
import de.maucon.mauconframework.command.CommandHandler
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.event.EventSubscriber
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.LivingEntity
import java.util.function.Predicate
import kotlin.random.Random

@Injectable
class DungeonTreeNodeService(
    private val scarredOneEncounterService: ScarredOneEncounterService,
    private val enemyGenerationService: EnemyGenerationService,
) {
    private val allies = ScarredOneEffectTargetGroup.ALLIES.predicate
    private val enemies = ScarredOneEffectTargetGroup.ENEMIES.predicate
    private val bandits: Predicate<LivingEntity> = { it is BanditEntity }

    // ---------- loot ----------

    @CommandHandler(priority = 1) // before SigilService, because SigilService uses .getTotalMultiplier()
    fun onDungeonBossCrystalDrop(cmd: DungeonBossCrystalDropCommand) {
        val tree = cmd.dungeonTree
        tree.ifActive(DungeonTreeNodeTemplates.BossCrystals) {
            cmd.increasedCrystals.add(it * DungeonTreeNodeTemplates.BossCrystals.INCREASED_BOSS_CRYSTALS)
        }
        tree.ifActive(DungeonTreeNodeTemplates.DuplicateBossCrystals) {
            cmd.duplicateProbability += it * DungeonTreeNodeTemplates.DuplicateBossCrystals.DUPLICATE_BOSS_CRYSTALS_PROBABILITY
        }
    }

    @CommandHandler(priority = 1)
    fun onBanditCrystalDrop(cmd: BanditCrystalDropCommand) {
        val tree = cmd.dungeonTree
        tree.ifActive(DungeonTreeNodeTemplates.RuthlessOutlaws) {
            cmd.duplicateProbability += it * DungeonTreeNodeTemplates.RuthlessOutlaws.DUPLICATE_BANDIT_CRYSTALS_PROBABILITY
        }
    }

    @CommandHandler
    fun onDungeonEnemyDropEquipment(cmd: DungeonEnemyDropEquipmentCommand) {
        val tree = cmd.dungeonTree
        tree.ifActive(DungeonTreeNodeTemplates.IncreasedEquipmentDropRate) {
            cmd.increased.add(it * DungeonTreeNodeTemplates.IncreasedEquipmentDropRate.INCREASED_EQUIPMENT_DROP_RATE)
        }
        tree.ifActive(DungeonTreeNodeTemplates.FortunesEcho) {
            cmd.duplicateNormalProbability += it * DungeonTreeNodeTemplates.FortunesEcho.DUPLICATE_DROPPED_EQUIPMENT_PROBABILITY
        }

        if (cmd.entity.getSpawnedByEncounterType() != EncounterType.TOTEM) return
        tree.ifActive(DungeonTreeNodeTemplates.TotemIncreasedEquipmentDropRate) {
            cmd.increased.add(it * DungeonTreeNodeTemplates.TotemIncreasedEquipmentDropRate.INCREASED_EQUIPMENT_DROP_RATE_TOTEM_ENEMIES)
        }
    }

    @CommandHandler
    fun increaseBossUniqueProbability(cmd: DungeonBossUniqueDropCommand) {
        cmd.dungeonTree.ifActive(DungeonTreeNodeTemplates.RemnantsOfPower) {
            cmd.increased.add(it * DungeonTreeNodeTemplates.RemnantsOfPower.INCREASED_BOSS_UNIQUE_PROBABILITY)
        }
    }

    @CommandHandler
    fun increaseSigilProbability(cmd: DropSigilCommand) {
        cmd.dungeonTree.ifActive(DungeonTreeNodeTemplates.WorthyChallenger) {
            cmd.increased.add(it * DungeonTreeNodeTemplates.WorthyChallenger.INCREASED_BOSS_SIGIL_PROBABILITY)
        }
    }

    // ---------- generation ----------

    @CommandHandler
    fun upgradeBaseMaterial(cmd: DungeonGenerateEnemiesCommand) {
        val tree = cmd.dungeonTree
        tree.ifActive(DungeonTreeNodeTemplates.BlessedArmaments) {
            cmd.upgradeBaseMaterialProbability += it * DungeonTreeNodeTemplates.BlessedArmaments.EQUIPMENT_MATERIAL_UPGRADE_PROBABILITY
        }
    }

    @CommandHandler
    fun addBossCount(cmd: DungeonGenerateCommand) {
        cmd.bossCount += cmd.dungeonTree.count(DungeonTreeNodeTemplates.GreaterOpposition)
    }

    @CommandHandler
    fun increaseUniqueEquipmentProbability(cmd: DungeonGenerateEnemiesCommand) {
        cmd.dungeonTree.ifActive(DungeonTreeNodeTemplates.FabledGear) {
            cmd.increasedUniqueEquipmentProbability.add(it * DungeonTreeNodeTemplates.FabledGear.INCREASED_UNIQUE_EQUIPMENT_PROBABILITY)
        }
    }

    @CommandHandler
    fun addEnemies(cmd: DungeonGenerateEnemiesCommand) {
        val tree = cmd.dungeonTree

        tree.ifActive(DungeonTreeNodeTemplates.GrowingHorde) {
            val additional = (cmd.spawnPositions.size * it * DungeonTreeNodeTemplates.GrowingHorde.INCREASED_ENEMIES).toInt()
            val shuffled = cmd.spawnPositions.shuffled()
            cmd.spawnPositions.addAll(List(additional) { index -> shuffled[index % shuffled.size] })
        }

        if (cmd.isEncounter()) return

        tree.ifActive(DungeonTreeNodeTemplates.AdditionalElite) {
            val eliteCount = RandomUtil.countSuccesses(it, DungeonTreeNodeTemplates.AdditionalElite.ADDITIONAL_ELITE_PROBABILITY)
            cmd.eliteSpawnPositions.addAll(cmd.spawnPositions.shuffled().take(eliteCount))
        }
        tree.ifActive(DungeonTreeNodeTemplates.AdditionalLootGoblin) {
            val goblinCount = RandomUtil.countSuccesses(it, DungeonTreeNodeTemplates.AdditionalLootGoblin.ADDITIONAL_LOOT_GOBLIN_PROBABILITY)
            cmd.lootGoblinSpawnPositions.addAll(cmd.spawnPositions.shuffled().take(goblinCount))
        }
    }

    @CommandHandler
    fun addBandits(cmd: DungeonGenerateBanditsCommand) {
        if (cmd.isEncounter()) return
        cmd.dungeonTree.ifActive(DungeonTreeNodeTemplates.AdditionalBandit) {
            cmd.addBandits(RandomUtil.countSuccesses(it, DungeonTreeNodeTemplates.AdditionalBandit.ADDITIONAL_BANDIT_PROBABILITY))
        }
    }

    // ---------- elites ----------

    @EventSubscriber(sync = true)
    fun spawnEliteOnEliteDeath(event: DungeonEnemyDeathEvent) {
        if (event.isClient) return
        val enemy = event.enemyEntity
        if (!enemy.isElite()) return

        val level = event.world as ServerLevel
        val tree = level.getDungeonTree()
        tree.ifActive(DungeonTreeNodeTemplates.EndlessEvil) { count ->
            if (Random.nextDouble() > count * DungeonTreeNodeTemplates.EndlessEvil.ELITE_SPAWN_ELITE_ON_DEATH_PROBABILITY) return@ifActive

            val dungeonType = level.getDungeonType()
            val spawnPositions = listOf(SpawnPosition(BlockPos.containing(enemy.position())))
            enemyGenerationService.generate(
                level,
                true,
                level.getDungeonLevel(),
                dungeonType.getEntityTypes(),
                dungeonType.applyMisc,
                spawnPositions,
                EncounterType.ENDLESS_EVIL,
            ).forEach { it.snapTo(enemy.position(), enemy.yRot, 0F) }
        }
    }

    @CommandHandler
    fun setEndlessEvilEliteType(cmd: DungeonGenerateEnemiesCommand) {
        if (cmd.encounterType != EncounterType.ENDLESS_EVIL) return
        cmd.eliteSpawnPositions.addAll(cmd.spawnPositions)
        cmd.spawnPositions.clear()
    }

    // ---------- totem encounter ----------

    @CommandHandler
    fun increaseTotemEncounterProbability(cmd: TotemEncounterProbabilityCommand) {
        cmd.dungeonTree.ifActive(DungeonTreeNodeTemplates.IncreasedTotemProbability) {
            cmd.increased.add(it * DungeonTreeNodeTemplates.IncreasedTotemProbability.INCREASED_TOTEM_PROBABILITY)
        }
    }

    @CommandHandler
    fun addTotemEncounterEnemies(cmd: TotemEncounterPreparationCommand) {
        val tree = cmd.dungeonTree
        cmd.enemyCount += tree.count(DungeonTreeNodeTemplates.AdditionalTotemEnemy) + tree.count(DungeonTreeNodeTemplates.TotemGuard) + tree.count(DungeonTreeNodeTemplates.TotemThief)

        val luckyCount = tree.count(DungeonTreeNodeTemplates.ExaltedTotem)
        if (Random.nextDouble() > luckyCount * DungeonTreeNodeTemplates.ExaltedTotem.EXALTED_TOTEM_PROBABILITY) return
        cmd.enemyCount += DungeonTreeNodeTemplates.ExaltedTotem.EXALTED_TOTEM_ENEMY_COUNT
        cmd.isLucky = true
    }

    @CommandHandler
    fun setTotemEnemySpecialTypes(cmd: DungeonGenerateEnemiesCommand) {
        if (cmd.encounterType != EncounterType.TOTEM) return

        repeat(cmd.dungeonTree.count(DungeonTreeNodeTemplates.TotemGuard)) {
            cmd.eliteSpawnPositions.add(cmd.spawnPositions.removeFirstOrNull() ?: return@repeat)
        }
        repeat(cmd.dungeonTree.count(DungeonTreeNodeTemplates.TotemThief)) {
            cmd.lootGoblinSpawnPositions.add(cmd.spawnPositions.removeFirstOrNull() ?: return@repeat)
        }
    }

    // ---------- scarred one ----------

    @CommandHandler
    fun increaseScarredOneEncounterProbability(cmd: ScarredOneEncounterProbabilityCommand) {
        cmd.dungeonTree.ifActive(DungeonTreeNodeTemplates.IncreasedScarredOneProbability) {
            cmd.increased.add(it * DungeonTreeNodeTemplates.IncreasedScarredOneProbability.INCREASED_SCARRED_ONE_PROBABILITY)
        }
    }

    @CommandHandler(priority = 1) // before multipliers (ie AspectOfDualityService)
    fun addScarredOnePositiveEffects(cmd: CollectScarredOneEffectCountCommand) {
        cmd.dungeonTree.ifActive(DungeonTreeNodeTemplates.SweetenedDeal) {
            cmd.positive += it * DungeonTreeNodeTemplates.SweetenedDeal.ADDITIONAL_POSITIVE_PACT_EFFECTS
        }
    }

    @EventSubscriber(sync = true)
    fun freeScarredOne(event: DungeonEnemyDeathEvent) {
        if (event.isClient) return
        if (event.enemyEntity !is BanditEntity) return

        val level = event.world as ServerLevel
        val tree = level.getDungeonTree()
        tree.ifActive(DungeonTreeNodeTemplates.CaptivesGratitude) {
            if (Random.nextDouble() > it * DungeonTreeNodeTemplates.CaptivesGratitude.BANDIT_SPAWN_SCARRED_ONE_ON_DEATH_PROBABILITY) return@ifActive

            val entity = scarredOneEncounterService.spawnScarredOne(level, event.enemyEntity.position())
            level.playSound(entity, entity.blockPosition(), SoundEvents.VILLAGER_CELEBRATE, SoundSource.NEUTRAL, 1F, 0.75F + 0.15F * Random.nextFloat())
        }
    }

    // ---------- ally buffs ----------

    @EventSubscriber(sync = true)
    fun applyAllyBuffs(event: DungeonGeneratedEvent) {
        val world = event.dungeonWorld
        val tree = world.getDungeonTree()

        val mightCount = tree.count(DungeonTreeNodeTemplates.ProfaneMight)
        if (mightCount > 0) {
            val moreDamage = DoubleRoll(DoubleBounds(DungeonTreeNodeTemplates.ProfaneMight.ALLIES_MORE_DAMAGE))
            repeat(mightCount) {
                world.addCustomAttribute(CustomAttribute(CustomAttributeTypes.MORE_DAMAGE, roll = moreDamage), allies)
            }
        }

        val resolveCount = tree.count(DungeonTreeNodeTemplates.ProfaneResolve)
        if (resolveCount > 0) {
            val moreDamageTaken = DoubleRoll(DoubleBounds(-DungeonTreeNodeTemplates.ProfaneResolve.ALLIES_LESS_DAMAGE_TAKEN))
            repeat(resolveCount) {
                world.addCustomAttribute(CustomAttribute(CustomAttributeTypes.MORE_DAMAGE_TAKEN, roll = moreDamageTaken), allies)
            }
        }
    }

    @EventSubscriber(sync = true)
    fun applyBuffsOnSpecialEnemyKilled(event: DungeonEnemyDeathEvent) {
        if (event.isClient) return
        val level = event.world as ServerLevel
        val tree = level.getDungeonTree()
        val enemy = event.enemyEntity

        tree.ifActive(DungeonTreeNodeTemplates.Rampage) { rampage ->
            if (enemy is BanditEntity) {
                val roll = DoubleRoll(DoubleBounds(rampage * DungeonTreeNodeTemplates.Rampage.INC_DAMAGE_ON_BANDIT_KILLED))
                level.addCustomAttribute(CustomAttribute(CustomAttributeTypes.INCREASED_DAMAGE, roll = roll), allies)
            }
            if (enemy.isElite()) {
                val roll = DoubleRoll(DoubleBounds(rampage * DungeonTreeNodeTemplates.Rampage.INC_MOVEMENT_SPEED_ON_ELITE_KILLED))
                level.addCustomAttribute(CustomAttribute(VanillaAttributeTypes.INCREASED_MOVEMENT_SPEED, roll = roll), allies)
            }
            if (enemy.isDungeonBoss()) {
                val roll = DoubleRoll(DoubleBounds(-DungeonTreeNodeTemplates.Rampage.LESS_DAMAGE_TAKEN_ON_BOSS_KILLED))
                repeat(rampage) {
                    level.addCustomAttribute(CustomAttribute(CustomAttributeTypes.MORE_DAMAGE_TAKEN, roll = roll), allies)
                }
            }
        }

        if (!enemy.isLootGoblin()) return
        tree.ifActive(DungeonTreeNodeTemplates.LegacyOfGreed) {
            val roll = IntRoll(IntBounds(it * DungeonTreeNodeTemplates.LegacyOfGreed.MAGIC_FIND_ON_LOOT_GOBLIN_KILLED))
            level.addCustomAttribute(CustomAttribute(CustomAttributeTypes.MAGIC_FIND, roll = roll), allies)
        }
    }

    // ---------- enemy buffs ----------

    @EventSubscriber(sync = true)
    fun applyEnemyBuffs(event: DungeonGeneratedEvent) {
        val world = event.dungeonWorld
        val tree = world.getDungeonTree()

        val count = tree.count(DungeonTreeNodeTemplates.RuthlessOutlaws)
        if (count > 0) {
            val moreDamage = DoubleRoll(DoubleBounds(DungeonTreeNodeTemplates.RuthlessOutlaws.BANDIT_MORE_DAMAGE))
            val moreDamageTaken = DoubleRoll(DoubleBounds(-DungeonTreeNodeTemplates.RuthlessOutlaws.BANDIT_LESS_DAMAGE_TAKEN))
            repeat(count) {
                world.addCustomAttribute(CustomAttribute(CustomAttributeTypes.MORE_DAMAGE, roll = moreDamage), bandits)
                world.addCustomAttribute(CustomAttribute(CustomAttributeTypes.MORE_DAMAGE_TAKEN, roll = moreDamageTaken), bandits)
            }
        }
    }

    @CommandHandler
    fun applyBossKillEnhance(cmd: EnhanceDungeonOnBossDeathCommand) {
        val tree = cmd.dungeonTree
        tree.ifActive(DungeonTreeNodeTemplates.UnleashedPower) {
            cmd.affected = enemies
        }
    }

    @CommandHandler
    fun changeEnhanceMessage(cmd: DungeonBossKilledMessageCommand) {
        val tree = cmd.dungeonTree
        tree.ifActive(DungeonTreeNodeTemplates.UnleashedPower) {
            cmd.message = DungeonTreeNodeTemplates.UnleashedPower.ENHANCES_ENEMIES_MESSAGE
        }
    }

    @CommandHandler
    fun setBossEliteProbability(cmd: DungeonBossGenerateCommand) {
        val tree = cmd.dungeonTree
        tree.ifActive(DungeonTreeNodeTemplates.BiggerThreats) {
            cmd.eliteProbability += it * DungeonTreeNodeTemplates.BiggerThreats.BOSS_ELITE_PROBABILITY
        }
    }
}