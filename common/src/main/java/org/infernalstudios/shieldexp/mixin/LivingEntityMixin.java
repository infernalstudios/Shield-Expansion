package org.infernalstudios.shieldexp.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import org.infernalstudios.shieldexp.config.ShieldExpansionConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "getItemBlockingWith", at = @At("HEAD"), cancellable = true)
    private void shieldexp$instantBlocking(CallbackInfoReturnable<ItemStack> cir) {
        LivingEntity user = (LivingEntity) (Object) this;
        ItemStack stack = user.getUseItem();
        if (!ShieldExpansionConfig.ITEM_ONLY_MODE && user.isUsingItem()
                && ShieldExpansionConfig.isShield(stack.getItem()) && stack.has(DataComponents.BLOCKS_ATTACKS)) {
            cir.setReturnValue(stack);
        }
    }
}
