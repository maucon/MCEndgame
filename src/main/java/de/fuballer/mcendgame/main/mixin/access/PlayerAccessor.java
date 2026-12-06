package de.fuballer.mcendgame.main.mixin.access;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Player.class)
public interface PlayerAccessor {
    @Invoker("removeEntitiesOnShoulder")
    void invokeRemoveEntitiesOnShoulder();
}
