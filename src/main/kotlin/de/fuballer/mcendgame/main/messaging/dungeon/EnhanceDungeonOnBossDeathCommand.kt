package de.fuballer.mcendgame.main.messaging.dungeon

import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.isDungeonBoss
import net.minecraft.world.entity.LivingEntity
import java.util.function.Predicate

data class EnhanceDungeonOnBossDeathCommand(
    val dungeonTree: PlayerDungeonTree,
    var affected: Predicate<LivingEntity> = { it.isDungeonBoss() },
)