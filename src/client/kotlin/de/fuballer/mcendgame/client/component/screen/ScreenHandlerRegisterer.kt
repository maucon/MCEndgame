package de.fuballer.mcendgame.client.component.screen

import de.fuballer.mcendgame.main.component.screen.CustomScreenHandlerTypes
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.initializer.Initializer
import net.minecraft.client.core.registries.BuiltInClientRegistries
import net.minecraft.client.core.registries.ClientRegistries
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.client.gui.screens.inventory.MenuAccess
import net.minecraft.client.gui.screens.Screen
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType

@Injectable
object ScreenHandlerRegisterer {
    @Initializer
    fun register() {
        registerScreen(CustomScreenHandlerTypes.DUNGEON_DEVICE, ::DungeonDeviceScreen)
        registerScreen(CustomScreenHandlerTypes.KILLER, ::KillerScreen)
        registerScreen(CustomScreenHandlerTypes.CRYSTAL_FORGE, ::CrystalForgeScreen)
        registerScreen(CustomScreenHandlerTypes.TOTEM, ::TotemScreen)
    }

    private fun <M : AbstractContainerMenu, U> registerScreen(
        type: MenuType<M>,
        factory: MenuScreens.ScreenConstructor<M, U>,
    ) where U : Screen, U : MenuAccess<M> {
        Registry.register(
            BuiltInClientRegistries.MENU_SCREEN,
            ResourceKey.create(
                ClientRegistries.MENU_SCREEN,
                requireNotNull(BuiltInRegistries.MENU.getKey(type)),
            ),
            factory,
        )
    }
}
