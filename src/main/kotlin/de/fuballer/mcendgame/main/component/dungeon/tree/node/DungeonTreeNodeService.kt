package de.fuballer.mcendgame.main.component.dungeon.tree.node

import de.fuballer.mcendgame.main.component.custom_attribute.data.*
import de.fuballer.mcendgame.main.component.custom_attribute.types.CustomAttributeTypes
import de.fuballer.mcendgame.main.component.custom_attribute.types.VanillaAttributeTypes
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
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonTree
import de.maucon.mauconframework.command.CommandHandler
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.event.EventSubscriber
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import kotlin.random.Random

@Injectable
class DungeonTreeNodeService(
    val scarredOneEncounterService: ScarredOneEncounterService,
) {
    @CommandHandler(priority = 1) // before SigilService, because SigilService uses .getTotalMultiplier()
    fun onDungeonBossCrystalDrop(cmd: DungeonBossCrystalDropCommand) {
        val incCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.BossCrystals }
        if (incCount > 0)
            cmd.increasedCrystals.add(incCount * DungeonTreeNodeTemplates.BossCrystals.INCREASED_BOSS_CRYSTALS)

        val duplicateCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.DuplicateBossCrystals }
        if (duplicateCount > 0)
            cmd.duplicateProbability += duplicateCount * DungeonTreeNodeTemplates.DuplicateBossCrystals.DUPLICATE_BOSS_CRYSTALS_PROBABILITY
    }

    @CommandHandler
    fun onDungeonEnemyDropEquipment(cmd: DungeonEnemyDropEquipmentCommand) {
        val incCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.IncreasedEquipmentDropRate }
        if (incCount > 0)
            cmd.increased.add(incCount * DungeonTreeNodeTemplates.IncreasedEquipmentDropRate.INCREASED_EQUIPMENT_DROP_RATE)

        val duplicateCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.FortunesEcho }
        if (duplicateCount > 0)
            cmd.duplicateNormalProbability += duplicateCount * DungeonTreeNodeTemplates.FortunesEcho.DUPLICATE_DROPPED_EQUIPMENT_PROBABILITY

        if (cmd.entity.getSpawnedByEncounterType() != EncounterType.TOTEM) return
        val totemIncCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.TotemIncreasedEquipmentDropRate }
        if (totemIncCount > 0)
            cmd.increased.add(totemIncCount * DungeonTreeNodeTemplates.TotemIncreasedEquipmentDropRate.INCREASED_EQUIPMENT_DROP_RATE_TOTEM_ENEMIES)
    }

    @CommandHandler
    fun increaseBossUniqueProbability(cmd: DungeonBossUniqueDropCommand) {
        val count = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.RemnantsOfPower }
        if (count == 0) return
        cmd.increased.add(count * DungeonTreeNodeTemplates.RemnantsOfPower.INCREASED_BOSS_UNIQUE_PROBABILITY)
    }

    @CommandHandler
    fun increaseUniqueEquipmentProbability(cmd: DungeonGenerateEnemiesCommand) {
        val count = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.FabledGear }
        if (count == 0) return
        cmd.increasedUniqueEquipmentProbability.add(count * DungeonTreeNodeTemplates.FabledGear.INCREASED_UNIQUE_EQUIPMENT_PROBABILITY)
    }

    @CommandHandler
    fun addBossCount(cmd: DungeonGenerateCommand) {
        val count = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.GreaterOpposition }
        cmd.bossCount += count
    }

    @CommandHandler
    fun increaseSigilProbability(cmd: DropSigilCommand) {
        val count = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.WorthyChallenger }
        if (count == 0) return
        cmd.increased.add(count * DungeonTreeNodeTemplates.WorthyChallenger.INCREASED_BOSS_SIGIL_PROBABILITY)
    }

    @CommandHandler
    fun addTotemEncounterEnemies(cmd: TotemEncounterPreparationCommand) {
        val normalCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.AdditionalTotemEnemy }
        cmd.enemyCount += normalCount

        val eliteCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.TotemGuard }
        cmd.enemyCount += eliteCount

        val lootGoblinCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.TotemThief }
        cmd.enemyCount += lootGoblinCount

        val luckyCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.ExaltedTotem }
        if (Random.nextDouble() > luckyCount * DungeonTreeNodeTemplates.ExaltedTotem.EXALTED_TOTEM_PROBABILITY) return
        cmd.enemyCount += DungeonTreeNodeTemplates.ExaltedTotem.EXALTED_TOTEM_ENEMY_COUNT
        cmd.isLucky = true
    }

    @CommandHandler
    fun setTotemEnemySpecialTypes(cmd: DungeonGenerateEnemiesCommand) {
        if (cmd.encounterType != EncounterType.TOTEM) return

        val eliteCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.TotemGuard }
        repeat(eliteCount) {
            val pos = cmd.spawnPositions.removeFirstOrNull() ?: return@repeat
            cmd.eliteSpawnPositions.add(pos)
        }

        val lootGoblinCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.TotemThief }
        repeat(lootGoblinCount) {
            val pos = cmd.spawnPositions.removeFirstOrNull() ?: return@repeat
            cmd.lootGoblinSpawnPositions.add(pos)
        }
    }

    @CommandHandler
    fun increaseTotemEncounterProbability(cmd: TotemEncounterProbabilityCommand) {
        val count = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.IncreasedTotemProbability }
        if (count == 0) return
        cmd.increased.add(count * DungeonTreeNodeTemplates.IncreasedTotemProbability.INCREASED_TOTEM_PROBABILITY)
    }

    @CommandHandler
    fun increaseScarredOneEncounterProbability(cmd: ScarredOneEncounterProbabilityCommand) {
        val count = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.IncreasedScarredOneProbability }
        if (count == 0) return
        cmd.increased.add(count * DungeonTreeNodeTemplates.IncreasedScarredOneProbability.INCREASED_SCARRED_ONE_PROBABILITY)
    }

    @CommandHandler
    fun addEnemies(cmd: DungeonGenerateEnemiesCommand) {
        val increasedEnemiesCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.GrowingHorde }
        if (increasedEnemiesCount > 0) {
            val increasedEnemies = increasedEnemiesCount * DungeonTreeNodeTemplates.GrowingHorde.INCREASED_ENEMIES
            val additionalEnemiesCount = (cmd.spawnPositions.size * increasedEnemies).toInt()

            val shuffledSpawnPositions = cmd.spawnPositions.shuffled()
            val additionalSpawnPositions = List(additionalEnemiesCount) { index -> shuffledSpawnPositions[index % shuffledSpawnPositions.size] }
            cmd.spawnPositions.addAll(additionalSpawnPositions)
        }

        if (cmd.isEncounter()) return

        val eliteProbabilityCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.AdditionalElite }
        if (eliteProbabilityCount > 0) {
            val eliteCount = (1..eliteProbabilityCount).count { Random.nextDouble() <= DungeonTreeNodeTemplates.AdditionalElite.ADDITIONAL_ELITE_PROBABILITY }
            val eliteSpawnPositions = cmd.spawnPositions.shuffled().take(eliteCount)
            cmd.eliteSpawnPositions.addAll(eliteSpawnPositions)
        }

        val lootGoblinProbabilityCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.AdditionalLootGoblin }
        if (lootGoblinProbabilityCount > 0) {
            val lootGoblinCount = (1..lootGoblinProbabilityCount).count { Random.nextDouble() <= DungeonTreeNodeTemplates.AdditionalLootGoblin.ADDITIONAL_LOOT_GOBLIN_PROBABILITY }
            val lootGoblinSpawnPositions = cmd.spawnPositions.shuffled().take(lootGoblinCount)
            cmd.lootGoblinSpawnPositions.addAll(lootGoblinSpawnPositions)
        }
    }

    @CommandHandler
    fun addBandits(cmd: DungeonGenerateBanditsCommand) {
        if (cmd.isEncounter()) return

        val banditProbabilityCount = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.AdditionalBandit }
        if (banditProbabilityCount == 0) return
        val banditCount = (1..banditProbabilityCount).count { Random.nextDouble() <= DungeonTreeNodeTemplates.AdditionalBandit.ADDITIONAL_BANDIT_PROBABILITY }
        cmd.addBandits(banditCount)
    }

    @CommandHandler(priority = 1) // before multipliers (ie AspectOfDualityService)
    fun addScarredOnePositiveEffects(cmd: CollectScarredOneEffectCountCommand) {
        val count = cmd.dungeonTree.activeNodes.count { it.template == DungeonTreeNodeTemplates.SweetenedDeal }
        if (count == 0) return
        cmd.positive += count * DungeonTreeNodeTemplates.SweetenedDeal.ADDITIONAL_POSITIVE_PACT_EFFECTS
    }

    @EventSubscriber(sync = true)
    fun freeScarredOne(event: DungeonEnemyDeathEvent) {
        if (event.isClient) return
        if (event.enemyEntity !is BanditEntity) return

        val serverLevel = event.world as ServerLevel
        val tree = serverLevel.getDungeonTree()
        val count = tree.activeNodes.count { it.template == DungeonTreeNodeTemplates.CaptivesGratitude }
        if (count == 0) return
        val probability = count * DungeonTreeNodeTemplates.CaptivesGratitude.BANDIT_SPAWN_SCARRED_ONE_ON_DEATH_PROBABILITY
        if (Random.nextDouble() > probability) return

        val entity = scarredOneEncounterService.spawnScarredOne(serverLevel, event.enemyEntity.position())
        serverLevel.playSound(entity, entity.blockPosition(), SoundEvents.VILLAGER_CELEBRATE, SoundSource.NEUTRAL, 1F, 0.75F + 0.15F * Random.nextFloat())
    }

    @EventSubscriber(sync = true)
    fun applyAllyBuffs(event: DungeonGeneratedEvent) {
        val world = event.dungeonWorld
        val tree = world.getDungeonTree()

        val mightCount = tree.activeNodes.count { it.template == DungeonTreeNodeTemplates.ProfaneMight }
        val moreDamageRoll = DoubleRoll(DoubleBounds(DungeonTreeNodeTemplates.ProfaneMight.ALLIES_MORE_DAMAGE))
        repeat(mightCount) {
            world.addCustomAttribute(
                CustomAttribute(CustomAttributeTypes.MORE_DAMAGE, roll = moreDamageRoll),
                ScarredOneEffectTargetGroup.ALLIES.predicate,
            )
        }

        val resolveCount = tree.activeNodes.count { it.template == DungeonTreeNodeTemplates.ProfaneResolve }
        val moreDamageTakenRoll = DoubleRoll(DoubleBounds(-DungeonTreeNodeTemplates.ProfaneResolve.ALLIES_LESS_DAMAGE_TAKEN))
        repeat(resolveCount) {
            world.addCustomAttribute(
                CustomAttribute(CustomAttributeTypes.MORE_DAMAGE_TAKEN, roll = moreDamageTakenRoll),
                ScarredOneEffectTargetGroup.ALLIES.predicate,
            )
        }
    }

    @EventSubscriber(sync = true)
    fun applyBuffsOnSpecialEnemyKilled(event: DungeonEnemyDeathEvent) {
        if (event.isClient) return
        val level = event.world as ServerLevel
        val tree = level.getDungeonTree()

        val rampageCount = tree.activeNodes.count { it.template == DungeonTreeNodeTemplates.Rampage }
        if (rampageCount > 0) {
            if (event.enemyEntity is BanditEntity) {
                val incDamageRoll = DoubleRoll(DoubleBounds(rampageCount * DungeonTreeNodeTemplates.Rampage.INC_DAMAGE_ON_BANDIT_KILLED))
                level.addCustomAttribute(
                    CustomAttribute(CustomAttributeTypes.INCREASED_DAMAGE, roll = incDamageRoll),
                    ScarredOneEffectTargetGroup.ALLIES.predicate,
                )
            }

            if (event.enemyEntity.isElite()) {
                val incMoveSpeedRoll = DoubleRoll(DoubleBounds(rampageCount * DungeonTreeNodeTemplates.Rampage.INC_MOVEMENT_SPEED_ON_ELITE_KILLED))
                level.addCustomAttribute(
                    CustomAttribute(VanillaAttributeTypes.INCREASED_MOVEMENT_SPEED, roll = incMoveSpeedRoll),
                    ScarredOneEffectTargetGroup.ALLIES.predicate,
                )
            }

            if (event.enemyEntity.isDungeonBoss()) {
                val moreDamageTakenRoll = DoubleRoll(DoubleBounds(-DungeonTreeNodeTemplates.Rampage.LESS_DAMAGE_TAKEN_ON_BOSS_KILLED))
                repeat(rampageCount) {
                    level.addCustomAttribute(
                        CustomAttribute(CustomAttributeTypes.MORE_DAMAGE_TAKEN, roll = moreDamageTakenRoll),
                        ScarredOneEffectTargetGroup.ALLIES.predicate,
                    )
                }
            }
        }

        val greedCount = tree.activeNodes.count { it.template == DungeonTreeNodeTemplates.LegacyOfGreed }
        if (greedCount == 0) return
        if (!event.enemyEntity.isLootGoblin()) return
        val magicFindRoll = IntRoll(IntBounds(greedCount * DungeonTreeNodeTemplates.LegacyOfGreed.MAGIC_FIND_ON_LOOT_GOBLIN_KILLED))
        level.addCustomAttribute(
            CustomAttribute(CustomAttributeTypes.MAGIC_FIND, roll = magicFindRoll),
            ScarredOneEffectTargetGroup.ALLIES.predicate,
        )
    }
}