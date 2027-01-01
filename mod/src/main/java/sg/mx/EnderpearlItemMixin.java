package sg.mx;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.EventBus;
import sg.ec.ItemCooldownCancelEvent;

@Mixin(EnderpearlItem.class)
public class EnderpearlItemMixin {
   @Unique
   private static ItemCooldownCancelEvent pearlEvent;

   @Inject(method = "use", at = @At("HEAD"), cancellable = true)
   private void onUsePearlHead(Level var1, Player var2, InteractionHand var3, CallbackInfoReturnable<InteractionResult> var4) {
      ItemStack var5 = var2.getItemInHand(var3);
      ItemCooldownCancelEvent var6 = new ItemCooldownCancelEvent(var5, 20);
      EventBus.post(var6);
      pearlEvent = var6;
      if (var6.isCancelled()) {
         pearlEvent = null;
         var4.setReturnValue(InteractionResult.PASS);
      }
   }

   @Inject(method = "use", at = @At("TAIL"))
   private void onUsePearlTail(Level var1, Player var2, InteractionHand var3, CallbackInfoReturnable<InteractionResult> var4) {
      ItemCooldownCancelEvent var5 = pearlEvent;
      pearlEvent = null;
      if (var5 != null && !var5.isCancelled() && var5.getCooldownTicks() > 0) {
         var2.getCooldowns().addCooldown(new ItemStack(Items.ENDER_PEARL), var5.getCooldownTicks());
      }
   }
}
