package de.fuballer.mcendgame.test.main

import de.fuballer.mcendgame.main.MCEndgame
import de.fuballer.mcendgame.main.component.advancement.AdvancementCriteria
import de.fuballer.mcendgame.main.component.advancement.AdvancementEvent
import de.fuballer.mcendgame.main.component.item.custom.crystal.CrystalItems
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.advancements.triggers.CriteriaTriggers
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.world.item.ItemStack
import org.slf4j.LoggerFactory

/**
 * Verifies that the generated advancement data loads (which also proves the custom trigger is
 * registered) and that both criterion flavors actually award their advancement.
 */
class AdvancementGameTest {
    private val log = LoggerFactory.getLogger(AdvancementGameTest::class.java)

    private companion object {
        const val EXPECTED_ADVANCEMENT_COUNT = 32
    }

    @GameTest
    fun testAdvancementsLoad(helper: GameTestHelper) {
        val advancements = helper.level.server.advancements.allAdvancements
            .map { it.id }
            .filter { it.namespace == MCEndgame.MOD_ID && !it.path.startsWith("recipes/") }

        helper.assertTrue(
            advancements.size == EXPECTED_ADVANCEMENT_COUNT,
            "Expected $EXPECTED_ADVANCEMENT_COUNT MCEndgame advancements, but found ${advancements.size}: $advancements"
        )

        log.info("Loaded {} MCEndgame advancements", advancements.size)
        helper.succeed()
    }

    @GameTest
    fun testCustomTriggerAwardsAdvancement(helper: GameTestHelper) {
        val player = DungeonGameTest.spawnMockServerPlayer(helper)
        val advancement = helper.level.server.advancements.get(IdentifierUtil.default("first_boss"))
            ?: throw helper.assertionException("The first_boss advancement did not load")

        // Mock players share a profile, so a previous test run may have persisted this advancement.
        player.advancements.revoke(advancement, "kill_boss")

        helper.assertTrue(
            !player.advancements.getOrStartProgress(advancement).isDone,
            "The first_boss advancement must not be completed before the trigger fires"
        )

        AdvancementCriteria.trigger(
            player,
            AdvancementEvent.BOSS_KILLED,
            detail = IdentifierUtil.default("arachne").toString(),
        )

        helper.assertTrue(
            player.advancements.getOrStartProgress(advancement).isDone,
            "Triggering a boss kill should complete the first_boss advancement"
        )

        log.info("Custom advancement trigger completed first_boss for {}", player.gameProfile.name)
        helper.succeed()
    }

    @GameTest
    fun testInventoryTagTriggerAwardsAdvancement(helper: GameTestHelper) {
        val player = DungeonGameTest.spawnMockServerPlayer(helper)
        val advancement = helper.level.server.advancements.get(IdentifierUtil.default("get_crystal"))
            ?: throw helper.assertionException("The get_crystal advancement did not load")

        player.advancements.revoke(advancement, "get_crystal")

        // setItem instead of add(): Inventory.add() consumes the passed stack, which would leave the
        // trigger with an empty stack and make this test fail for the wrong reason.
        val stack = ItemStack(CrystalItems.REFORGE_CRYSTAL)
        player.inventory.setItem(0, stack)
        CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.inventory, stack)

        helper.assertTrue(
            player.advancements.getOrStartProgress(advancement).isDone,
            "Obtaining a crystal should complete the get_crystal advancement"
        )

        log.info("Inventory tag criterion completed get_crystal for {}", player.gameProfile.name)
        helper.succeed()
    }


}