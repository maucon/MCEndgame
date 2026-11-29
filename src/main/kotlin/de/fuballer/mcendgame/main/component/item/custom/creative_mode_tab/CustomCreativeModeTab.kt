package de.fuballer.mcendgame.main.component.item.custom.creative_mode_tab

import de.fuballer.mcendgame.main.component.block.CustomBlocks
import de.fuballer.mcendgame.main.component.custom_attribute.CreativeAttributeTemplate.markAsTemplate
import de.fuballer.mcendgame.main.component.item.custom.armor.CustomArmorItems
import de.fuballer.mcendgame.main.component.item.custom.aspect.AspectItems
import de.fuballer.mcendgame.main.component.item.custom.crystal.CrystalItems
import de.fuballer.mcendgame.main.component.item.custom.misc.CustomMiscItems
import de.fuballer.mcendgame.main.component.item.custom.tool.CustomToolItems
import de.fuballer.mcendgame.main.component.item.custom.totem.TotemItems
import de.fuballer.mcendgame.main.util.minecraft.RegistryUtil
import de.maucon.mauconframework.di.annotation.Injectable
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab
import net.minecraft.network.chat.Component
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.ItemStack

@Injectable
object CustomCreativeModeTab {
    init {
        RegistryUtil.registerCreativeModeTab(
            "armor",
            FabricCreativeModeTab.builder()
                .icon { ItemStack(CustomArmorItems.ICEBORNE) }
                .title(Component.translatable("item_group.mcendgame.armor"))
                .displayCreativeItems { output ->
                    output.accept(CustomArmorItems.ICEBORNE.defaultInstance)
                    output.accept(CustomArmorItems.BOUND_ABYSS.defaultInstance)
                    output.accept(CustomArmorItems.DRUIDS_HELMET.defaultInstance)
                    output.accept(CustomArmorItems.DRUIDS_CHESTPLATE.defaultInstance)
                    output.accept(CustomArmorItems.DRUIDS_LEGGINGS.defaultInstance)
                    output.accept(CustomArmorItems.DRUIDS_BOOTS.defaultInstance)
                    output.accept(CustomArmorItems.EMBERCHANT.defaultInstance)
                    output.accept(CustomArmorItems.LAMIAS_GIFT.defaultInstance)
                    output.accept(CustomArmorItems.WITHER_ROSE_HELMET.defaultInstance)
                    output.accept(CustomArmorItems.WITHER_ROSE_CHESTPLATE.defaultInstance)
                    output.accept(CustomArmorItems.WITHER_ROSE_LEGGINGS.defaultInstance)
                    output.accept(CustomArmorItems.WITHER_ROSE_BOOTS.defaultInstance)
                    output.accept(CustomArmorItems.SUEDE_HELMET.defaultInstance)
                    output.accept(CustomArmorItems.SUEDE_CHESTPLATE.defaultInstance)
                    output.accept(CustomArmorItems.SUEDE_LEGGINGS.defaultInstance)
                    output.accept(CustomArmorItems.SUEDE_BOOTS.defaultInstance)
                    output.accept(CustomArmorItems.STONEWARD.defaultInstance)
                    output.accept(CustomArmorItems.MOONSHADOW.defaultInstance)
                    output.accept(CustomArmorItems.GEISTERGALOSCHEN.defaultInstance)
                    output.accept(CustomArmorItems.VOIDWEAVER.defaultInstance)
                    output.accept(CustomArmorItems.ABYSSAL_MASK.defaultInstance)
                    output.accept(CustomArmorItems.GILDED_TEMPEST.defaultInstance)
                    output.accept(CustomArmorItems.WINDSTRIDER.defaultInstance)
                    output.accept(CustomArmorItems.BROODMOTHER.defaultInstance)
                    output.accept(CustomArmorItems.EMBERREIGN.defaultInstance)
                    output.accept(CustomArmorItems.CROWN_OF_THE_STAG.defaultInstance)
                    output.accept(CustomArmorItems.SKIN_OF_THE_RHINO.defaultInstance)
                }
        )
        RegistryUtil.registerCreativeModeTab(
            "tools",
            FabricCreativeModeTab.builder()
                .icon { ItemStack(CustomToolItems.BLOODHARVEST) }
                .title(Component.translatable("item_group.mcendgame.tools"))
                .displayCreativeItems { output ->
                    output.accept(CustomToolItems.BLOODHARVEST.defaultInstance)
                    output.accept(CustomToolItems.TWINFIRE.defaultInstance)
                    output.accept(CustomToolItems.FATESPLITTER.defaultInstance)
                    output.accept(CustomToolItems.SERPENTS_FANG.defaultInstance)
                    output.accept(CustomToolItems.NIGHTREAVER.defaultInstance)
                    output.accept(CustomToolItems.GRAVEBREAKER.defaultInstance)
                    output.accept(CustomToolItems.RADIANT_DAWN.defaultInstance)
                    output.accept(CustomToolItems.SEETHING_MALICE.defaultInstance)
                    output.accept(CustomToolItems.SCORCHING_HUNGER.defaultInstance)
                    output.accept(CustomToolItems.CLAWS_OF_THE_BEAR.defaultInstance)
                    output.accept(CustomToolItems.WINDSTRING.defaultInstance)
                    output.accept(CustomToolItems.HAILSTORM.defaultInstance)
                    output.accept(CustomToolItems.DUSK_PIERCER.defaultInstance)
                    output.accept(CustomMiscItems.VERDANT_ECHO.defaultInstance)
                    output.accept(CustomMiscItems.MOLTEN_ROAR.defaultInstance)
                    output.accept(CustomMiscItems.FRIGID_CRY.defaultInstance)
                    output.accept(CustomMiscItems.HOWL_OF_THE_WOLF.defaultInstance)
                    output.accept(CustomToolItems.GRUDGEBEARER.defaultInstance)
                }
        )
        RegistryUtil.registerCreativeModeTab(
            "aspects",
            FabricCreativeModeTab.builder()
                .icon { ItemStack(AspectItems.ASPECT_OF_TYRANNY) }
                .title(Component.translatable("item_group.mcendgame.aspects"))
                .displayCreativeItems { output ->
                    output.accept(AspectItems.ASPECT_OF_TYRANNY.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_GREED.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_DOMINION.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_IMPATIENCE.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_HORDES.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_CURIO.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_FORTUNE.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_ZEAL.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_GHOSTS.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_FORTITUDE.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_SAVAGERY.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_EMINENCE.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_ANCESTORS.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_DUALITY.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_OUTLAWS.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_KIN.defaultInstance)
                    output.accept(AspectItems.ASPECT_OF_ASCENSION.defaultInstance)

                    output.accept(AspectItems.DEMONIC_KEY.defaultInstance)

                    output.accept(AspectItems.VERDANT_SIGIL.defaultInstance)
                    output.accept(AspectItems.SCORCHED_SIGIL.defaultInstance)
                }
        )
        RegistryUtil.registerCreativeModeTab(
            "crystals",
            FabricCreativeModeTab.builder()
                .icon { ItemStack(CrystalItems.CALIBRATION_CRYSTAL) }
                .title(Component.translatable("item_group.mcendgame.crystals"))
                .displayCreativeItems { output ->
                    output.accept(CrystalItems.CALIBRATION_CRYSTAL.defaultInstance)
                    output.accept(CrystalItems.SACRIFICIAL_CRYSTAL.defaultInstance)
                    output.accept(CrystalItems.PERMUTATION_CRYSTAL.defaultInstance)
                    output.accept(CrystalItems.REFORGE_CRYSTAL.defaultInstance)
                    output.accept(CrystalItems.CORRUPTION_CRYSTAL.defaultInstance)
                    output.accept(CrystalItems.IMITATION_CRYSTAL.defaultInstance)
                    output.accept(CrystalItems.SYNTHESIZED_FORCE_CRYSTAL.defaultInstance)
                    output.accept(CrystalItems.SYNTHESIZED_MOMENTUM_CRYSTAL.defaultInstance)
                    output.accept(CrystalItems.SYNTHESIZED_ENDURANCE_CRYSTAL.defaultInstance)
                    output.accept(CrystalItems.SYNTHESIZED_VITALITY_CRYSTAL.defaultInstance)
                    output.accept(CrystalItems.SYNTHESIZED_PRECISION_CRYSTAL.defaultInstance)
                    output.accept(CrystalItems.SYNTHESIZED_FOCUS_CRYSTAL.defaultInstance)
                    output.accept(CrystalItems.SYNTHESIZED_COMMAND_CRYSTAL.defaultInstance)
                }
        )
        RegistryUtil.registerCreativeModeTab(
            "totems",
            FabricCreativeModeTab.builder()
                .icon { ItemStack(TotemItems.TOTEM_OF_BASTION) }
                .title(Component.translatable("item_group.mcendgame.totems"))
                .displayCreativeItems { output ->
                    output.accept(TotemItems.TOTEM_OF_BASTION.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_FORCE.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_FORTRESS.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_FRENZY.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_GRACE.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_IMPACT.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_SWIFTNESS.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_THICKNESS.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_VANGUARD.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_RENEWAL.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_TEMPEST.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_DISPELLING.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_DEFIANCE.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_RECOVERY.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_RIME.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_ONSLAUGHT.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_RESILIENCE.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_FURY.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_VOLLEY.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_REACH.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_GIGANTISM.getMaxTierStack())
                    output.accept(TotemItems.TOTEM_OF_RESTORATION.getMaxTierStack())
                }
        )
        RegistryUtil.registerCreativeModeTab(
            "blocks",
            FabricCreativeModeTab.builder()
                .icon { ItemStack(CustomBlocks.DUNGEON_DEVICE) }
                .title(Component.translatable("item_group.mcendgame.blocks"))
                .displayCreativeItems { output ->
                    output.accept(CustomBlocks.DUNGEON_DEVICE)
                    output.accept(CustomBlocks.CRYSTAL_FORGE)
                    output.accept(CustomBlocks.DECAYING_COBWEB)
                    output.accept(CustomBlocks.TOTEM_STATUE)
                    output.accept(CustomBlocks.DEMONIC_CRUCIBLE)
                }
        )
    }
}

private fun CreativeModeTab.Builder.displayCreativeItems(items: (CreativeModeTab.Output) -> Unit): CreativeModeTab.Builder =
    displayItems { _, output -> items(CreativeAttributeTemplateOutput(output)) }

/**
 * Stacks accepted into a creative tab are only displayed and copied, never handed out directly,
 * so they are turned into templates that receive fresh attribute ids as soon as they are copied.
 */
private class CreativeAttributeTemplateOutput(
    private val delegate: CreativeModeTab.Output,
) : CreativeModeTab.Output {
    override fun accept(stack: ItemStack, visibility: CreativeModeTab.TabVisibility) {
        delegate.accept(stack.markAsTemplate(), visibility)
    }
}