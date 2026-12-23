package de.fuballer.mcendgame.main.mixin.entity;

import de.fuballer.mcendgame.main.accessor.EntityShouldNotBeSavedAccessor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityShouldNotBeSavedMixin implements EntityShouldNotBeSavedAccessor {
    @Unique
    private boolean shouldNotBeSaved = false;

    @Override
    public boolean mcendgame$shouldNotBeSaved() {
        return shouldNotBeSaved;
    }

    @Override
    public void mcendgame$setShouldNotBeSaved(boolean shouldNotBeSaved) {
        this.shouldNotBeSaved = shouldNotBeSaved;
    }

    @Inject(
            method = "shouldBeSaved",
            at = @At("HEAD"),
            cancellable = true)
    void mcendgame$shouldNotBeSaved(CallbackInfoReturnable<Boolean> cir) {
        if (shouldNotBeSaved) cir.setReturnValue(false);
    }
}
