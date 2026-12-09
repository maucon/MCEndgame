package de.fuballer.mcendgame.client.mixin.stats;

import de.fuballer.mcendgame.client.component.screen.CustomStatsListWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(StatsScreen.class)
public class StatsScreenMixin {
    @Shadow
    @Final
    private HeaderAndFooterLayout layout;

    @Redirect(
            method = "onStatsUpdated",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/tabs/MenuTabBar$Builder;build()Lnet/minecraft/client/gui/components/tabs/MenuTabBar;"
            )
    )
    private MenuTabBar addModTab(MenuTabBar.Builder builder) {
        StatsScreen self = (StatsScreen) (Object) this;
        builder.addTab(
                Component.translatable("container.mcendgame.stats_screen.tab.title"),
                self.new StatisticsTab(new CustomStatsListWidget(Minecraft.getInstance(), self.width, layout.getContentHeight()))
        );
        return builder.build();
    }
}
