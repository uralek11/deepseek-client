package sg.mx;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.EventBus;
import sg.ec.ItemCooldownEvent;
import sg.ec.ItemCooldownStartEvent;

@Mixin(ItemCooldowns.class)
public class ItemCooldownsMixin2 {
   @Shadow
   public Identifier getCooldownGroup(ItemStack var1) {
      return null;
   }

   @Inject(method = "addCooldown", at = @At("HEAD"), cancellable = true)
   private void addCooldown(ItemStack var1, int var2, CallbackInfo var3) {
      ItemCooldownEvent var4 = new ItemCooldownEvent(var1, var2);
      EventBus.post(var4);
      if (var4.getCooldownTicks() != var2) {
         var3.cancel();
         ((ItemCooldowns)(Object) this).addCooldown(this.getCooldownGroup(var1), var4.getCooldownTicks());
      }
   }

   @Inject(method = "getCooldownPercent", at = @At(value = "RETURN", ordinal = 1), cancellable = true)
   private void getCooldownPercent(ItemStack var1, float var2, CallbackInfoReturnable<Float> var3) {
      if ((Float)var3.getReturnValue() == 0.0F) {
         ItemCooldownStartEvent var4 = new ItemCooldownStartEvent(var1, 0.0F);
         EventBus.post(var4);
         var3.setReturnValue(var4.getCooldownPercent());
      }
   }
}
