package de.fuballer.mcendgame.main.mixin.player;

import de.fuballer.mcendgame.main.accessor.PlayerEntityDungeonTreeAccessor;
import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerDungeonTreeMixin implements PlayerEntityDungeonTreeAccessor {
    @Unique
    private PlayerDungeonTree playerDungeonTree = new PlayerDungeonTree();

    @Override
    public PlayerDungeonTree mcendgame$getDungeonTree() {
        return playerDungeonTree;
    }

    @Override
    public void mcendgame$setDungeonTree(PlayerDungeonTree dungeonTree) {
        this.playerDungeonTree = dungeonTree;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void writeData(ValueOutput output, CallbackInfo ci) {
        PlayerDungeonTree.Companion.write(playerDungeonTree, output);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readData(ValueInput input, CallbackInfo ci) {
        playerDungeonTree = PlayerDungeonTree.Companion.read(input);
    }
}
