package de.fuballer.mcendgame.client.mixin.phasing;

import de.fuballer.mcendgame.main.util.extension.EntityExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelRenderer.class)
public class LevelRendererBlockPhasingMixin {
    @Inject(
            method = "shouldRenderSky",
            at = @At("HEAD"),
            cancellable = true
    )
    void hideSkyWhenBlockPhasing(CallbackInfoReturnable<Boolean> cir) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        if (!EntityExtension.INSTANCE.isBlockPhasingAtEyes(player)) return;
        cir.setReturnValue(false);
    }
}
