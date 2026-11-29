package de.fuballer.mcendgame.main.mixin.item;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.fuballer.mcendgame.main.component.custom_attribute.CreativeAttributeTemplate;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public class ItemStackCreativeAttributeTemplateMixin {
    @ModifyReturnValue(method = "copy", at = @At("RETURN"))
    ItemStack instantiateCreativeAttributeTemplate(ItemStack copy) {
        return CreativeAttributeTemplate.INSTANCE.instantiateTemplate(copy);
    }
}
