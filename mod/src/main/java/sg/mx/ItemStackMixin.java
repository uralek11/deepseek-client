package sg.mx;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.EventBus;
import sg.ec.ItemUseFinishEvent;

@Mixin(ItemStack.class)
public class ItemStackMixin {
   @Inject(method = "finishUsingItem", at = @At("HEAD"), cancellable = true)
   private void onFinishUsingItem(Level var1, LivingEntity var2, CallbackInfoReturnable<ItemStack> var3) {
      ItemStack var4 = (ItemStack)(Object) this;
      ItemUseFinishEvent var5 = new ItemUseFinishEvent(var4, var1, var2);
      EventBus.post(var5);
      if (var5.isCancelled()) {
         var3.setReturnValue(var4);
      }
   }
}
