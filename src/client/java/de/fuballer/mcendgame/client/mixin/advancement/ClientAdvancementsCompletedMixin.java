package de.fuballer.mcendgame.client.mixin.advancement;

import com.llamalad7.mixinextras.sugar.Local;
import de.fuballer.mcendgame.client.messaging.events.AdvancementDoneEvent;
import de.maucon.mauconframework.event.EventGateway;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(ClientAdvancements.class)
public class ClientAdvancementsCompletedMixin {
    @Shadow
    @Final
    private Map<AdvancementHolder, AdvancementProgress> progress;

    @Inject(
            method = "update",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")
    )
    void update(
            ClientboundUpdateAdvancementsPacket packet,
            CallbackInfo ci,
            @Local(name = "node") AdvancementNode node,
            @Local(name = "progress") AdvancementProgress progress
    ) {
        if (packet.shouldReset()) return;

        var holder = node.holder();
        var oldProgress = this.progress.get(holder);
        if (oldProgress != null && oldProgress.isDone()) return;
        if (!progress.isDone()) return;

        var event = new AdvancementDoneEvent(holder.id());
        EventGateway.INSTANCE.publish(event);
    }
}
